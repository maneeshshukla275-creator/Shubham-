package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    private const val ISO_PATTERN = "yyyy-MM-dd"
    private const val DISPLAY_PATTERN = "dd MMM yyyy"

    fun todayIso(nowMillis: Long = System.currentTimeMillis()): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        return sdf.format(nowMillis)
    }

    fun addDaysIso(baseIso: String, days: Int): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        val cal = Calendar.getInstance()
        cal.time = sdf.parse(baseIso) ?: Calendar.getInstance().time
        cal.add(Calendar.DAY_OF_YEAR, days)
        return sdf.format(cal.time)
    }

    fun daysBetweenIso(startIso: String, endIso: String): Int {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        val start = sdf.parse(startIso)?.time ?: return 0
        val end = sdf.parse(endIso)?.time ?: return 0
        return TimeUnit.MILLISECONDS.toDays(end - start).toInt()
    }

    fun dayOfWeekIndex(iso: String): Int {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        val cal = Calendar.getInstance()
        cal.time = sdf.parse(iso) ?: Calendar.getInstance().time
        return cal.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
    }

    fun formatHindiDate(iso: String): String {
        val sdf = SimpleDateFormat(ISO_PATTERN, Locale.US)
        val date = sdf.parse(iso) ?: return iso
        val cal = Calendar.getInstance().apply { time = date }
        val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> "रविवार"
            Calendar.MONDAY -> "सोमवार"
            Calendar.TUESDAY -> "मंगलवार"
            Calendar.WEDNESDAY -> "बुधवार"
            Calendar.THURSDAY -> "गुरुवार"
            Calendar.FRIDAY -> "शुक्रवार"
            Calendar.SATURDAY -> "शनिवार"
            else -> ""
        }
        val out = SimpleDateFormat(DISPLAY_PATTERN, Locale.US).format(date)
        return "$dayName, $out"
    }

    fun formatDurationSec(seconds: Int): String {
        if (seconds <= 0) return "--:--"
        val mins = seconds / 60
        val secs = seconds % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }
}
