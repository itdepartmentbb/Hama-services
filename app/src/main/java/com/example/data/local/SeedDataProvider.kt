package com.example.data.local

import com.example.data.local.entity.AppSettingsEntity
import com.example.data.local.entity.DepartmentEntity
import com.example.data.local.entity.EmployeeEntity
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.local.entity.NotificationEntity
import com.example.domain.model.AppConstants
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.NotificationCategory
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.UserRole

object SeedDataProvider {

    val defaultSettings = AppSettingsEntity(
        id = 1,
        appsScriptUrl = AppConstants.DEFAULT_APPS_SCRIPT_URL,
        retirementAlertYears = AppConstants.DEFAULT_RETIREMENT_ALERT_YEARS,
        soundEnabled = true
    )

    val departments: List<DepartmentEntity> = listOf(
        DepartmentEntity("dept_studies", "الدراسات الفنية", "D01", "studies", "1234", "م. سامر الحسن", "م. ريم العلي"),
        DepartmentEntity("dept_execution", "التنفيذ والإشراف", "D02", "execution", "1234", "م. وائل الدندشي", "م. باسل خوري"),
        DepartmentEntity("dept_machinery", "الآليات", "D03", "machinery", "1234", "م. خالد التركاوي", "م. مهند حمود"),
        DepartmentEntity("dept_maintenance", "الصيانة", "D04", "maintenance", "1234", "م. نزار الشعار", "أ. علاء بركات"),
        DepartmentEntity("dept_admin", "الشؤون الإدارية", "D05", "admin_affairs", "1234", "أ. فراس النابلسي", "أ. سوسن حيدر"),
        DepartmentEntity("dept_it", "المعلوماتية", "D06", "informatics", "1234", "م. يزن مصطفى", "م. دانا سليمان"),
        DepartmentEntity("dept_hr", "الموارد البشرية", "D07", "hr_dept", "1234", "أ. غسان العبدو", "أ. هبة القاسم"),
        DepartmentEntity("dept_contracts", "العقود", "D08", "contracts", "1234", "أ. طلال الشامي", "أ. لميس الأحمد"),
        DepartmentEntity("dept_planning", "التخطيط", "D09", "planning", "1234", "م. عمار العيسى", "م. نغم المحمود"),
        DepartmentEntity("dept_audit", "الرقابة الداخلية", "D10", "internal_audit", "1234", "أ. مازن الخطيب", "أ. رشا الفارس")
    )

    fun employees(): List<EmployeeEntity> {
        val monthKey = HrRulesEngine.currentMonthKey()
        return listOf(
            // Studies (includes 22y & 24y service for retirement dashboard!)
            EmployeeEntity("emp_01", "1001", "م. حسام الدين الشعار", "مهندس مدني أول", "dept_studies", "2014-05-10", 6, 2.0, monthKey, 4, "1234"),
            EmployeeEntity("emp_02", "1002", "م. عبد الكريم البرازي", "كبير مهندسي الدراسات الإنشائية", "dept_studies", "2002-03-14", 8, 1.5, monthKey, 5, "1234"),
            EmployeeEntity("emp_03", "1003", "م. سلمى الخطيب", "مهندسة معمارية", "dept_studies", "2004-07-01", 4, 0.0, monthKey, 3, "1234"),
            EmployeeEntity("emp_04", "1004", "م. رامي الحموي", "مهندس طرق وجسور", "dept_studies", "2023-02-15", 3, 2.0, monthKey, 2, "1234"),

            // Execution & Supervision
            EmployeeEntity("emp_05", "1005", "م. إياد المحمد", "مهندس إشراف ميداني", "dept_execution", "2001-09-20", 10, 3.0, monthKey, 7, "1234"),
            EmployeeEntity("emp_06", "1006", "م. لينا اليوسف", "مهندسة تنفيذ مشاريع", "dept_execution", "2018-04-12", 5, 1.0, monthKey, 6, "1234"),

            // Machinery
            EmployeeEntity("emp_07", "1007", "أ. محمود الدرويش", "رئيس ورشة الآليات الثقيلة", "dept_machinery", "2000-11-05", 11, 2.0, monthKey, 3, "1234"),
            EmployeeEntity("emp_08", "1008", "فني. زكريا الحاج", "فني صيانة هيدروليك", "dept_machinery", "2020-08-01", 4, 4.0, monthKey, 4, "1234"),

            // Maintenance
            EmployeeEntity("emp_09", "1009", "أ. رضوان العلي", "مشرف صيانة المباني", "dept_maintenance", "2003-06-18", 9, 1.0, monthKey, 5, "1234"),
            EmployeeEntity("emp_10", "1010", "فني. عمر السعيد", "فني كهرباء وتحكم", "dept_maintenance", "2022-01-10", 2, 0.0, monthKey, 3, "1234"),

            // Admin Affairs
            EmployeeEntity("emp_11", "1011", "أ. ندى المصري", "رئيسة الديوان العام", "dept_admin", "2002-01-22", 7, 2.5, monthKey, 2, "1234"),
            EmployeeEntity("emp_12", "1012", "أ. طارق الأسعد", "منسق معاملات إدارية", "dept_admin", "2019-10-03", 6, 1.5, monthKey, 1, "1234"),

            // Informatics
            EmployeeEntity("emp_13", "1013", "م. تيمور الكيلاني", "مهندس شبكات ونظم", "dept_it", "2017-03-11", 4, 1.0, monthKey, 4, "1234"),
            EmployeeEntity("emp_14", "1014", "م. نور الهدى عيسى", "مطورة أنظمة قواعد بيانات", "dept_it", "2023-06-01", 2, 0.5, monthKey, 2, "1234"),

            // Human Resources
            EmployeeEntity("emp_15", "1015", "أ. بسام الحوراني", "أخصائي شؤون ذاتية", "dept_hr", "2004-02-10", 12, 2.0, monthKey, 2, "1234"),
            EmployeeEntity("emp_16", "1016", "أ. رنا السالم", "مسؤولة أرشفة وإجازات", "dept_hr", "2021-05-19", 3, 1.0, monthKey, 1, "1234"),

            // Contracts
            EmployeeEntity("emp_17", "1017", "أ. جهاد السليمان", "خبير مناقصات وعقود", "dept_contracts", "2000-05-01", 10, 0.0, monthKey, 4, "1234"),
            EmployeeEntity("emp_18", "1018", "أ. مرح خليل", "محررة عقود إنشائية", "dept_contracts", "2018-09-14", 5, 2.0, monthKey, 2, "1234"),

            // Planning
            EmployeeEntity("emp_19", "1019", "م. باسل العوض", "خبير تخطيط وإحصاء", "dept_planning", "2003-10-07", 8, 1.5, monthKey, 3, "1234"),
            EmployeeEntity("emp_20", "1020", "م. آلاء الخالد", "مهندسة متابعة خطط", "dept_planning", "2022-04-25", 4, 0.0, monthKey, 2, "1234"),

            // Internal Audit
            EmployeeEntity("emp_21", "1021", "أ. كمال النجار", "مفتش مالي وإداري أول", "dept_audit", "1999-12-01", 14, 1.0, monthKey, 5, "1234"),
            EmployeeEntity("emp_22", "1022", "أ. ديما رستم", "مدققة عقود وأضابير", "dept_audit", "2016-07-12", 5, 2.0, monthKey, 3, "1234")
        )
    }

    fun initialRequests(): List<LeaveRequestEntity> {
        val now = System.currentTimeMillis()
        val today = HrRulesEngine.todayIso()
        return listOf(
            // 1. Final Approved Daily Leave for emp_01 (ready for instant PDF receipt preview!)
            LeaveRequestEntity(
                id = "REQ-1001",
                referenceNumber = "HTSD-2026-1001",
                fingerprint = HrRulesEngine.buildFingerprint("emp_01", RequestType.DAILY_LEAVE, "2026-12-02", "2026-12-04"),
                employeeId = "emp_01",
                employeeName = "م. حسام الدين الشعار",
                employeeJobTitle = "مهندس مدني أول",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.DAILY_LEAVE.name,
                startDateIso = "2026-12-02",
                endDateIso = "2026-12-04",
                daysCount = 3,
                notes = "ظروف عائلية طارئة مع تكليف الزميل بمتابعة المخططات.",
                status = RequestStatus.FINAL_APPROVED.name,
                deptActionBy = "م. سامر الحسن",
                deptActionAtIso = "2026-12-01 09:15",
                managerActionBy = AppConstants.GENERAL_MANAGER_NAME,
                managerActionAtIso = "2026-12-01 11:40",
                cloudSyncStatus = CloudSyncStatus.SYNCED.name,
                cloudSyncMessage = "تم الترحيل للسحابة بنجاح",
                createdAtEpochMs = now - 86_400_000L * 12,
                createdAtIso = "2026-12-01 08:30"
            ),
            // 2. Final Approved Individual Mission for emp_01 (also ready for PDF receipt!)
            LeaveRequestEntity(
                id = "REQ-1002",
                referenceNumber = "HTSD-2026-1002",
                fingerprint = HrRulesEngine.buildFingerprint("emp_01", RequestType.INDIVIDUAL_MISSION, "2026-12-08", "2026-12-08"),
                employeeId = "emp_01",
                employeeName = "م. حسام الدين الشعار",
                employeeJobTitle = "مهندس مدني أول",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.INDIVIDUAL_MISSION.name,
                startDateIso = "2026-12-08",
                endDateIso = "2026-12-08",
                daysCount = 1,
                startTime = "08:30",
                endTime = "14:00",
                destination = "مشروع طريق حماة - مصياف (المحور الغربي)",
                missionReason = "كشف فني ميداني ومطابقة مناسيب العبارات الصندوقية.",
                notes = "العودة مع التقرير الهندسي المصوّر.",
                status = RequestStatus.FINAL_APPROVED.name,
                deptActionBy = "م. سامر الحسن",
                deptActionAtIso = "2026-12-07 10:00",
                managerActionBy = AppConstants.GENERAL_MANAGER_NAME,
                managerActionAtIso = "2026-12-07 13:20",
                cloudSyncStatus = CloudSyncStatus.SYNCED.name,
                cloudSyncMessage = "تم الترحيل للسحابة بنجاح",
                createdAtEpochMs = now - 86_400_000L * 6,
                createdAtIso = "2026-12-07 09:00"
            ),
            // 3. Pending Dept Request for emp_01 (can be cancelled by employee, or approved by dept_studies!)
            LeaveRequestEntity(
                id = "REQ-1003",
                referenceNumber = "HTSD-2026-1003",
                fingerprint = HrRulesEngine.buildFingerprint("emp_01", RequestType.HOURLY_LEAVE, today, today),
                employeeId = "emp_01",
                employeeName = "م. حسام الدين الشعار",
                employeeJobTitle = "مهندس مدني أول",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.HOURLY_LEAVE.name,
                startDateIso = today,
                endDateIso = today,
                hoursCount = 2.0,
                startTime = "11:00",
                endTime = "13:00",
                notes = "مراجعة مديرية المالية لاستكمال براءة الذمة السنوية.",
                status = RequestStatus.PENDING_DEPT.name,
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 3_600_000L * 4,
                createdAtIso = "$today 08:15"
            ),
            // 4 & 5. Two concurrent leaves in dept_studies for same date range -> triggers Smart Dept Overlap Alert!
            LeaveRequestEntity(
                id = "REQ-1004",
                referenceNumber = "HTSD-2026-1004",
                fingerprint = HrRulesEngine.buildFingerprint("emp_02", RequestType.DAILY_LEAVE, "2026-12-15", "2026-12-17"),
                employeeId = "emp_02",
                employeeName = "م. عبد الكريم البرازي",
                employeeJobTitle = "كبير مهندسي الدراسات الإنشائية",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.DAILY_LEAVE.name,
                startDateIso = "2026-12-15",
                endDateIso = "2026-12-17",
                daysCount = 3,
                notes = "إجازة اعتيادية سنوية.",
                status = RequestStatus.PENDING_DEPT.name,
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 3_600_000L * 2,
                createdAtIso = "$today 09:40"
            ),
            LeaveRequestEntity(
                id = "REQ-1005",
                referenceNumber = "HTSD-2026-1005",
                fingerprint = HrRulesEngine.buildFingerprint("emp_03", RequestType.DAILY_LEAVE, "2026-12-15", "2026-12-16"),
                employeeId = "emp_03",
                employeeName = "م. سلمى الخطيب",
                employeeJobTitle = "مهندسة معمارية",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.DAILY_LEAVE.name,
                startDateIso = "2026-12-15",
                endDateIso = "2026-12-16",
                daysCount = 2,
                notes = "سفر عائلي قصير.",
                status = RequestStatus.DEPT_APPROVED.name,
                deptActionBy = "م. سامر الحسن",
                deptActionAtIso = "$today 10:15",
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 86_400_000L,
                createdAtIso = "2026-12-13 13:10"
            ),
            // 6. Dept Approved Group Mission waiting for General Manager final signature!
            LeaveRequestEntity(
                id = "REQ-1006",
                referenceNumber = "HTSD-2026-1006",
                fingerprint = HrRulesEngine.buildFingerprint("emp_05", RequestType.GROUP_MISSION, "2026-12-15", "2026-12-15"),
                employeeId = "emp_05",
                employeeName = "م. إياد المحمد",
                employeeJobTitle = "مهندس إشراف ميداني",
                departmentId = "dept_execution",
                departmentName = "التنفيذ والإشراف",
                type = RequestType.GROUP_MISSION.name,
                startDateIso = "2026-12-15",
                endDateIso = "2026-12-15",
                daysCount = 1,
                startTime = "08:00",
                endTime = "15:00",
                destination = "بلدة سلمية - مشروع تأهيل مدرسة النور",
                missionReason = "استلام أولي لأعمال الإكساء والتمديدات الصحية.",
                participantIdsCsv = "emp_05,emp_06,emp_10",
                participantNamesCsv = "م. إياد المحمد، م. لينا اليوسف، فني. عمر السعيد",
                notes = "لجنة الاستلام الميدانية المشتركة.",
                status = RequestStatus.DEPT_APPROVED.name,
                deptActionBy = "م. وائل الدندشي",
                deptActionAtIso = "$today 09:50",
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 86_400_000L * 2,
                createdAtIso = "2026-12-12 11:20"
            ),
            // 7. Dept Approved Medical Report waiting for General Manager
            LeaveRequestEntity(
                id = "REQ-1007",
                referenceNumber = "HTSD-2026-1007",
                fingerprint = HrRulesEngine.buildFingerprint("emp_11", RequestType.MEDICAL_REPORT, "2026-12-12", "2026-12-14"),
                employeeId = "emp_11",
                employeeName = "أ. ندى المصري",
                employeeJobTitle = "رئيسة الديوان العام",
                departmentId = "dept_admin",
                departmentName = "الشؤون الإدارية",
                type = RequestType.MEDICAL_REPORT.name,
                startDateIso = "2026-12-12",
                endDateIso = "2026-12-14",
                daysCount = 3,
                medicalReportNumber = "MED-HAMA-9941",
                medicalAuthority = "اللجنة الطبية الفاحصة بحماة",
                notes = "توصية بالراحة التامة لمدة ثلاثة أيام.",
                status = RequestStatus.DEPT_APPROVED.name,
                deptActionBy = "أ. فراس النابلسي",
                deptActionAtIso = "2026-12-13 08:45",
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 86_400_000L * 2,
                createdAtIso = "2026-12-12 14:00"
            ),
            // 8. Final Approved in Machinery (pending cloud sync example so manager sees sync retry too!)
            LeaveRequestEntity(
                id = "REQ-1008",
                referenceNumber = "HTSD-2026-1008",
                fingerprint = HrRulesEngine.buildFingerprint("emp_07", RequestType.INDIVIDUAL_MISSION, today, today),
                employeeId = "emp_07",
                employeeName = "أ. محمود الدرويش",
                employeeJobTitle = "رئيس ورشة الآليات الثقيلة",
                departmentId = "dept_machinery",
                departmentName = "الآليات",
                type = RequestType.INDIVIDUAL_MISSION.name,
                startDateIso = today,
                endDateIso = today,
                daysCount = 1,
                startTime = "09:00",
                endTime = "13:30",
                destination = "محطة وقود وآليات صوران",
                missionReason = "فحص وتزويد قلابات المديرية بالقطع التبديلية.",
                notes = "مهمة دورية معتمدة.",
                status = RequestStatus.FINAL_APPROVED.name,
                deptActionBy = "م. خالد التركاوي",
                deptActionAtIso = "2026-12-13 12:10",
                managerActionBy = AppConstants.GENERAL_MANAGER_NAME,
                managerActionAtIso = "2026-12-13 14:30",
                cloudSyncStatus = CloudSyncStatus.QUEUED_OFFLINE.name,
                cloudSyncMessage = "بانتظار إعادة المزامنة للسحابة",
                isOfflineQueued = true,
                createdAtEpochMs = now - 86_400_000L * 3,
                createdAtIso = "2026-12-11 10:15"
            ),
            // 9. Final Approved in IT
            LeaveRequestEntity(
                id = "REQ-1009",
                referenceNumber = "HTSD-2026-1009",
                fingerprint = HrRulesEngine.buildFingerprint("emp_13", RequestType.HOURLY_LEAVE, "2026-12-10", "2026-12-10"),
                employeeId = "emp_13",
                employeeName = "م. تيمور الكيلاني",
                employeeJobTitle = "مهندس شبكات ونظم",
                departmentId = "dept_it",
                departmentName = "المعلوماتية",
                type = RequestType.HOURLY_LEAVE.name,
                startDateIso = "2026-12-10",
                endDateIso = "2026-12-10",
                hoursCount = 1.5,
                startTime = "12:30",
                endTime = "14:00",
                notes = "مراجعة طبية قصيرة.",
                status = RequestStatus.FINAL_APPROVED.name,
                deptActionBy = "م. يزن مصطفى",
                deptActionAtIso = "2026-12-09 13:00",
                managerActionBy = AppConstants.GENERAL_MANAGER_NAME,
                managerActionAtIso = "2026-12-09 14:40",
                cloudSyncStatus = CloudSyncStatus.SYNCED.name,
                cloudSyncMessage = "تم الترحيل للسحابة بنجاح",
                createdAtEpochMs = now - 86_400_000L * 5,
                createdAtIso = "2026-12-09 11:00"
            ),
            // 10. Rejected by Dept example for emp_01
            LeaveRequestEntity(
                id = "REQ-1010",
                referenceNumber = "HTSD-2026-1010",
                fingerprint = HrRulesEngine.buildFingerprint("emp_01", RequestType.DAILY_LEAVE, "2026-11-24", "2026-11-26"),
                employeeId = "emp_01",
                employeeName = "م. حسام الدين الشعار",
                employeeJobTitle = "مهندس مدني أول",
                departmentId = "dept_studies",
                departmentName = "الدراسات الفنية",
                type = RequestType.DAILY_LEAVE.name,
                startDateIso = "2026-11-24",
                endDateIso = "2026-11-26",
                daysCount = 3,
                notes = "إجازة اعتيادية.",
                status = RequestStatus.REJECTED_DEPT.name,
                rejectionReason = "تزامن موعد الإجازة مع تسليم أضابير مناقصة الجسر الجنوبي.",
                deptActionBy = "م. سامر الحسن",
                deptActionAtIso = "2026-11-23 11:00",
                cloudSyncStatus = CloudSyncStatus.NOT_APPLICABLE.name,
                createdAtEpochMs = now - 86_400_000L * 20,
                createdAtIso = "2026-11-23 09:05"
            ),
            // 11. Today's active leave in Contracts
            LeaveRequestEntity(
                id = "REQ-1011",
                referenceNumber = "HTSD-2026-1011",
                fingerprint = HrRulesEngine.buildFingerprint("emp_18", RequestType.DAILY_LEAVE, today, today),
                employeeId = "emp_18",
                employeeName = "أ. مرح خليل",
                employeeJobTitle = "محررة عقود إنشائية",
                departmentId = "dept_contracts",
                departmentName = "العقود",
                type = RequestType.DAILY_LEAVE.name,
                startDateIso = today,
                endDateIso = today,
                daysCount = 1,
                notes = "إجازة يومية معتمدة.",
                status = RequestStatus.FINAL_APPROVED.name,
                deptActionBy = "أ. طلال الشامي",
                deptActionAtIso = "2026-12-13 10:00",
                managerActionBy = AppConstants.GENERAL_MANAGER_NAME,
                managerActionAtIso = "2026-12-13 13:00",
                cloudSyncStatus = CloudSyncStatus.SYNCED.name,
                cloudSyncMessage = "تم الترحيل للسحابة بنجاح",
                createdAtEpochMs = now - 86_400_000L * 2,
                createdAtIso = "2026-12-13 09:00"
            )
        )
    }

    fun initialNotifications(): List<NotificationEntity> {
        val now = System.currentTimeMillis()
        val today = HrRulesEngine.todayIso()
        return listOf(
            NotificationEntity(
                id = "NOTIF-1",
                title = "اعتماد نهائي لطلب الإجازة اليومية",
                body = "تم اعتماد طلبك رقم HTSD-2026-1001 من المدير العام ويمكنك الآن حفظ إيصال الـ PDF.",
                category = NotificationCategory.APPROVALS.name,
                targetRole = UserRole.EMPLOYEE.name,
                targetEmployeeId = "emp_01",
                isRead = false,
                createdAtEpochMs = now - 1_800_000L,
                createdAtIso = "$today 10:30"
            ),
            NotificationEntity(
                id = "NOTIF-2",
                title = "تنبيه تداخل إجازات في قسم الدراسات الفنية",
                body = "يوجد موظفان من قسم الدراسات الفنية في إجازة متداخلة بتاريخ 2026-12-15.",
                category = NotificationCategory.ADMIN_ALERTS.name,
                targetRole = UserRole.DEPARTMENT_HEAD.name,
                targetDepartmentId = "dept_studies",
                isRead = false,
                createdAtEpochMs = now - 3_600_000L,
                createdAtIso = "$today 09:50"
            ),
            NotificationEntity(
                id = "NOTIF-3",
                title = "مؤشر التقاعد السنوي (6 موظفين)",
                body = "يوجد 6 موظفين في المديرية تجاوزت خدمتهم 20 عاماً في لوحة التقاعد.",
                category = NotificationCategory.ADMIN_ALERTS.name,
                targetRole = UserRole.GENERAL_MANAGER.name,
                isRead = false,
                createdAtEpochMs = now - 7_200_000L,
                createdAtIso = "$today 08:45"
            ),
            NotificationEntity(
                id = "NOTIF-4",
                title = "طلب بانتظار المزامنة السحابية",
                body = "الطلب HTSD-2026-1008 بانتظار الترحيل إلى Google Sheets.",
                category = NotificationCategory.CLOUD_SYNC.name,
                targetRole = UserRole.GENERAL_MANAGER.name,
                isRead = false,
                createdAtEpochMs = now - 5_400_000L,
                createdAtIso = "$today 09:10"
            )
        )
    }
}
