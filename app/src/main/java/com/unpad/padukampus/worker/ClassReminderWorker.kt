package com.unpad.padukampus.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.unpad.padukampus.PaduKampusApp
import com.unpad.padukampus.core.constants.AppConstants
import com.unpad.padukampus.data.repository.JadwalResolver
import java.time.LocalDate
import java.time.LocalTime
import kotlinx.coroutines.CancellationException

/** Menampilkan pengingat kelas (FR-07) lalu menjadwalkan pertemuan berikutnya. */
class ClassReminderWorker(context: Context, params: WorkerParameters) :
    CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val id = inputData.getString(AppConstants.KEY_JADWAL_ID) ?: return Result.failure()
        val container = (applicationContext as PaduKampusApp).container
        return try {
            val tanggal = LocalDate.parse(inputData.getString(AppConstants.KEY_CLASS_DATE))
            val jamMulai = LocalTime.parse(inputData.getString(AppConstants.KEY_CLASS_START))
            // Jadwal bisa sudah dihapus, dibatalkan, atau diganti jamnya sejak dijadwalkan.
            val kelas =
                container.jadwalRepository.getJadwalDetail(id)?.let {
                    JadwalResolver.resolve(it, tanggal)
                }
            if (
                kelas != null &&
                    !kelas.dibatalkan &&
                    kelas.jamMulai == jamMulai &&
                    ClassReminderPlanner.waktuMulai(kelas).isAfter(container.clock.instant())
            ) {
                container.notifications.showClassReminder(kelas)
            }
            container.classReminders.tandaiDiproses(id, "$tanggal|$jamMulai")
            container.pengingatKelas.jadwalkanUlang()
            Result.success()
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            if (runAttemptCount < 3) Result.retry() else Result.failure()
        }
    }
}
