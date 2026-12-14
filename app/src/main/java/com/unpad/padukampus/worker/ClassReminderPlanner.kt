package com.unpad.padukampus.worker

import com.unpad.padukampus.core.util.DateTimeUtils
import com.unpad.padukampus.data.local.relation.JadwalDetail
import com.unpad.padukampus.data.repository.JadwalResolver
import com.unpad.padukampus.data.repository.KelasHarian
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime

/** Satu pengingat kelas (FR-07): pertemuan pada tanggal dan jam tertentu. */
data class RencanaPengingatKelas(
    val jadwalId: String,
    val tanggal: LocalDate,
    val jamMulai: LocalTime,
    val waktuPengingat: Instant,
) {
    /** Identitas pertemuan; berubah bila jam kelas pada tanggal itu diganti. */
    val pertemuan: String
        get() = "$tanggal|$jamMulai"
}

object ClassReminderPlanner {
    /**
     * Pertemuan berikutnya yang belum dimulai dan belum diproses, dengan perubahan per tanggal
     * (batal, ganti jam) sudah diterapkan. Waktu pengingat yang sudah lewat menjadi "sekarang",
     * sehingga kelas yang dimulai sebentar lagi tetap diingatkan.
     */
    fun rencana(
        detail: JadwalDetail,
        now: Instant,
        sudahDiproses: (jadwalId: String, pertemuan: String) -> Boolean = { _, _ -> false },
    ): RencanaPengingatKelas? {
        if (detail.jadwal.isDeleted || detail.mataKuliah.isDeleted) return null
        val menit = detail.jadwal.pengingatMenit.coerceAtLeast(0).toLong()
        val today = now.atZone(DateTimeUtils.campusZone).toLocalDate()
        // Seminggu ke depan, ditambah jangka pengingat yang lebih dari sehari.
        val hari = 8 + menit / (24 * 60)
        for (offset in 0..hari) {
            val tanggal = today.plusDays(offset)
            val kelas = JadwalResolver.resolve(detail, tanggal) ?: continue
            if (kelas.dibatalkan) continue
            val mulai = waktuMulai(kelas)
            if (!mulai.isAfter(now)) continue
            val rencana =
                RencanaPengingatKelas(
                    detail.jadwal.id,
                    tanggal,
                    kelas.jamMulai,
                    maxOf(now, mulai.minusSeconds(menit * 60)),
                )
            if (sudahDiproses(rencana.jadwalId, rencana.pertemuan)) continue
            return rencana
        }
        return null
    }

    fun waktuMulai(kelas: KelasHarian): Instant =
        kelas.tanggal.atTime(kelas.jamMulai).atZone(DateTimeUtils.campusZone).toInstant()
}
