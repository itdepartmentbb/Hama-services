package com.example.domain.model

enum class UserRole(val arabicTitle: String) {
    EMPLOYEE("موظف"),
    DEPARTMENT_HEAD("رئيس قسم"),
    GENERAL_MANAGER("المدير العام")
}

enum class RequestType(
    val arabicTitle: String,
    val shortTitle: String,
    val deductsAnnualLeave: Boolean = false,
    val deductsHourlyLeave: Boolean = false
) {
    DAILY_LEAVE(
        arabicTitle = "إجازة يومية",
        shortTitle = "يومية",
        deductsAnnualLeave = true
    ),
    HOURLY_LEAVE(
        arabicTitle = "إجازة ساعية",
        shortTitle = "ساعية",
        deductsHourlyLeave = true
    ),
    INDIVIDUAL_MISSION(
        arabicTitle = "مهمة عمل فردية",
        shortTitle = "مهمة فردية"
    ),
    GROUP_MISSION(
        arabicTitle = "مهمة عمل جماعية",
        shortTitle = "مهمة جماعية"
    ),
    MEDICAL_REPORT(
        arabicTitle = "تقرير طبي",
        shortTitle = "تقرير طبي"
    ),
    SPECIAL_LEAVE(
        arabicTitle = "إجازة خاصة بلا أجر وغير ذلك",
        shortTitle = "إجازة خاصة"
    )
}

enum class SpecialLeaveSubtype(val arabicTitle: String) {
    MATERNITY("إجازة أمومة"),
    MARRIAGE("إجازة زواج"),
    BEREAVEMENT("إجازة وفاة"),
    UNPAID_SPECIAL("إجازة خاصة بلا أجر"),
    OTHER("أخرى")
}

enum class RequestStatus(val arabicTitle: String) {
    PENDING_DEPT("بانتظار رئيس القسم"),
    DEPT_APPROVED("بانتظار المدير العام"),
    FINAL_APPROVED("معتمد نهائياً"),
    REJECTED_DEPT("مرفوض من القسم"),
    REJECTED_MANAGER("مرفوض من المدير"),
    CANCELLED("ملغى")
}

enum class CloudSyncStatus(val arabicTitle: String) {
    NOT_APPLICABLE("قيد المعالجة الداخلية"),
    QUEUED_OFFLINE("بانتظار المزامنة"),
    SYNCED("تم الترحيل للسحابة"),
    ALREADY_EXISTS("موجود مسبقاً"),
    SYNC_FAILED("تعذّر الترحيل")
}

enum class NotificationCategory(val arabicTitle: String) {
    ALL("الكل"),
    APPROVALS("الموافقات والرفض"),
    CLOUD_SYNC("تنبيهات المزامنة السحابية"),
    ADMIN_ALERTS("تنبيهات إدارية")
}

data class ServiceDuration(
    val years: Int,
    val months: Int,
    val days: Int,
    val remainingToRetirementYears: Int,
    val remainingToRetirementMonths: Int
)

data class UserSession(
    val role: UserRole,
    val employeeId: String? = null,
    val departmentId: String? = null,
    val displayName: String,
    val subtitle: String
)

data class ToastBannerMessage(
    val id: String,
    val title: String,
    val body: String,
    val category: NotificationCategory,
    val isError: Boolean = false
)

object AppConstants {
    const val DEFAULT_APPS_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbypjRSs1k2QIS_iho-J3XKzvmz9506dERd19iLox0o3crTTVT846hK9uD133_rYxDBQgg/exec"
    const val MAX_HOURLY_PER_REQUEST = 2.0
    const val MAX_HOURLY_PER_MONTH = 8.0
    const val STATUTORY_RETIREMENT_SERVICE_YEARS = 30
    const val DEFAULT_RETIREMENT_ALERT_YEARS = 20
    const val GENERAL_MANAGER_USERNAME = "gm_hama"
    const val GENERAL_MANAGER_PASSWORD = "123456"
    const val GENERAL_MANAGER_NAME = "المهندس طارق عبد الرحمن الحلبي"
}
