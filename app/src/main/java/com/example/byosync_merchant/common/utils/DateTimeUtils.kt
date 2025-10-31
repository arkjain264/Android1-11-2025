package com.example.byosync_merchant.common.utils


import android.os.Build
import androidx.annotation.RequiresApi
import java.time.ZonedDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*

object DateTimeUtils {

    @RequiresApi(Build.VERSION_CODES.O)
    fun convertUtcToIst(utcTimestamp: String): ZonedDateTime {
        return try {
            ZonedDateTime.parse(utcTimestamp)
                .withZoneSameInstant(ZoneId.of("Asia/Kolkata"))
        } catch (e: Exception) {
            ZonedDateTime.now(ZoneId.of("Asia/Kolkata"))
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatTime(utcTimestamp: String): String {
        return try {
            val istTime = convertUtcToIst(utcTimestamp)
            istTime.format(DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH))
        } catch (e: Exception) {
            "N/A"
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun formatDate(utcTimestamp: String): String {
        return try {
            val istTime = convertUtcToIst(utcTimestamp)
            istTime.format(DateTimeFormatter.ofPattern("yyyy-MM-dd", Locale.ENGLISH))
        } catch (e: Exception) {
            "N/A"
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun extractHour(utcTimestamp: String): Int {
        return try {
            val istTime = convertUtcToIst(utcTimestamp)
            istTime.hour
        } catch (e: Exception) {
            0
        }
    }
}