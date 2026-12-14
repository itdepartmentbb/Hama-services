package com.example.data.remote

import com.example.data.local.entity.LeaveRequestEntity
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.util.concurrent.TimeUnit

sealed class CloudSyncResult {
    data class Success(val status: CloudSyncStatus, val message: String) : CloudSyncResult()
    data class Failure(val message: String) : CloudSyncResult()
}

class GoogleSheetsSyncService {

    private val client: OkHttpClient = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    private val jsonMediaType = "application/json; charset=utf-8".toMediaType()

    suspend fun syncApprovedRequest(
        webAppUrl: String,
        requestEntity: LeaveRequestEntity
    ): CloudSyncResult = withContext(Dispatchers.IO) {
        val trimmedUrl = webAppUrl.trim()
        if (trimmedUrl.isBlank() || !trimmedUrl.startsWith("http")) {
            return@withContext CloudSyncResult.Failure("رابط Google Apps Script غير صالح")
        }

        try {
            val payload = JSONObject().apply {
                buildPayloadMap(requestEntity).forEach { (key, value) ->
                    put(key, value)
                }
            }

            val httpRequest = Request.Builder()
                .url(trimmedUrl)
                .post(payload.toString().toRequestBody(jsonMediaType))
                .addHeader("Accept", "application/json")
                .build()

            client.newCall(httpRequest).execute().use { response ->
                val bodyText = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    return@withContext CloudSyncResult.Failure(
                        "خطأ من الخادم السحابي (${response.code})"
                    )
                }

                val parsedStatus = parseCloudStatus(bodyText)
                val msg = when (parsedStatus) {
                    CloudSyncStatus.ALREADY_EXISTS -> "موجود مسبقاً في Google Sheets (منع التكرار)"
                    CloudSyncStatus.SYNCED -> "تم الترحيل بنجاح إلى Google Sheets"
                    else -> "تعذّر تأكيد الترحيل"
                }
                CloudSyncResult.Success(parsedStatus, msg)
            }
        } catch (e: Exception) {
            CloudSyncResult.Failure("تعذّر الاتصال بالسحابة: ${e.localizedMessage ?: "خطأ شبكة"}")
        }
    }

    suspend fun testConnection(webAppUrl: String): CloudSyncResult = withContext(Dispatchers.IO) {
        val trimmedUrl = webAppUrl.trim()
        if (trimmedUrl.isBlank() || !trimmedUrl.startsWith("http")) {
            return@withContext CloudSyncResult.Failure("يرجى إدخال رابط Google Apps Script يبدأ بـ https://")
        }

        try {
            val request = Request.Builder()
                .url(trimmedUrl)
                .get()
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful || response.code in 200..299) {
                    CloudSyncResult.Success(
                        CloudSyncStatus.SYNCED,
                        "تم الاتصال بخدمة Google Apps Script بنجاح (HTTP ${response.code})"
                    )
                } else {
                    CloudSyncResult.Failure("فشل الاتصال بالسحابة: رمز الاستجابة ${response.code}")
                }
            }
        } catch (e: Exception) {
            CloudSyncResult.Failure("فشل اختبار الاتصال: ${e.localizedMessage ?: "تحقق من الشبكة"}")
        }
    }

    private fun parseCloudStatus(rawBody: String): CloudSyncStatus {
        val lower = rawBody.lowercase()
        if (lower.contains("duplicate") || lower.contains("already") || rawBody.contains("موجود")) {
            return CloudSyncStatus.ALREADY_EXISTS
        }
        return try {
            val json = JSONObject(rawBody)
            val statusStr = (json.optString("status") + " " + json.optString("result")).lowercase()
            when {
                statusStr.contains("duplicate") || statusStr.contains("exists") -> CloudSyncStatus.ALREADY_EXISTS
                statusStr.contains("error") || statusStr.contains("fail") -> CloudSyncStatus.SYNC_FAILED
                else -> CloudSyncStatus.SYNCED
            }
        } catch (_: Exception) {
            CloudSyncStatus.SYNCED
        }
    }

    companion object {
        fun toArabicRequestType(rawType: String): String {
            return when (runCatching { RequestType.valueOf(rawType) }.getOrNull()) {
                RequestType.DAILY_LEAVE -> "إجازة يومية"
                RequestType.HOURLY_LEAVE -> "إجازة ساعية"
                RequestType.INDIVIDUAL_MISSION -> "مهمة فردية"
                RequestType.GROUP_MISSION -> "مهمة جماعية"
                RequestType.MEDICAL_REPORT -> "تقرير طبي"
                RequestType.SPECIAL_LEAVE -> "إجازة خاصة"
                null -> rawType
            }
        }

        fun toArabicRequestStatus(rawStatus: String): String {
            return runCatching { RequestStatus.valueOf(rawStatus).arabicTitle }.getOrNull()
                ?: rawStatus
        }

        fun toArabicSpecialSubtype(rawSubtype: String?): String {
            if (rawSubtype.isNullOrBlank()) return ""
            return runCatching { SpecialLeaveSubtype.valueOf(rawSubtype).arabicTitle }.getOrNull()
                ?: rawSubtype
        }

        fun buildPayloadMap(requestEntity: LeaveRequestEntity): Map<String, Any> {
            val arabicType = toArabicRequestType(requestEntity.type)
            val arabicSubtype = toArabicSpecialSubtype(requestEntity.specialSubtype)
            val arabicStatus = toArabicRequestStatus(requestEntity.status)

            return linkedMapOf(
                "action" to "upsertRequest",
                "id" to requestEntity.id,
                "referenceNumber" to requestEntity.referenceNumber,
                "fingerprint" to requestEntity.fingerprint,
                "employeeId" to requestEntity.employeeId,
                "employeeName" to requestEntity.employeeName,
                "employeeJobTitle" to requestEntity.employeeJobTitle,
                "departmentId" to requestEntity.departmentId,
                "departmentName" to requestEntity.departmentName,
                "type" to arabicType,
                "typeArabic" to arabicType,
                "specialSubtype" to arabicSubtype,
                "specialOtherNote" to (requestEntity.specialOtherNote ?: ""),
                "startDate" to requestEntity.startDateIso,
                "endDate" to requestEntity.endDateIso,
                "daysCount" to requestEntity.daysCount,
                "hoursCount" to requestEntity.hoursCount,
                "startTime" to (requestEntity.startTime ?: ""),
                "endTime" to (requestEntity.endTime ?: ""),
                "destination" to (requestEntity.destination ?: ""),
                "missionReason" to (requestEntity.missionReason ?: ""),
                "participants" to (requestEntity.participantNamesCsv ?: ""),
                "medicalReportNumber" to (requestEntity.medicalReportNumber ?: ""),
                "medicalAuthority" to (requestEntity.medicalAuthority ?: ""),
                "notes" to requestEntity.notes,
                "status" to arabicStatus,
                "deptActionBy" to (requestEntity.deptActionBy ?: ""),
                "deptActionAt" to (requestEntity.deptActionAtIso ?: ""),
                "managerActionBy" to (requestEntity.managerActionBy ?: ""),
                "managerActionAt" to (requestEntity.managerActionAtIso ?: ""),
                "createdAt" to requestEntity.createdAtIso
            )
        }
    }
}
