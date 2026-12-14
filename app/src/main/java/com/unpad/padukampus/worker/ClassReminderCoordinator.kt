package com.unpad.padukampus.worker

import android.util.Log
import com.unpad.padukampus.data.repository.JadwalRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Menghubungkan jadwal di Room dengan pengingat kelas (FR-07). Setiap perubahan jadwal,
 * perubahan per tanggal, atau mata kuliah (dari form maupun sinkron cloud) menjadwalkan ulang
 * pengingat. Setelah logout daftarnya kosong sehingga semua pengingat dibatalkan.
 */
class ClassReminderCoordinator(
    private val repository: JadwalRepository,
    private val scheduler: ClassReminderScheduler,
    private val scope: CoroutineScope,
) {
    suspend fun jadwalkanUlang() {
        scheduler.reconcile(repository.observeSemuaJadwal().first())
    }

    @OptIn(FlowPreview::class)
    fun pantau() {
        scope.launch {
            repository
                .observeSemuaJadwal()
                .debounce(1_000)
                .catch { Log.e(TAG, "Jadwal untuk pengingat kelas gagal dibaca", it) }
                .collectLatest { daftar ->
                    try {
                        scheduler.reconcile(daftar)
                    } catch (cancelled: CancellationException) {
                        throw cancelled
                    } catch (error: Exception) {
                        Log.e(TAG, "Pengingat kelas belum dapat dijadwalkan", error)
                    }
                }
        }
    }

    private companion object {
        const val TAG = "PaduKampusReminder"
    }
}
