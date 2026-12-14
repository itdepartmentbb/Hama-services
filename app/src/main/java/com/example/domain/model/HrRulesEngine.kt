package com.example.domain.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max

object HrRulesEngine {

    private val isoFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val monthFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM", Locale.US)

    fun todayIso(): String = isoFormat.format(Date())

    fun currentMonthKey(): String = monthFormat.format(Date())

    fun nowReadable(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        return fmt.format(Date())
    }

    fun parseIsoDate(iso: String): Calendar? {
        return try {
            val date = isoFormat.parse(iso.trim()) ?: return null
            Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Computes exact service duration from hireDateIso (yyyy-MM-dd) up to referenceDateIso.
     */
    fun calculateServiceDuration(
        hireDateIso: String,
        referenceDateIso: String = todayIso(),
        statutoryRetirementYears: Int = AppConstants.STATUTORY_RETIREMENT_SERVICE_YEARS
    ): ServiceDuration {
        val start = parseIsoDate(hireDateIso) ?: return ServiceDuration(0, 0, 0, statutoryRetirementYears, 0)
        val end = parseIsoDate(referenceDateIso) ?: return ServiceDuration(0, 0, 0, statutoryRetirementYears, 0)
        if (end.before(start)) {
            return ServiceDuration(0, 0, 0, statutoryRetirementYears, 0)
        }

        var years = end.get(Calendar.YEAR) - start.get(Calendar.YEAR)
        var months = end.get(Calendar.MONTH) - start.get(Calendar.MONTH)
        var days = end.get(Calendar.DAY_OF_MONTH) - start.get(Calendar.DAY_OF_MONTH)

        if (days < 0) {
            months -= 1
            val prevMonth = (end.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
            days += prevMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years -= 1
            months += 12
        }

        val totalMonthsServed = years * 12 + months
        val targetTotalMonths = statutoryRetirementYears * 12
        val remainingMonthsTotal = max(0, targetTotalMonths - totalMonthsServed)
        val remYears = remainingMonthsTotal / 12
        val remMonths = remainingMonthsTotal % 12

        return ServiceDuration(
            years = years,
            months = months,
            days = days,
            remainingToRetirementYears = remYears,
            remainingToRetirementMonths = remMonths
        )
    }

    /**
     * Annual leave entitlement according to Directorate HR policy:
     * - < 5 years: 15 days
     * - 5 to 10 years (inclusive): 21 days
     * - > 10 years: 30 days
     */
    fun annualLeaveEntitlement(serviceYears: Int): Int {
        return when {
            serviceYears < 5 -> 15
            serviceYears <= 10 -> 21
            else -> 30
        }
    }

    /**
     * Calculates inclusive calendar days between startDateIso and endDateIso.
     */
    fun calculateDaysInclusive(startDateIso: String, endDateIso: String): Int {
        val start = parseIsoDate(startDateIso) ?: return 0
        val end = parseIsoDate(endDateIso) ?: return 0
        if (end.before(start)) return 0
        val diffMs = end.timeInMillis - start.timeInMillis
        return (diffMs / (1000L * 60L * 60L * 24L)).toInt() + 1
    }

    /**
     * Builds strict deduplication fingerprint: employeeId|type|startDate|endDate
     */
    fun buildFingerprint(
        employeeId: String,
        type: RequestType,
        startDateIso: String,
        endDateIso: String
    ): String {
        return "${employeeId.trim()}|${type.name}|${startDateIso.trim()}|${endDateIso.trim()}"
    }

    /**
     * Checks whether two date ranges [s1, e1] and [s2, e2] overlap.
     */
    fun datesOverlap(s1: String, e1: String, s2: String, e2: String): Boolean {
        val start1 = parseIsoDate(s1) ?: return false
        val end1 = parseIsoDate(e1) ?: start1
        val start2 = parseIsoDate(s2) ?: return false
        val end2 = parseIsoDate(e2) ?: start2
        return !end1.before(start2) && !end2.before(start1)
    }

    fun formatArabicServiceSummary(duration: ServiceDuration): String {
        return buildString {
            append("${duration.years} سنة")
            if (duration.months > 0) append(" و${duration.months} شهر")
        }
    }

    fun formatRemainingToRetirement(duration: ServiceDuration): String {
        if (duration.remainingToRetirementYears == 0 && duration.remainingToRetirementMonths == 0) {
            return "مستحق للتقاعد الفوري"
        }
        return buildString {
            append("متبقي ")
            if (duration.remainingToRetirementYears > 0) {
                append("${duration.remainingToRetirementYears} سنة")
            }
            if (duration.remainingToRetirementMonths > 0) {
                if (duration.remainingToRetirementYears > 0) append(" و")
                append("${duration.remainingToRetirementMonths} شهر")
            }
        }
    }
}
