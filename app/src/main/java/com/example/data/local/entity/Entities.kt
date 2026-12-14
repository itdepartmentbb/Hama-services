package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "departments")
data class DepartmentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val code: String,
    val username: String,
    val password: String,
    val headName: String,
    val assistantName: String
)

@Entity(tableName = "employees")
data class EmployeeEntity(
    @PrimaryKey val id: String,
    val employeeCode: String,
    val fullName: String,
    val jobTitle: String,
    val departmentId: String,
    val hireDateIso: String,
    val annualDaysUsed: Int,
    val monthlyHoursUsed: Double,
    val monthlyHoursMonthKey: String,
    val missionsCompleted: Int,
    val password: String
)

@Entity(
    tableName = "leave_requests",
    indices = [
        Index(value = ["fingerprint"]),
        Index(value = ["employeeId"]),
        Index(value = ["departmentId"]),
        Index(value = ["status"])
    ]
)
data class LeaveRequestEntity(
    @PrimaryKey val id: String,
    val referenceNumber: String,
    val fingerprint: String,
    val employeeId: String,
    val employeeName: String,
    val employeeJobTitle: String,
    val departmentId: String,
    val departmentName: String,
    val type: String, // RequestType.name
    val specialSubtype: String? = null, // SpecialLeaveSubtype.name
    val specialOtherNote: String? = null,
    val startDateIso: String,
    val endDateIso: String,
    val daysCount: Int = 0,
    val hoursCount: Double = 0.0,
    val startTime: String? = null,
    val endTime: String? = null,
    val destination: String? = null,
    val missionReason: String? = null,
    val participantIdsCsv: String? = null,
    val participantNamesCsv: String? = null,
    val medicalReportNumber: String? = null,
    val medicalAuthority: String? = null,
    val notes: String = "",
    val status: String, // RequestStatus.name
    val rejectionReason: String? = null,
    val deptActionBy: String? = null,
    val deptActionAtIso: String? = null,
    val managerActionBy: String? = null,
    val managerActionAtIso: String? = null,
    val cloudSyncStatus: String, // CloudSyncStatus.name
    val cloudSyncMessage: String? = null,
    val isOfflineQueued: Boolean = false,
    val createdAtEpochMs: Long,
    val createdAtIso: String
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val title: String,
    val body: String,
    val category: String, // NotificationCategory.name
    val targetRole: String? = null, // UserRole.name or null for all
    val targetDepartmentId: String? = null,
    val targetEmployeeId: String? = null,
    val isRead: Boolean = false,
    val createdAtEpochMs: Long,
    val createdAtIso: String
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val appsScriptUrl: String,
    val retirementAlertYears: Int,
    val soundEnabled: Boolean,
    val lastCloudTestResult: String? = null,
    val lastCloudTestAtIso: String? = null
)
