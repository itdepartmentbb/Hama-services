package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.SeedDataProvider
import com.example.data.local.entity.AppSettingsEntity
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.NotificationEntity
import com.example.data.remote.GoogleSheetsSyncService
import com.example.data.repository.HrRepository
import com.example.data.repository.RepoActionResult
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.NotificationCategory
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import com.example.domain.model.ToastBannerMessage
import com.example.domain.model.UserRole
import com.example.domain.model.UserSession
import com.example.util.DeviceNotificationHelper
import com.example.util.NetworkMonitor
import com.example.util.OfficialPdfReceiptGenerator
import com.example.util.SoundAlertHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

data class PdfPreviewState(
    val request: LeaveRequestEntity,
    val file: File,
    val previewBitmap: Bitmap?
)

data class HrUiState(
    val isReady: Boolean = false,
    val session: UserSession? = null,
    val isOnline: Boolean = true,
    val departments: List<DepartmentEntity> = emptyList(),
    val employees: List<EmployeeEntity> = emptyList(),
    val requests: List<LeaveRequestEntity> = emptyList(),
    val notifications: List<NotificationEntity> = emptyList(),
    val settings: AppSettingsEntity = SeedDataProvider.defaultSettings,
    val pendingSyncCount: Int = 0,
    val isSubmittingRequest: Boolean = false,
    val isSyncingCloud: Boolean = false,
    val isTestingCloud: Boolean = false,
    val isGeneratingPdf: Boolean = false,
    val loginError: String? = null,
    val toastBanner: ToastBannerMessage? = null,
    val pdfPreview: PdfPreviewState? = null
)

class HrViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getInstance(application)
    private val syncService = GoogleSheetsSyncService()
    private val repository = HrRepository(db, syncService)
    private val networkMonitor = NetworkMonitor(application)

    private val _session = MutableStateFlow<UserSession?>(null)
    private val _isReady = MutableStateFlow(false)
    private val _isSubmittingRequest = MutableStateFlow(false)
    private val _isSyncingCloud = MutableStateFlow(false)
    private val _isTestingCloud = MutableStateFlow(false)
    private val _isGeneratingPdf = MutableStateFlow(false)
    private val _loginError = MutableStateFlow<String?>(null)
    private val _toastBanner = MutableStateFlow<ToastBannerMessage?>(null)
    private val _pdfPreview = MutableStateFlow<PdfPreviewState?>(null)

    private var toastDismissJob: Job? = null
    private var previousOnlineState: Boolean? = null

    private val coreDataFlow = combine(
        repository.departmentsFlow,
        repository.employeesFlow,
        repository.requestsFlow,
        repository.notificationsFlow,
        repository.settingsFlow
    ) { depts, emps, reqs, notifs, settings ->
        CoreDataBundle(depts, emps, reqs, notifs, settings)
    }

    private val flagsFlow = combine(
        _isReady,
        _session,
        networkMonitor.isOnline,
        _isSubmittingRequest,
        _isSyncingCloud
    ) { ready, session, online, submitting, syncing ->
        UiFlagsBundle(ready, session, online, submitting, syncing)
    }

    private val transientFlow = combine(
        _isTestingCloud,
        _isGeneratingPdf,
        _loginError,
        _toastBanner,
        _pdfPreview
    ) { testing, genPdf, loginErr, toast, pdf ->
        TransientBundle(testing, genPdf, loginErr, toast, pdf)
    }

    val uiState: StateFlow<HrUiState> = combine(
        coreDataFlow,
        flagsFlow,
        transientFlow
    ) { core, flags, transient ->
        val filteredNotifications = filterNotificationsForSession(core.notifications, flags.session)
        val pendingCount = core.requests.count {
            it.isOfflineQueued ||
                (it.status == com.example.domain.model.RequestStatus.FINAL_APPROVED.name &&
                    it.cloudSyncStatus in listOf(
                        com.example.domain.model.CloudSyncStatus.QUEUED_OFFLINE.name,
                        com.example.domain.model.CloudSyncStatus.SYNC_FAILED.name
                    ))
        }
        HrUiState(
            isReady = flags.ready,
            session = flags.session,
            isOnline = flags.online,
            departments = core.departments,
            employees = core.employees,
            requests = core.requests,
            notifications = filteredNotifications,
            settings = core.settings,
            pendingSyncCount = pendingCount,
            isSubmittingRequest = flags.submitting,
            isSyncingCloud = flags.syncing,
            isTestingCloud = transient.testing,
            isGeneratingPdf = transient.genPdf,
            loginError = transient.loginError,
            toastBanner = transient.toast,
            pdfPreview = transient.pdf
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HrUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isReady.value = true
            if (networkMonitor.isOnline.value) {
                runAutoSyncIfNeeded(silentIfZero = true)
            }
        }

        // Observe connectivity changes for automatic offline queue sync
        viewModelScope.launch {
            networkMonitor.isOnline
                .collect { online ->
                    val prev = previousOnlineState
                    previousOnlineState = online
                    if (prev == false && online) {
                        showAlert(
                            title = "عاد الاتصال بالشبكة",
                            body = "جارٍ مزامنة الطلبات المعلّقة تلقائياً مع السحابة...",
                            category = NotificationCategory.CLOUD_SYNC
                        )
                        runAutoSyncIfNeeded(silentIfZero = false)
                    } else if (prev == true && !online) {
                        showAlert(
                            title = "وضع عدم الاتصال (Offline)",
                            body = "سيتم حفظ الطلبات الجديدة محلياً ومزامنتها فور عودة الإنترنت.",
                            category = NotificationCategory.CLOUD_SYNC
                        )
                    }
                }
        }
    }

    private fun filterNotificationsForSession(
        all: List<NotificationEntity>,
        session: UserSession?
    ): List<NotificationEntity> {
        if (session == null) return all
        return all.filter { n ->
            when (session.role) {
                UserRole.EMPLOYEE -> {
                    (n.targetRole == null || n.targetRole == UserRole.EMPLOYEE.name) &&
                        (n.targetEmployeeId == null || n.targetEmployeeId == session.employeeId)
                }
                UserRole.DEPARTMENT_HEAD -> {
                    (n.targetRole == null || n.targetRole == UserRole.DEPARTMENT_HEAD.name) &&
                        (n.targetDepartmentId == null || n.targetDepartmentId == session.departmentId)
                }
                UserRole.GENERAL_MANAGER -> {
                    n.targetRole == null || n.targetRole == UserRole.GENERAL_MANAGER.name
                }
            }
        }
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    fun loginEmployee(code: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            when (val res = repository.loginEmployee(code, password)) {
                is RepoActionResult.Success -> {
                    _session.value = res.data
                    showAlert("أهلاً بك", res.message, NotificationCategory.ADMIN_ALERTS)
                }
                is RepoActionResult.Error -> _loginError.value = res.message
            }
        }
    }

    fun loginDepartment(username: String, password: String) {
        viewModelScope.launch {
            _loginError.value = null
            when (val res = repository.loginDepartment(username, password)) {
                is RepoActionResult.Success -> {
                    _session.value = res.data
                    showAlert("تسجيل دخول القسم", res.message, NotificationCategory.ADMIN_ALERTS)
                }
                is RepoActionResult.Error -> _loginError.value = res.message
            }
        }
    }

    fun loginManager(username: String, password: String) {
        _loginError.value = null
        when (val res = repository.loginManager(username, password)) {
            is RepoActionResult.Success -> {
                _session.value = res.data
                showAlert("الإدارة العامة", res.message, NotificationCategory.ADMIN_ALERTS)
            }
            is RepoActionResult.Error -> _loginError.value = res.message
        }
    }

    fun quickDemoLogin(role: UserRole, departmentId: String? = null) {
        viewModelScope.launch {
            _loginError.value = null
            val session = repository.quickDemoSession(role, departmentId)
            _session.value = session
            showAlert(
                title = "دخول تجريبي سريع (${role.arabicTitle})",
                body = session.displayName,
                category = NotificationCategory.ADMIN_ALERTS
            )
        }
    }

    fun logout() {
        _session.value = null
        _loginError.value = null
    }

    fun submitRequest(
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
        onSuccess: () -> Unit
    ) {
        val empId = _session.value?.employeeId ?: return
        if (_isSubmittingRequest.value) return

        viewModelScope.launch {
            _isSubmittingRequest.value = true
            try {
                when (
                    val res = repository.submitRequest(
                        employeeId = empId,
                        type = type,
                        startDateIso = startDateIso,
                        endDateIso = endDateIso,
                        hoursCount = hoursCount,
                        startTime = startTime,
                        endTime = endTime,
                        destination = destination,
                        missionReason = missionReason,
                        participantIds = participantIds,
                        medicalReportNumber = medicalReportNumber,
                        medicalAuthority = medicalAuthority,
                        specialSubtype = specialSubtype,
                        specialOtherNote = specialOtherNote,
                        notes = notes,
                        isOnline = networkMonitor.isOnline.value
                    )
                ) {
                    is RepoActionResult.Success -> {
                        showAlert(
                            title = "تم تسجيل الطلب بنجاح",
                            body = res.message,
                            category = if (networkMonitor.isOnline.value) NotificationCategory.APPROVALS else NotificationCategory.CLOUD_SYNC
                        )
                        onSuccess()
                    }
                    is RepoActionResult.Error -> {
                        showAlert(
                            title = "تعذّر إرسال الطلب",
                            body = res.message,
                            category = NotificationCategory.APPROVALS,
                            isError = true
                        )
                    }
                }
            } finally {
                _isSubmittingRequest.value = false
            }
        }
    }

    fun cancelRequest(requestId: String) {
        val empId = _session.value?.employeeId ?: return
        viewModelScope.launch {
            when (val res = repository.cancelRequestByEmployee(requestId, empId)) {
                is RepoActionResult.Success -> showAlert("إلغاء الطلب", res.message, NotificationCategory.APPROVALS)
                is RepoActionResult.Error -> showAlert("تنبيه", res.message, NotificationCategory.APPROVALS, isError = true)
            }
        }
    }

    fun approveByDepartment(requestId: String) {
        val deptId = _session.value?.departmentId ?: return
        viewModelScope.launch {
            val dept = uiState.value.departments.find { it.id == deptId }
            val approver = dept?.headName ?: "رئيس القسم"
            when (val res = repository.approveByDepartment(requestId, approver)) {
                is RepoActionResult.Success -> showAlert("موافقة رئيس القسم", res.message, NotificationCategory.APPROVALS)
                is RepoActionResult.Error -> showAlert("خطأ", res.message, NotificationCategory.APPROVALS, isError = true)
            }
        }
    }

    fun rejectByDepartment(requestId: String, reason: String) {
        val deptId = _session.value?.departmentId ?: return
        viewModelScope.launch {
            val dept = uiState.value.departments.find { it.id == deptId }
            val approver = dept?.headName ?: "رئيس القسم"
            when (val res = repository.rejectByDepartment(requestId, approver, reason)) {
                is RepoActionResult.Success -> showAlert("تم رفض الطلب", res.message, NotificationCategory.APPROVALS)
                is RepoActionResult.Error -> showAlert("تنبيه", res.message, NotificationCategory.APPROVALS, isError = true)
            }
        }
    }

    fun finalApproveByManager(requestId: String) {
        val managerName = _session.value?.displayName ?: "المدير العام"
        viewModelScope.launch {
            _isSyncingCloud.value = true
            try {
                when (val res = repository.finalApproveByManager(requestId, managerName, networkMonitor.isOnline.value)) {
                    is RepoActionResult.Success -> {
                        val isErrorSync = res.data.cloudSyncStatus == com.example.domain.model.CloudSyncStatus.SYNC_FAILED.name
                        showAlert(
                            title = "اعتماد المدير العام",
                            body = res.message,
                            category = NotificationCategory.CLOUD_SYNC,
                            isError = isErrorSync
                        )
                    }
                    is RepoActionResult.Error -> {
                        showAlert("خطأ", res.message, NotificationCategory.APPROVALS, isError = true)
                    }
                }
            } finally {
                _isSyncingCloud.value = false
            }
        }
    }

    fun rejectByManager(requestId: String, reason: String) {
        val managerName = _session.value?.displayName ?: "المدير العام"
        viewModelScope.launch {
            when (val res = repository.rejectByManager(requestId, managerName, reason)) {
                is RepoActionResult.Success -> showAlert("رفض الطلب", res.message, NotificationCategory.APPROVALS)
                is RepoActionResult.Error -> showAlert("تنبيه", res.message, NotificationCategory.APPROVALS, isError = true)
            }
        }
    }

    fun retrySingleCloudSync(request: LeaveRequestEntity) {
        if (!networkMonitor.isOnline.value) {
            showAlert(
                title = "لا يوجد اتصال بالإنترنت",
                body = "يرجى الاتصال بالشبكة لإعادة الترحيل إلى Google Sheets.",
                category = NotificationCategory.CLOUD_SYNC,
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _isSyncingCloud.value = true
            try {
                val updated = repository.syncSingleRequestToCloud(request)
                val failed = updated.cloudSyncStatus == com.example.domain.model.CloudSyncStatus.SYNC_FAILED.name
                showAlert(
                    title = if (failed) "تعذّر الترحيل للسحابة" else "تحديث المزامنة السحابية",
                    body = updated.cloudSyncMessage ?: updated.cloudSyncStatus,
                    category = NotificationCategory.CLOUD_SYNC,
                    isError = failed
                )
            } finally {
                _isSyncingCloud.value = false
            }
        }
    }

    fun syncAllPendingNow() {
        if (!networkMonitor.isOnline.value) {
            showAlert(
                title = "وضع عدم الاتصال",
                body = "ستتم المزامنة تلقائياً فور توفر الاتصال بالإنترنت.",
                category = NotificationCategory.CLOUD_SYNC,
                isError = true
            )
            return
        }
        viewModelScope.launch {
            runAutoSyncIfNeeded(silentIfZero = false)
        }
    }

    private suspend fun runAutoSyncIfNeeded(silentIfZero: Boolean) {
        _isSyncingCloud.value = true
        try {
            val count = repository.syncPendingQueue()
            if (count > 0) {
                showAlert(
                    title = "اكتملت المزامنة السحابية",
                    body = "تمت مزامنة $count طلبات بنجاح مع السحابة.",
                    category = NotificationCategory.CLOUD_SYNC
                )
            } else if (!silentIfZero) {
                showAlert(
                    title = "السحابة محدّثة",
                    body = "لا توجد طلبات معلّقة بانتظار المزامنة.",
                    category = NotificationCategory.CLOUD_SYNC
                )
            }
        } finally {
            _isSyncingCloud.value = false
        }
    }

    fun changeDepartmentPassword(currentPass: String, newPass: String, onSuccess: () -> Unit) {
        val deptId = _session.value?.departmentId ?: return
        viewModelScope.launch {
            when (val res = repository.changeDepartmentPassword(deptId, currentPass, newPass)) {
                is RepoActionResult.Success -> {
                    showAlert("تحديث كلمة المرور", res.message, NotificationCategory.ADMIN_ALERTS)
                    onSuccess()
                }
                is RepoActionResult.Error -> {
                    showAlert("تعذّر التحديث", res.message, NotificationCategory.ADMIN_ALERTS, isError = true)
                }
            }
        }
    }

    fun saveManagerSettings(url: String, retirementYears: Int, soundEnabled: Boolean) {
        viewModelScope.launch {
            when (val res = repository.updateManagerSettings(url, retirementYears, soundEnabled)) {
                is RepoActionResult.Success -> showAlert("تم الحفظ", res.message, NotificationCategory.ADMIN_ALERTS)
                is RepoActionResult.Error -> showAlert("خطأ", res.message, NotificationCategory.ADMIN_ALERTS, isError = true)
            }
        }
    }

    fun testCloudConnection(url: String) {
        if (!networkMonitor.isOnline.value) {
            showAlert(
                title = "لا يوجد اتصال بالشبكة",
                body = "تأكد من تفعيل الإنترنت لاختبار رابط Google Apps Script.",
                category = NotificationCategory.CLOUD_SYNC,
                isError = true
            )
            return
        }
        viewModelScope.launch {
            _isTestingCloud.value = true
            try {
                when (val res = repository.testCloudConnection(url)) {
                    is RepoActionResult.Success -> showAlert("اختبار الاتصال بالسحابة", res.message, NotificationCategory.CLOUD_SYNC)
                    is RepoActionResult.Error -> showAlert("فشل الاتصال بالسحابة", res.message, NotificationCategory.CLOUD_SYNC, isError = true)
                }
            } finally {
                _isTestingCloud.value = false
            }
        }
    }

    fun toggleSound() {
        val current = uiState.value.settings.soundEnabled
        viewModelScope.launch {
            repository.toggleSound(!current)
        }
    }

    fun markVisibleNotificationsRead() {
        val ids = uiState.value.notifications.filter { !it.isRead }.map { it.id }
        viewModelScope.launch {
            repository.markNotificationsRead(ids)
        }
    }

    fun dismissToast() {
        toastDismissJob?.cancel()
        _toastBanner.value = null
    }

    fun openPdfReceipt(request: LeaveRequestEntity) {
        viewModelScope.launch {
            _isGeneratingPdf.value = true
            try {
                val context = getApplication<Application>()
                val emp = uiState.value.employees.find { it.id == request.employeeId }
                val pdfFile = OfficialPdfReceiptGenerator.generateReceiptPdf(context, request, emp)
                val previewBmp = renderPdfFirstPage(pdfFile)
                _pdfPreview.value = PdfPreviewState(request, pdfFile, previewBmp)
            } catch (e: Exception) {
                showAlert(
                    title = "خطأ في توليد الإيصال",
                    body = "تعذّر إنشاء ملف PDF: ${e.localizedMessage ?: ""}",
                    category = NotificationCategory.ADMIN_ALERTS,
                    isError = true
                )
            } finally {
                _isGeneratingPdf.value = false
            }
        }
    }

    fun closePdfPreview() {
        _pdfPreview.value = null
    }

    fun saveCurrentPdfToDownloads() {
        val file = _pdfPreview.value?.file ?: return
        viewModelScope.launch {
            val res = OfficialPdfReceiptGenerator.saveToDownloads(getApplication(), file)
            res.onSuccess { msg ->
                showAlert("حفظ الإيصال", msg, NotificationCategory.ADMIN_ALERTS)
            }.onFailure { err ->
                showAlert("تعذّر الحفظ", err.localizedMessage ?: "خطأ غير متوقع", NotificationCategory.ADMIN_ALERTS, isError = true)
            }
        }
    }

    private suspend fun renderPdfFirstPage(file: File): Bitmap? = withContext(Dispatchers.IO) {
        try {
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (renderer.pageCount > 0) {
                        renderer.openPage(0).use { page ->
                            val scale = 2
                            val bmp = Bitmap.createBitmap(
                                page.width * scale,
                                page.height * scale,
                                Bitmap.Config.ARGB_8888
                            )
                            bmp.eraseColor(android.graphics.Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            bmp
                        }
                    } else null
                }
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun showAlert(
        title: String,
        body: String,
        category: NotificationCategory,
        isError: Boolean = false
    ) {
        val context = getApplication<Application>()
        val soundEnabled = uiState.value.settings.soundEnabled
        SoundAlertHelper.playGentleChime(soundEnabled)
        DeviceNotificationHelper.postNotification(
            context = context,
            title = title,
            body = body,
            notificationId = (System.currentTimeMillis() % 100_000).toInt()
        )

        _toastBanner.value = ToastBannerMessage(
            id = UUID.randomUUID().toString(),
            title = title,
            body = body,
            category = category,
            isError = isError
        )
        toastDismissJob?.cancel()
        toastDismissJob = viewModelScope.launch {
            delay(4200)
            _toastBanner.value = null
        }
    }

    private data class CoreDataBundle(
        val departments: List<DepartmentEntity>,
        val employees: List<EmployeeEntity>,
        val requests: List<LeaveRequestEntity>,
        val notifications: List<NotificationEntity>,
        val settings: AppSettingsEntity
    )

    private data class UiFlagsBundle(
        val ready: Boolean,
        val session: UserSession?,
        val online: Boolean,
        val submitting: Boolean,
        val syncing: Boolean
    )

    private data class TransientBundle(
        val testing: Boolean,
        val genPdf: Boolean,
        val loginError: String?,
        val toast: ToastBannerMessage?,
        val pdf: PdfPreviewState?
    )
}
