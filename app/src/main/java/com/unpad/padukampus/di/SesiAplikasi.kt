package com.unpad.padukampus.di

import android.util.Log
import com.unpad.padukampus.core.common.AppResult
import com.unpad.padukampus.data.local.seed.JadwalAwal
import com.unpad.padukampus.data.local.seed.KurikulumTI
import com.unpad.padukampus.data.remote.sync.CloudSyncManager
import com.unpad.padukampus.data.remote.sync.PrefsSyncStateStore
import com.unpad.padukampus.data.repository.*
import com.unpad.padukampus.worker.ClassReminderScheduler
import com.unpad.padukampus.worker.SyncScheduler
import com.unpad.padukampus.worker.TaskReminderScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

/** Langkah setelah login dan sebelum/saat logout (FR-01, FR-11). */
class SesiAplikasi(
    private val syncState: PrefsSyncStateStore,
    private val kampusRepository: KampusRepository,
    private val jadwalRepository: JadwalRepository,
    private val tugasRepository: TugasRepository,
    private val cloudSyncManager: CloudSyncManager,
    private val syncScheduler: SyncScheduler,
    private val reminderScheduler: TaskReminderScheduler,
    private val classReminders: ClassReminderScheduler,
) : SesiPengguna {
    override suspend fun setelahMasuk(akun: AkunPengguna) {
        Log.i(TAG, "Sinkron awal setelah login dimulai")
        syncState.muatAkun(akun.uid)
        // Ruangan (data referensi lokal) harus ada sebelum jadwal dari cloud ditarik;
        // ID ruangan yang tidak dikenal dikosongkan oleh sinkronisasi.
        kampusRepository.seedDataAwal()
        // Token login baru kadang belum sampai ke Firestore pada detik pertama; coba ulang.
        var hasil = cloudSyncManager.sync()
        for (percobaan in 1..3) {
            if (hasil !is AppResult.Error) break
            Log.w(TAG, "Sinkron awal gagal (percobaan $percobaan): ${hasil.message}")
            delay(2_000L * percobaan)
            hasil = cloudSyncManager.sync()
        }
        // Data akun diambil dulu agar semai kurikulum/jadwal awal tidak menduplikasi data
        // yang sudah ada di cloud. Jadwal awal (build debug) hanya untuk akun kosong.
        if (hasil is AppResult.Success) {
            jadwalRepository.seedKurikulum(KurikulumTI.mataKuliah)
            jadwalRepository.seedJadwalAwal(JadwalAwal.daftar)
        }
        tugasRepository.reconcileReminders()
        syncScheduler.mulai()
        val status = if (hasil is AppResult.Success) "berhasil" else "gagal"
        Log.i(TAG, "Sinkron awal selesai: $status")
    }

    override suspend fun kirimSebelumKeluar(): Int {
        withTimeoutOrNull(20_000) { cloudSyncManager.sync() }
        return cloudSyncManager.jumlahMenunggu.first()
    }

    override suspend fun bersihkanSaatKeluar() {
        syncScheduler.hentikan()
        reminderScheduler.cancelAll()
        classReminders.cancelAll()
        cloudSyncManager.hapusDataLokal()
    }

    private companion object {
        const val TAG = "PaduKampusSync"
    }
}
