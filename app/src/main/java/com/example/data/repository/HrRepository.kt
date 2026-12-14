package com.example.data.repository

import com.example.data.local.AppDatabase
import com.example.data.local.SeedDataProvider
import com.example.data.local.entity.AppSettingsEntity
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.remote.CloudSyncResult
import com.example.data.remote.GoogleSheetsSyncService
import com.example.domain.model.AppConstants
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.NotificationCategory
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.UUID

sealed class RepoActionResult<out T> {
    data class Success<T>(val data: T, val message: String) : RepoActionResult<T>()
    data class Error(val message: String) : RepoActionResult<Nothing>()
}

class HrRepository(
    private val db: AppDatabase,
    private val cloudSyncService: GoogleSheetsSyncService
) {
    private val submitMutex = Mutex()
    private val syncMutex = Mutex()

    val departmentsFlow: Flow<List<DepartmentEntity>> = db.departmentDao().observeAll()
    val employeesFlow: Flow<List<EmployeeEntity>> = db.employeeDao().observeAll()
    val requestsFlow: Flow<List<LeaveRequestEntity>> = db.leaveRequestDao().observeAll()
    val notificationsFlow: Flow<List<NotificationEntity>> = db.notificationDao().observeAll()
    val settingsFlow: Flow<AppSettingsEntity> = db.settingsDao().observeSettings()
        .map { it ?: SeedDataProvider.defaultSettings }

    suspend fun ensureSeeded() {
        val depts = db.departmentDao().getAll()
        if (depts.isEmpty()) {
            db.departmentDao().insertAll(SeedDataProvider.departments)
            db.employeeDao().insertAll(SeedDataProvider.employees())
            db.leaveRequestDao().insertAll(SeedDataProvider.initialRequests())
            db.notificationDao().insertAll(SeedDataProvider.initialNotifications())
        }
        if (db.settingsDao().getSettings() == null) {
            db.settingsDao().upsert(SeedDataProvider.defaultSettings)
        }
        refreshMonthlyHourlyBalancesIfNeeded()
    }

    private suspend fun refreshMonthlyHourlyBalancesIfNeeded() {
        val currentMonth = HrRulesEngine.currentMonthKey()
        db.employeeDao().getAll().forEach { emp ->
            if (emp.monthlyHoursMonthKey != currentMonth) {
                db.employeeDao().update(
                    emp.copy(
                        monthlyHoursUsed = 0.0,
                        monthlyHoursMonthKey = currentMonth
                    )
                )
            }
        }
    }

    suspend fun loginEmployee(employeeCode: String, password: String): RepoActionResult<UserSession> {
        val emp = db.employeeDao().getByCode(employeeCode.trim())
            ?: return RepoActionResult.Error("الرقم الوظيفي غير مسجل في قاعدة بيانات المديرية")
        if (emp.password != password.trim()) {
            return RepoActionResult.Error("كلمة المرور غير صحيحة")
        }
        val dept = db.departmentDao().getById(emp.departmentId)
        return RepoActionResult.Success(
            data = UserSession(
                role = UserRole.EMPLOYEE,
                employeeId = emp.id,
                departmentId = emp.departmentId,
                displayName = emp.fullName,
                subtitle = "${emp.jobTitle} • ${dept?.name ?: ""}"
            ),
            message = "مرحباً ${emp.fullName}"
        )
    }

    suspend fun loginDepartment(username: String, password: String): RepoActionResult<UserSession> {
        val dept = db.departmentDao().getByUsername(username.trim())
            ?: return RepoActionResult.Error("اسم مستخدم القسم غير صحيح")
        if (dept.password != password.trim()) {
            return RepoActionResult.Error("كلمة مرور القسم غير صحيحة")
        }
        return RepoActionResult.Success(
            data = UserSession(
                role = UserRole.DEPARTMENT_HEAD,
                departmentId = dept.id,
                displayName = "قسم ${dept.name}",
                subtitle = "رئيس القسم: ${dept.headName} • المعاون: ${dept.assistantName}"
            ),
            message = "تم تسجيل الدخول إلى حساب قسم ${dept.name}"
        )
    }

    fun loginManager(username: String, password: String): RepoActionResult<UserSession> {
        if (username.trim() != AppConstants.GENERAL_MANAGER_USERNAME ||
            password.trim() != AppConstants.GENERAL_MANAGER_PASSWORD
        ) {
            return RepoActionResult.Error("بيانات دخول المدير العام غير صحيحة")
        }
        return RepoActionResult.Success(
            data = UserSession(
                role = UserRole.GENERAL_MANAGER,
                displayName = AppConstants.GENERAL_MANAGER_NAME,
                subtitle = "المدير العام لمديرية الخدمات الفنية بحماة"
            ),
            message = "مرحباً سيادة المدير العام"
        )
    }

    suspend fun quickDemoSession(role: UserRole, departmentId: String? = null): UserSession {
        return when (role) {
            UserRole.EMPLOYEE -> {
                val emp = db.employeeDao().getById("emp_01") ?: db.employeeDao().getAll().first()
                val dept = db.departmentDao().getById(emp.departmentId)
                UserSession(
                    role = UserRole.EMPLOYEE,
                    employeeId = emp.id,
                    departmentId = emp.departmentId,
                    displayName = emp.fullName,
                    subtitle = "${emp.jobTitle} • ${dept?.name ?: ""}"
                )
            }
            UserRole.DEPARTMENT_HEAD -> {
                val dept = departmentId?.let { db.departmentDao().getById(it) }
                    ?: db.departmentDao().getById("dept_studies")
                    ?: db.departmentDao().getAll().first()
                UserSession(
                    role = UserRole.DEPARTMENT_HEAD,
                    departmentId = dept.id,
                    displayName = "قسم ${dept.name}",
                    subtitle = "رئيس القسم: ${dept.headName} • المعاون: ${dept.assistantName}"
                )
            }
            UserRole.GENERAL_MANAGER -> {
                UserSession(
                    role = UserRole.GENERAL_MANAGER,
                    displayName = AppConstants.GENERAL_MANAGER_NAME,
                    subtitle = "المدير العام لمديرية الخدمات الفنية بحماة"
                )
            }
        }
    }

    suspend fun submitRequest(
        employeeId: String,
        type: RequestType,
        startDateIso: String,
        endDateIso: String,
        hoursCount: Double,
        startTime: String?,
        endTime: String?,
        destination: String?,
        missionReason: String?,
        participantIds: List<String>,
        medicalReportNumber: String?,
        medicalAuthority: String?,
        specialSubtype: SpecialLeaveSubtype?,
        specialOtherNote: String?,
        notes: String,
        isOnline: Boolean
    ): RepoActionResult<LeaveRequestEntity> = submitMutex.withLock {
        refreshMonthlyHourlyBalancesIfNeeded()

        val emp = db.employeeDao().getById(employeeId)
            ?: return@withLock RepoActionResult.Error("تعذّر العثور على سجل الموظف")
        val dept = db.departmentDao().getById(emp.departmentId)
            ?: return@withLock RepoActionResult.Error("تعذّر العثور على القسم")

        val normalizedEnd = if (type == RequestType.HOURLY_LEAVE) startDateIso else endDateIso
        val daysCount = when (type) {
            RequestType.HOURLY_LEAVE -> 0
            else -> HrRulesEngine.calculateDaysInclusive(startDateIso, normalizedEnd)
        }
        if (type != RequestType.HOURLY_LEAVE && daysCount <= 0) {
            return@withLock RepoActionResult.Error("تاريخ النهاية يجب أن يكون مساوياً لتاريخ البداية أو بعده")
        }

        // Strict duplicate fingerprint check
        val fingerprint = HrRulesEngine.buildFingerprint(employeeId, type, startDateIso, normalizedEnd)
        val existingDuplicate = db.leaveRequestDao().findActiveDuplicate(fingerprint)
        if (existingDuplicate != null) {
            return@withLock RepoActionResult.Error("هذا الطلب مسجل مسبقاً ولا يمكن تكراره")
        }

        // Business rules & balance validation
        val serviceDuration = HrRulesEngine.calculateServiceDuration(emp.hireDateIso)
        val annualEntitlement = HrRulesEngine.annualLeaveEntitlement(serviceDuration.years)
        val annualRemaining = (annualEntitlement - emp.annualDaysUsed).coerceAtLeast(0)
        val hourlyRemaining = (AppConstants.MAX_HOURLY_PER_MONTH - emp.monthlyHoursUsed).coerceAtLeast(0.0)

        when (type) {
            RequestType.DAILY_LEAVE -> {
                if (daysCount > annualRemaining) {
                    return@withLock RepoActionResult.Error(
                        "المدة المطلوبة ($daysCount أيام) تتجاوز رصيد الإجازات السنوية المتبقي ($annualRemaining يوم)"
                    )
                }
            }
            RequestType.HOURLY_LEAVE -> {
                if (hoursCount <= 0.0 || hoursCount > AppConstants.MAX_HOURLY_PER_REQUEST) {
                    return@withLock RepoActionResult.Error("الحد الأقصى للإجازة الساعية الواحدة هو ساعتان (2 ساعة) فقط")
                }
                if (hoursCount > hourlyRemaining) {
                    return@withLock RepoActionResult.Error(
                        "الرصيد الشهري المتبقي للساعيات هو $hourlyRemaining ساعة فقط"
                    )
                }
            }
            RequestType.INDIVIDUAL_MISSION -> {
                if (destination.isNullOrBlank() || missionReason.isNullOrBlank()) {
                    return@withLock RepoActionResult.Error("يرجى إدخال الوجهة وسبب المهمة")
                }
            }
            RequestType.GROUP_MISSION -> {
                if (destination.isNullOrBlank() || missionReason.isNullOrBlank()) {
                    return@withLock RepoActionResult.Error("يرجى إدخال الوجهة وسبب المهمة الجماعية")
                }
                if (participantIds.isEmpty()) {
                    return@withLock RepoActionResult.Error("يرجى اختيار موظف واحد مشارك على الأقل")
                }
            }
            RequestType.MEDICAL_REPORT -> {
                if (medicalReportNumber.isNullOrBlank() || medicalAuthority.isNullOrBlank()) {
                    return@withLock RepoActionResult.Error("يرجى إدخال رقم التقرير الطبي والجهة المانحة")
                }
            }
            RequestType.SPECIAL_LEAVE -> {
                if (specialSubtype == null) {
                    return@withLock RepoActionResult.Error("يرجى اختيار نوع الإجازة الخاصة")
                }
                if (specialSubtype == SpecialLeaveSubtype.OTHER && specialOtherNote.isNullOrBlank()) {
                    return@withLock RepoActionResult.Error("يرجى كتابة التوضيح لنوع الإجازة الخاصة")
                }
            }
        }

        val allEmployees = db.employeeDao().getAll().associateBy { it.id }
        val resolvedParticipantIds = if (type == RequestType.GROUP_MISSION) {
            (listOf(employeeId) + participantIds).distinct()
        } else emptyList()
        val participantNames = resolvedParticipantIds.mapNotNull { allEmployees[it]?.fullName }

        val nowMs = System.currentTimeMillis()
        val shortSeq = (1000..9999).random()
        val requestId = "REQ-${UUID.randomUUID().toString().take(8).uppercase()}"
        val refNumber = "HTSD-2026-$shortSeq"

        val entity = LeaveRequestEntity(
            id = requestId,
            referenceNumber = refNumber,
            fingerprint = fingerprint,
            employeeId = emp.id,
            employeeName = emp.fullName,
            employeeJobTitle = emp.jobTitle,
            departmentId = dept.id,
            departmentName = dept.name,
            type = type.name,
            specialSubtype = specialSubtype?.name,
            specialOtherNote = specialOtherNote?.trim(),
            startDateIso = startDateIso.trim(),
            endDateIso = normalizedEnd.trim(),
            daysCount = daysCount,
            hoursCount = if (type == RequestType.HOURLY_LEAVE) hoursCount else 0.0,
            startTime = startTime?.trim(),
            endTime = endTime?.trim(),
            destination = destination?.trim(),
            missionReason = missionReason?.trim(),
            participantIdsCsv = if (resolvedParticipantIds.isNotEmpty()) resolvedParticipantIds.joinToString(",") else null,
            participantNamesCsv = if (participantNames.isNotEmpty()) participantNames.joinToString("، ") else null,
            medicalReportNumber = medicalReportNumber?.trim(),
            medicalAuthority = medicalAuthority?.trim(),
            notes = notes.trim(),
            status = RequestStatus.PENDING_DEPT.name,
            cloudSyncStatus = if (isOnline) CloudSyncStatus.NOT_APPLICABLE.name else CloudSyncStatus.QUEUED_OFFLINE.name,
            cloudSyncMessage = if (isOnline) null else "محفوظ محلياً بانتظار عودة الإنترنت",
            isOfflineQueued = !isOnline,
            createdAtEpochMs = nowMs,
            createdAtIso = HrRulesEngine.nowReadable()
        )

        db.leaveRequestDao().insert(entity)

        // Create notification for Department Head
        addNotification(
            title = "طلب ${type.arabicTitle} جديد",
            body = "قدّم ${emp.fullName} طلباً برقم مرجعي $refNumber بتاريخ $startDateIso.",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.DEPARTMENT_HEAD,
            targetDepartmentId = dept.id
        )

        val msg = if (isOnline) {
            "تم إرسال الطلب ($refNumber) إلى رئيس قسم ${dept.name}"
        } else {
            "أنت في وضع عدم الاتصال: تم حفظ الطلب ($refNumber) بانتظار المزامنة"
        }
        RepoActionResult.Success(entity, msg)
    }

    suspend fun cancelRequestByEmployee(requestId: String, employeeId: String): RepoActionResult<Unit> {
        val req = db.leaveRequestDao().getById(requestId)
            ?: return RepoActionResult.Error("الطلب غير موجود")
        if (req.employeeId != employeeId) {
            return RepoActionResult.Error("لا يمكنك إلغاء طلب موظف آخر")
        }
        if (req.status != RequestStatus.PENDING_DEPT.name) {
            return RepoActionResult.Error("لا يمكن إلغاء الطلب بعد معالجته من رئيس القسم")
        }
        db.leaveRequestDao().update(
            req.copy(
                status = RequestStatus.CANCELLED.name,
                isOfflineQueued = false
            )
        )
        return RepoActionResult.Success(Unit, "تم إلغاء الطلب ${req.referenceNumber}")
    }

    suspend fun approveByDepartment(requestId: String, approverName: String): RepoActionResult<Unit> {
        val req = db.leaveRequestDao().getById(requestId)
            ?: return RepoActionResult.Error("الطلب غير موجود")
        if (req.status != RequestStatus.PENDING_DEPT.name) {
            return RepoActionResult.Error("تمت معالجة هذا الطلب مسبقاً")
        }

        val updated = req.copy(
            status = RequestStatus.DEPT_APPROVED.name,
            deptActionBy = approverName,
            deptActionAtIso = HrRulesEngine.nowReadable()
        )
        db.leaveRequestDao().update(updated)

        addNotification(
            title = "موافقة رئيس القسم على طلبك",
            body = "وافق رئيس قسم ${req.departmentName} على الطلب ${req.referenceNumber} وتم رفعه للمدير العام.",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.EMPLOYEE,
            targetEmployeeId = req.employeeId
        )
        addNotification(
            title = "طلب بانتظار الاعتماد النهائي",
            body = "طلب ${req.employeeName} (${req.departmentName}) رقم ${req.referenceNumber} جاهز للتوقيع النهائي.",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.GENERAL_MANAGER
        )

        return RepoActionResult.Success(Unit, "تمت الموافقة وإحالة الطلب للمدير العام")
    }

    suspend fun rejectByDepartment(
        requestId: String,
        approverName: String,
        reason: String
    ): RepoActionResult<Unit> {
        if (reason.isBlank()) {
            return RepoActionResult.Error("يجب كتابة سبب الرفض")
        }
        val req = db.leaveRequestDao().getById(requestId)
            ?: return RepoActionResult.Error("الطلب غير موجود")
        if (req.status != RequestStatus.PENDING_DEPT.name) {
            return RepoActionResult.Error("تمت معالجة هذا الطلب مسبقاً")
        }

        db.leaveRequestDao().update(
            req.copy(
                status = RequestStatus.REJECTED_DEPT.name,
                rejectionReason = reason.trim(),
                deptActionBy = approverName,
                deptActionAtIso = HrRulesEngine.nowReadable()
            )
        )

        addNotification(
            title = "تم رفض الطلب من رئيس القسم",
            body = "الطلب ${req.referenceNumber} مرفوض. السبب: ${reason.trim()}",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.EMPLOYEE,
            targetEmployeeId = req.employeeId
        )
        return RepoActionResult.Success(Unit, "تم رفض الطلب وإبلاغ الموظف")
    }

    suspend fun finalApproveByManager(
        requestId: String,
        managerName: String,
        isOnline: Boolean
    ): RepoActionResult<LeaveRequestEntity> {
        val req = db.leaveRequestDao().getById(requestId)
            ?: return RepoActionResult.Error("الطلب غير موجود")
        if (req.status != RequestStatus.DEPT_APPROVED.name) {
            return RepoActionResult.Error("هذا الطلب ليس في مرحلة الاعتماد النهائي")
        }

        // Apply HR balance deductions
        val emp = db.employeeDao().getById(req.employeeId)
        val type = runCatching { RequestType.valueOf(req.type) }.getOrNull()
        if (emp != null && type != null) {
            when (type) {
                RequestType.DAILY_LEAVE -> {
                    db.employeeDao().update(
                        emp.copy(annualDaysUsed = emp.annualDaysUsed + req.daysCount)
                    )
                }
                RequestType.HOURLY_LEAVE -> {
                    db.employeeDao().update(
                        emp.copy(
                            monthlyHoursUsed = emp.monthlyHoursUsed + req.hoursCount,
                            monthlyHoursMonthKey = HrRulesEngine.currentMonthKey()
                        )
                    )
                }
                RequestType.INDIVIDUAL_MISSION -> {
                    db.employeeDao().update(emp.copy(missionsCompleted = emp.missionsCompleted + 1))
                }
                RequestType.GROUP_MISSION -> {
                    val participantIds = req.participantIdsCsv
                        ?.split(",")
                        ?.map { it.trim() }
                        ?.filter { it.isNotEmpty() }
                        ?.distinct()
                        ?: listOf(emp.id)
                    participantIds.forEach { pId ->
                        db.employeeDao().getById(pId)?.let { pEmp ->
                            db.employeeDao().update(pEmp.copy(missionsCompleted = pEmp.missionsCompleted + 1))
                        }
                    }
                }
                RequestType.MEDICAL_REPORT, RequestType.SPECIAL_LEAVE -> Unit
            }
        }

        val approved = req.copy(
            status = RequestStatus.FINAL_APPROVED.name,
            managerActionBy = managerName,
            managerActionAtIso = HrRulesEngine.nowReadable(),
            cloudSyncStatus = CloudSyncStatus.QUEUED_OFFLINE.name,
            cloudSyncMessage = if (isOnline) "جارٍ الترحيل إلى Google Sheets..." else "بانتظار عودة الاتصال للمزامنة السحابية",
            isOfflineQueued = !isOnline
        )
        db.leaveRequestDao().update(approved)

        // Push to Google Sheets if online
        val finalEntity = if (isOnline) {
            syncSingleRequestToCloud(approved)
        } else {
            approved
        }

        addNotification(
            title = "اعتماد نهائي وإصدار إيصال PDF",
            body = "اعتمد المدير العام الطلب ${req.referenceNumber} أصولاً. يمكنك حفظ الإيصال الرسمي الآن.",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.EMPLOYEE,
            targetEmployeeId = req.employeeId
        )

        val resultMsg = when (finalEntity.cloudSyncStatus) {
            CloudSyncStatus.SYNCED.name -> "تم الاعتماد النهائي والترحيل إلى Google Sheets"
            CloudSyncStatus.ALREADY_EXISTS.name -> "تم الاعتماد النهائي (السجل موجود مسبقاً في السحابة)"
            CloudSyncStatus.QUEUED_OFFLINE.name -> "تم الاعتماد محلياً وسيتم الترحيل للسحابة عند الاتصال"
            else -> "تم الاعتماد النهائي، تعذّر الترحيل للسحابة ويمكن إعادة المحاولة من الأرشيف"
        }
        return RepoActionResult.Success(finalEntity, resultMsg)
    }

    suspend fun rejectByManager(
        requestId: String,
        managerName: String,
        reason: String
    ): RepoActionResult<Unit> {
        if (reason.isBlank()) {
            return RepoActionResult.Error("يجب كتابة سبب الرفض")
        }
        val req = db.leaveRequestDao().getById(requestId)
            ?: return RepoActionResult.Error("الطلب غير موجود")
        if (req.status != RequestStatus.DEPT_APPROVED.name) {
            return RepoActionResult.Error("هذا الطلب ليس في مرحلة الاعتماد النهائي")
        }

        db.leaveRequestDao().update(
            req.copy(
                status = RequestStatus.REJECTED_MANAGER.name,
                rejectionReason = reason.trim(),
                managerActionBy = managerName,
                managerActionAtIso = HrRulesEngine.nowReadable()
            )
        )

        addNotification(
            title = "رفض الطلب من المدير العام",
            body = "تم رفض الطلب ${req.referenceNumber}. السبب: ${reason.trim()}",
            category = NotificationCategory.APPROVALS,
            targetRole = UserRole.EMPLOYEE,
            targetEmployeeId = req.employeeId
        )
        return RepoActionResult.Success(Unit, "تم رفض الطلب وتسجيل السبب")
    }

    suspend fun syncSingleRequestToCloud(request: LeaveRequestEntity): LeaveRequestEntity {
        val settings = db.settingsDao().getSettings() ?: SeedDataProvider.defaultSettings
        // Only finalized requests go to Google Sheets log; offline-queued pending requests clear their offline flag
        if (request.status != RequestStatus.FINAL_APPROVED.name) {
            val cleared = request.copy(
                isOfflineQueued = false,
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                cloudSyncMessage = "تمت مزامنة الطلب مع القسم"
            )
            db.leaveRequestDao().update(cleared)
            return cleared
        }

        return when (val res = cloudSyncService.syncApprovedRequest(settings.appsScriptUrl, request)) {
            is CloudSyncResult.Success -> {
                val updated = request.copy(
                    isOfflineQueued = false,
                    cloudSyncStatus = res.status.name,
                    cloudSyncMessage = res.message
                )
                db.leaveRequestDao().update(updated)
                addNotification(
                    title = "نجاح الترحيل إلى Google Sheets",
                    body = "تمت مزامنة الطلب ${request.referenceNumber} (${res.status.arabicTitle}).",
                    category = NotificationCategory.CLOUD_SYNC,
                    targetRole = UserRole.GENERAL_MANAGER
                )
                updated
            }
            is CloudSyncResult.Failure -> {
                val updated = request.copy(
                    cloudSyncStatus = CloudSyncStatus.SYNC_FAILED.name,
                    cloudSyncMessage = res.message
                )
                db.leaveRequestDao().update(updated)
                addNotification(
                    title = "تعذّر الترحيل إلى Google Sheets",
                    body = "الطلب ${request.referenceNumber}: ${res.message}",
                    category = NotificationCategory.CLOUD_SYNC,
                    targetRole = UserRole.GENERAL_MANAGER
                )
                updated
            }
        }
    }

    suspend fun syncPendingQueue(): Int = syncMutex.withLock {
        val pending = db.leaveRequestDao().getPendingSyncItems()
        var syncedCount = 0
        pending.forEach { req ->
            val result = syncSingleRequestToCloud(req)
            if (!result.isOfflineQueued &&
                (result.cloudSyncStatus == CloudSyncStatus.SYNCED.name ||
                    result.cloudSyncStatus == CloudSyncStatus.ALREADY_EXISTS.name ||
                    result.cloudSyncStatus == CloudSyncStatus.NOT_APPLICABLE.name)
            ) {
                syncedCount++
            }
        }
        syncedCount
    }

    suspend fun changeDepartmentPassword(
        departmentId: String,
        currentPassword: String,
        newPassword: String
    ): RepoActionResult<Unit> {
        val dept = db.departmentDao().getById(departmentId)
            ?: return RepoActionResult.Error("القسم غير موجود")
        if (dept.password != currentPassword.trim()) {
            return RepoActionResult.Error("كلمة المرور الحالية غير مطابقة")
        }
        if (newPassword.trim().length < 4) {
            return RepoActionResult.Error("كلمة المرور الجديدة يجب أن لا تقل عن 4 أحرف/أرقام")
        }
        db.departmentDao().updatePassword(departmentId, newPassword.trim())
        return RepoActionResult.Success(Unit, "تم تحديث كلمة المرور لقسم ${dept.name} بنجاح")
    }

    suspend fun updateManagerSettings(
        appsScriptUrl: String,
        retirementAlertYears: Int,
        soundEnabled: Boolean
    ): RepoActionResult<Unit> {
        val current = db.settingsDao().getSettings() ?: SeedDataProvider.defaultSettings
        val trimmedUrl = appsScriptUrl.trim()
        if (trimmedUrl.isBlank() || !trimmedUrl.startsWith("http")) {
            return RepoActionResult.Error("يرجى إدخال رابط Google Apps Script صالح")
        }
        db.settingsDao().upsert(
            current.copy(
                appsScriptUrl = trimmedUrl,
                retirementAlertYears = retirementAlertYears.coerceIn(15, 28),
                soundEnabled = soundEnabled
            )
        )
        return RepoActionResult.Success(Unit, "تم حفظ إعدادات الربط السحابي والتقاعد")
    }

    suspend fun toggleSound(enabled: Boolean) {
        val current = db.settingsDao().getSettings() ?: SeedDataProvider.defaultSettings
        db.settingsDao().upsert(current.copy(soundEnabled = enabled))
    }

    suspend fun testCloudConnection(url: String): RepoActionResult<String> {
        val res = cloudSyncService.testConnection(url)
        val current = db.settingsDao().getSettings() ?: SeedDataProvider.defaultSettings
        return when (res) {
            is CloudSyncResult.Success -> {
                db.settingsDao().upsert(
                    current.copy(
                        lastCloudTestResult = res.message,
                        lastCloudTestAtIso = HrRulesEngine.nowReadable()
                    )
                )
                RepoActionResult.Success(res.message, res.message)
            }
            is CloudSyncResult.Failure -> {
                db.settingsDao().upsert(
                    current.copy(
                        lastCloudTestResult = res.message,
                        lastCloudTestAtIso = HrRulesEngine.nowReadable()
                    )
                )
                RepoActionResult.Error(res.message)
            }
        }
    }

    suspend fun markNotificationsRead(ids: List<String>) {
        if (ids.isNotEmpty()) {
            db.notificationDao().markIdsAsRead(ids)
        }
    }

    suspend fun addNotification(
        title: String,
        body: String,
        category: NotificationCategory,
        targetRole: UserRole? = null,
        targetDepartmentId: String? = null,
        targetEmployeeId: String? = null
    ) {
        db.notificationDao().insert(
            NotificationEntity(
                id = "N-${UUID.randomUUID().toString().take(8)}",
                title = title,
                body = body,
                category = category.name,
                targetRole = targetRole?.name,
                targetDepartmentId = targetDepartmentId,
                targetEmployeeId = targetEmployeeId,
                isRead = false,
                createdAtEpochMs = System.currentTimeMillis(),
                createdAtIso = HrRulesEngine.nowReadable()
            )
        )
    }
}
