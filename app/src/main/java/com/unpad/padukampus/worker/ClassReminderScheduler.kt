package com.unpad.padukampus.worker

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.work.*
import com.unpad.padukampus.core.constants.AppConstants
import com.unpad.padukampus.data.local.relation.JadwalDetail
import java.time.Clock
import java.time.Duration
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Pengingat sebelum kelas dimulai (FR-07), satu pekerjaan WorkManager per jadwal. */
interface ClassReminderScheduler {
    /** Samakan pekerjaan terjadwal dengan daftar jadwal aktif saat ini. */
    suspend fun reconcile(daftar: List<JadwalDetail>)

    /** Dipanggil worker setelah memproses satu pertemuan, agar pertemuan itu tidak diulang. */
    suspend fun tandaiDiproses(jadwalId: String, pertemuan: String)

    /** Logout: semua pengingat kelas akun sebelumnya dibatalkan. */
    fun cancelAll()
}

class WorkManagerClassReminderScheduler(
    private val workManager: WorkManager,
    /** Kunci "aktif:<jadwalId>" = nama pekerjaan|waktu; "selesai:<jadwalId>" = pertemuan. */
    private val prefs: SharedPreferences,
    private val clock: Clock,
) : ClassReminderScheduler {
    private val lock = Mutex()

    override suspend fun reconcile(daftar: List<JadwalDetail>) =
        lock.withLock {
            val now = clock.instant()
            val rencana =
                daftar
                    .mapNotNull { detail ->
                        ClassReminderPlanner.rencana(detail, now) { id, pertemuan ->
                            prefs.getString(SELESAI + id, null) == pertemuan
                        }
                    }
                    .associateBy { it.jadwalId }
            val aktif =
                prefs.all.keys
                    .filter { it.startsWith(AKTIF) }
                    .associate { it.removePrefix(AKTIF) to prefs.getString(it, "").orEmpty() }
            prefs.edit {
                (aktif.keys - rencana.keys).forEach { id ->
                    workManager.cancelUniqueWork(aktif.getValue(id).substringBefore('|'))
                    remove(AKTIF + id)
                }
                rencana.values.forEach { item ->
                    val nama =
                        AppConstants.CLASS_REMINDER_WORK_PREFIX +
                            "${item.jadwalId}-${item.tanggal}-${item.jamMulai}"
                    val nilai = "$nama|${item.waktuPengingat.toEpochMilli()}"
                    val lama = aktif[item.jadwalId]
                    if (lama == nilai) return@forEach
                    lama?.substringBefore('|')?.takeIf { it != nama }?.let {
                        workManager.cancelUniqueWork(it)
                    }
                    val delay = Duration.between(now, item.waktuPengingat).toMillis()
                    val request =
                        OneTimeWorkRequestBuilder<ClassReminderWorker>()
                            .setInputData(
                                workDataOf(
                                    AppConstants.KEY_JADWAL_ID to item.jadwalId,
                                    AppConstants.KEY_CLASS_DATE to item.tanggal.toString(),
                                    AppConstants.KEY_CLASS_START to item.jamMulai.toString(),
                                )
                            )
                            .setInitialDelay(delay.coerceAtLeast(0), TimeUnit.MILLISECONDS)
                            .addTag(AppConstants.CLASS_REMINDER_TAG)
                            .build()
                    workManager.enqueueUniqueWork(nama, ExistingWorkPolicy.REPLACE, request)
                    putString(AKTIF + item.jadwalId, nilai)
                }
                // Catatan pertemuan yang sudah lewat tidak diperlukan lagi.
                prefs.all.keys
                    .filter { it.startsWith(SELESAI) && it.removePrefix(SELESAI) !in rencana }
                    .forEach { remove(it) }
            }
        }

    override suspend fun tandaiDiproses(jadwalId: String, pertemuan: String) =
        lock.withLock {
            // Lepas pekerjaan yang sedang berjalan dari daftar aktif agar reconcile berikutnya
            // tidak membatalkannya.
            prefs.edit {
                putString(SELESAI + jadwalId, pertemuan)
                remove(AKTIF + jadwalId)
            }
        }

    override fun cancelAll() {
        workManager.cancelAllWorkByTag(AppConstants.CLASS_REMINDER_TAG)
        prefs.edit { clear() }
    }

    private companion object {
        const val AKTIF = "aktif:"
        const val SELESAI = "selesai:"
    }
}
