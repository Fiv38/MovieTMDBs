package com.masterpiece.mind.core.common

import java.time.*
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale

/** Common ISO and UI formatter presets */
object DateFormats {
    val ISO_DATE: DateTimeFormatter = DateTimeFormatter.ISO_LOCAL_DATE
    val ISO_DATE_TIME: DateTimeFormatter = DateTimeFormatter.ISO_OFFSET_DATE_TIME
    val ISO_INSTANT: DateTimeFormatter = DateTimeFormatter.ISO_INSTANT

    /** Example: 2025-11-02 14:05 */
    fun yMd_Hm(locale: Locale = Locale.getDefault()): DateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", locale)

    /** Example: Sun, Nov 2 */
    fun e_MMM_d(locale: Locale = Locale.getDefault()): DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, MMM d", locale)

    /** Example: 02 Nov 2025 */
    fun d_MMM_y(locale: Locale = Locale.getDefault()): DateTimeFormatter =
        DateTimeFormatter.ofPattern("dd MMM yyyy", locale)
}

// ------------------------------ Converters (epoch <-> java.time) ------------------------------

/** Epoch millis -> [Instant] */
fun Long.toInstant(): Instant = Instant.ofEpochMilli(this)

/** Epoch millis -> [LocalDateTime] in [zone] (defaults to system zone) */
fun Long.toLocalDateTime(zone: ZoneId = ZoneId.systemDefault()): LocalDateTime =
    Instant.ofEpochMilli(this).atZone(zone).toLocalDateTime()

/** Epoch millis -> [LocalDate] in [zone] */
fun Long.toLocalDate(zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    Instant.ofEpochMilli(this).atZone(zone).toLocalDate()

/** [LocalDateTime] -> epoch millis using [zone] */
fun LocalDateTime.toEpochMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
    atZone(zone).toInstant().toEpochMilli()

/** [LocalDate] start-of-day -> epoch millis using [zone] */
fun LocalDate.atStartOfDayMillis(zone: ZoneId = ZoneId.systemDefault()): Long =
    atStartOfDay(zone).toInstant().toEpochMilli()

/** Now in epoch millis (testable by injecting [Clock]) */
fun nowMillis(clock: Clock = Clock.systemDefaultZone()): Long = clock.millis()

// ------------------------------ Parsing ------------------------------

/** Parse a date string to [LocalDate] with a [formatter]. Returns null on failure. */
fun String.toLocalDateOrNull(
    formatter: DateTimeFormatter = DateFormats.ISO_DATE
): LocalDate? = try {
    LocalDate.parse(this, formatter)
} catch (_: DateTimeParseException) {
    null
}

/** Parse a date-time string to [LocalDateTime] in [zone]. Returns null on failure. */
fun String.toLocalDateTimeOrNull(
    formatter: DateTimeFormatter = DateFormats.yMd_Hm(),
    zone: ZoneId = ZoneId.systemDefault()
): LocalDateTime? = try {
    LocalDateTime.parse(this, formatter.withZone(zone))
} catch (_: DateTimeParseException) {
    null
}

/** Parse a date-time string to [Instant] using an offset/zone‑aware formatter. */
fun String.toInstantOrNull(
    formatter: DateTimeFormatter = DateFormats.ISO_INSTANT
): Instant? = try {
    Instant.from(formatter.parse(this))
} catch (_: Exception) {
    null
}

// ------------------------------ Formatting ------------------------------

/** Format [LocalDate] with [formatter]. */
fun LocalDate.formatWith(formatter: DateTimeFormatter = DateFormats.d_MMM_y()): String =
    formatter.format(this)

/** Format [LocalDateTime] with [formatter] in [zone]. */
fun LocalDateTime.formatWith(
    formatter: DateTimeFormatter = DateFormats.yMd_Hm(),
    zone: ZoneId = ZoneId.systemDefault()
): String = formatter.withZone(zone).format(this.atZone(zone))

/** Format [Instant] with [formatter] in [zone]. */
fun Instant.formatWith(
    formatter: DateTimeFormatter = DateFormats.ISO_INSTANT,
    zone: ZoneId = ZoneId.systemDefault()
): String = formatter.withZone(zone).format(this)

// ------------------------------ Ranges & Utilities ------------------------------

/** True if this [Instant] occurs within [minutes] from [other]. */
fun Instant.isWithinMinutesOf(other: Instant, minutes: Long): Boolean {
    val diff = Duration.between(this, other).abs()
    return diff <= Duration.ofMinutes(minutes)
}

/** Clamp this [Instant] between [min] and [max]. */
fun Instant.clamp(min: Instant, max: Instant): Instant =
    when {
        this.isBefore(min) -> min
        this.isAfter(max) -> max
        else -> this
    }

/**
 * A short, human‑readable duration like "2h 03m" or "45s".
 * Values >= 1d include days: e.g., "1d 2h".
 */
fun Duration.toShortHuman(): String {
    var seconds = this.seconds
    val days = seconds / 86_400
    seconds %= 86_400
    val hours = seconds / 3_600
    seconds %= 3_600
    val minutes = seconds / 60
    seconds %= 60

    return when {
        days > 0 -> String.format(Locale.getDefault(), "%dd %dh", days, hours)
        hours > 0 -> String.format(Locale.getDefault(), "%dh %02dm", hours, minutes)
        minutes > 0 -> String.format(Locale.getDefault(), "%dm %02ds", minutes, seconds)
        else -> String.format(Locale.getDefault(), "%ds", seconds)
    }
}

// ------------------------------ Safe arithmetic ------------------------------

/** Add days safely to [LocalDate] guarding DST by working at noon. */
fun LocalDate.plusDaysSafe(days: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    this.atTime(12, 0).atZone(zone).plusDays(days).toLocalDate()

/** Subtract days safely to [LocalDate] guarding DST by working at noon. */
fun LocalDate.minusDaysSafe(days: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
    this.atTime(12, 0).atZone(zone).minusDays(days).toLocalDate()

// ------------------------------ Week helpers ------------------------------

/** Returns the Monday of the week containing this date. */
fun LocalDate.mondayOfWeek(): LocalDate = this.with(java.time.DayOfWeek.MONDAY)

/** Returns the Sunday of the week containing this date. */
fun LocalDate.sundayOfWeek(): LocalDate = this.with(java.time.DayOfWeek.SUNDAY)

// ------------------------------ Validation ------------------------------

/** True if the string matches the [formatter] without throwing. */
fun String.matchesDateFormat(formatter: DateTimeFormatter): Boolean =
    try { formatter.parse(this); true } catch (_: Exception) { false }
