package com.example

import com.example.data.local.SeedDataProvider
import com.example.data.local.entity.LeaveRequestEntity
import com.example.data.remote.GoogleSheetsSyncService
import com.example.domain.model.CloudSyncStatus
import com.example.domain.model.HrRulesEngine
import com.example.domain.model.RequestStatus
import com.example.domain.model.RequestType
import com.example.domain.model.SpecialLeaveSubtype
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HrRulesEngineTest {

    @Test
    fun `annual leave entitlement tiers match HR policy`() {
        assertEquals(15, HrRulesEngine.annualLeaveEntitlement(0))
        assertEquals(15, HrRulesEngine.annualLeaveEntitlement(4))
        assertEquals(21, HrRulesEngine.annualLeaveEntitlement(5))
        assertEquals(21, HrRulesEngine.annualLeaveEntitlement(10))
        assertEquals(30, HrRulesEngine.annualLeaveEntitlement(11))
        assertEquals(30, HrRulesEngine.annualLeaveEntitlement(24))
    }

    @Test
    fun `service duration and retirement calculation work accurately`() {
        val dur = HrRulesEngine.calculateServiceDuration(
            hireDateIso = "2002-03-14",
            referenceDateIso = "2026-12-14"
        )
        assertEquals(24, dur.years)
        assertEquals(9, dur.months)
        assertEquals(5, dur.remainingToRetirementYears)
        assertEquals(3, dur.remainingToRetirementMonths)
    }

    @Test
    fun `days inclusive and overlap detection work properly`() {
        assertEquals(3, HrRulesEngine.calculateDaysInclusive("2026-12-15", "2026-12-17"))
        assertEquals(1, HrRulesEngine.calculateDaysInclusive("2026-12-15", "2026-12-15"))
        assertEquals(0, HrRulesEngine.calculateDaysInclusive("2026-12-18", "2026-12-15"))

        assertTrue(HrRulesEngine.datesOverlap("2026-12-15", "2026-12-17", "2026-12-16", "2026-12-18"))
        assertFalse(HrRulesEngine.datesOverlap("2026-12-10", "2026-12-12", "2026-12-15", "2026-12-17"))
    }

    @Test
    fun `fingerprint is deterministic for strict deduplication`() {
        val fp1 = HrRulesEngine.buildFingerprint("emp_01", RequestType.DAILY_LEAVE, "2026-12-20", "2026-12-22")
        val fp2 = HrRulesEngine.buildFingerprint(" emp_01 ", RequestType.DAILY_LEAVE, "2026-12-20", "2026-12-22")
        assertEquals(fp1, fp2)
    }

    @Test
    fun `seed data has 10 departments, retiring staff, and default Apps Script URL`() {
        assertEquals(10, SeedDataProvider.departments.size)
        val employees = SeedDataProvider.employees()
        val retiringCount = employees.count {
            HrRulesEngine.calculateServiceDuration(it.hireDateIso, "2026-12-14").years >= 20
        }
        assertTrue(retiringCount >= 6)
        assertTrue(
            SeedDataProvider.defaultSettings.appsScriptUrl.contains(
                "AKfycbypjRSs1k2QIS_iho-J3XKzvmz9506dERd19iLox0o3crTTVT846hK9uD133_rYxDBQgg"
            )
        )
    }

    @Test
    fun `google sheets payload maps all request types and statuses to clear Arabic while keeping fingerprint`() {
        assertEquals("إجازة يومية", GoogleSheetsSyncService.toArabicRequestType(RequestType.DAILY_LEAVE.name))
        assertEquals("إجازة ساعية", GoogleSheetsSyncService.toArabicRequestType(RequestType.HOURLY_LEAVE.name))
        assertEquals("مهمة فردية", GoogleSheetsSyncService.toArabicRequestType(RequestType.INDIVIDUAL_MISSION.name))
        assertEquals("مهمة جماعية", GoogleSheetsSyncService.toArabicRequestType(RequestType.GROUP_MISSION.name))
        assertEquals("تقرير طبي", GoogleSheetsSyncService.toArabicRequestType(RequestType.MEDICAL_REPORT.name))
        assertEquals("إجازة خاصة", GoogleSheetsSyncService.toArabicRequestType(RequestType.SPECIAL_LEAVE.name))

        assertEquals("معتمد نهائياً", GoogleSheetsSyncService.toArabicRequestStatus(RequestStatus.FINAL_APPROVED.name))
        assertEquals("بانتظار المدير العام", GoogleSheetsSyncService.toArabicRequestStatus(RequestStatus.DEPT_APPROVED.name))
        assertEquals("مرفوض من القسم", GoogleSheetsSyncService.toArabicRequestStatus(RequestStatus.REJECTED_DEPT.name))

        val fp = HrRulesEngine.buildFingerprint("emp_01", RequestType.INDIVIDUAL_MISSION, "2026-12-15", "2026-12-15")
        val sample = LeaveRequestEntity(
            id = "REQ-TEST01",
            referenceNumber = "HTSD-2026-9999",
            fingerprint = fp,
            employeeId = "emp_01",
            employeeName = "م. أحمد الخضر",
            employeeJobTitle = "مهندس مدني",
            departmentId = "dept_01",
            departmentName = "الدراسات الفنية",
            type = RequestType.INDIVIDUAL_MISSION.name,
            specialSubtype = SpecialLeaveSubtype.MARRIAGE.name,
            startDateIso = "2026-12-15",
            endDateIso = "2026-12-15",
            daysCount = 1,
            notes = "متابعة ميدانية",
            status = RequestStatus.FINAL_APPROVED.name,
            cloudSyncStatus = CloudSyncStatus.QUEUED_OFFLINE.name,
            createdAtEpochMs = 1L,
            createdAtIso = "2026-12-14 12:00"
        )

        val payload = GoogleSheetsSyncService.buildPayloadMap(sample)
        assertEquals("upsertRequest", payload["action"])
        assertEquals(fp, payload["fingerprint"])
        assertEquals("مهمة فردية", payload["type"])
        assertEquals("مهمة فردية", payload["typeArabic"])
        assertEquals("معتمد نهائياً", payload["status"])
        assertEquals("إجازة زواج", payload["specialSubtype"])
    }
}
