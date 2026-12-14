package com.unpad.padukampus.core.constants

object AppConstants {
    const val DATABASE_NAME = "padukampus.db"
    const val WEATHER_BASE_URL = "https://api.open-meteo.com/"
    const val WEATHER_CACHE_MILLIS = 30 * 60_000L
    const val CAMPUS_TIME_ZONE = "Asia/Jakarta"
    const val REMINDER_CHANNEL_ID = "task_reminders"
    const val REMINDER_TAG = "padukampus_task_reminder"
    const val REMINDER_WORK_PREFIX = "task-"
    const val KEY_TASK_ID = "task_id"
    const val KEY_TASK_REVISION = "task_revision"
    const val CLASS_REMINDER_CHANNEL_ID = "class_reminders"
    const val CLASS_REMINDER_TAG = "padukampus_class_reminder"
    const val CLASS_REMINDER_WORK_PREFIX = "class-"
    const val KEY_JADWAL_ID = "jadwal_id"
    const val KEY_CLASS_DATE = "class_date"
    const val KEY_CLASS_START = "class_start"
    const val SYNC_PENDING = "PENDING"
    const val SYNC_SYNCED = "SYNCED"
    const val SYNC_WORK_NAME = "cloud-sync"
    const val SYNC_PERIODIC_WORK_NAME = "cloud-sync-periodic"
    const val SYNC_PERIODIC_HOURS = 1L
    const val MIN_PASSWORD_LENGTH = 6
    const val MAX_REMINDER_MINUTES = 525_600
}
