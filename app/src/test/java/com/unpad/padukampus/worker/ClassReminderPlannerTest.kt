package com.unpad.padukampus.worker

import com.unpad.padukampus.data.local.entity.*
import com.unpad.padukampus.data.local.relation.*
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import org.junit.Assert.*
import org.junit.Test

class ClassReminderPlannerTest {
    private val monday = LocalDate.parse("2026-11-23")
    private val course = MataKuliahEntity(id = "course", nama = "Mata kuliah uji")
    private val schedule =
        JadwalEntity(
            id = "schedule",
            mataKuliahId = "course",
            ruanganId = null,
            hari = 1,
            jamMulai = "08:00",
            jamSelesai = "10:00",
            pengingatMenit = 15,
        )

    /** Waktu WIB (UTC+7) sebagai Instant. */
    private fun wib(date: LocalDate, time: String): Instant =
        Instant.parse("${date}T${time}:00+07:00")

    private fun detail(
        jadwal: JadwalEntity = schedule,
        vararg changes: PerubahanJadwalEntity,
    ) = JadwalDetail(jadwal, course, null, changes.map { PerubahanJadwalDetail(it, null) })

    private fun change(type: String, day: LocalDate = monday) =
        PerubahanJadwalEntity(
            jadwalId = "schedule",
            ruanganBaruId = null,
            tanggal = day.toString(),
            jenis = type,
            jamMulaiBaru = "13:00",
            jamSelesaiBaru = "15:00",
        )

    @Test
    fun remindsMinutesBeforeTodaysClass() {
        val plan = ClassReminderPlanner.rencana(detail(), wib(monday, "06:00"))!!
        assertEquals(monday, plan.tanggal)
        assertEquals(wib(monday, "07:45"), plan.waktuPengingat)
    }

    @Test
    fun reminderTimeAlreadyPassedFiresNowWhileClassNotStarted() {
        val now = wib(monday, "07:55")
        assertEquals(now, ClassReminderPlanner.rencana(detail(), now)!!.waktuPengingat)
    }

    @Test
    fun startedClassMovesToNextWeek() {
        val plan = ClassReminderPlanner.rencana(detail(), wib(monday, "08:00"))!!
        assertEquals(monday.plusWeeks(1), plan.tanggal)
    }

    @Test
    fun cancelledClassIsSkipped() {
        val plan = ClassReminderPlanner.rencana(detail(schedule, change("BATAL")), wib(monday, "06:00"))!!
        assertEquals(monday.plusWeeks(1), plan.tanggal)
    }

    @Test
    fun changedTimeUsesNewStart() {
        val plan =
            ClassReminderPlanner.rencana(detail(schedule, change("GANTI_JAM")), wib(monday, "09:00"))!!
        assertEquals(monday, plan.tanggal)
        assertEquals(LocalTime.of(13, 0), plan.jamMulai)
        assertEquals(wib(monday, "12:45"), plan.waktuPengingat)
    }

    @Test
    fun processedMeetingIsNotRepeated() {
        val plan =
            ClassReminderPlanner.rencana(detail(), wib(monday, "07:50")) { _, pertemuan ->
                pertemuan == "$monday|08:00"
            }!!
        assertEquals(monday.plusWeeks(1), plan.tanggal)
    }

    @Test
    fun deletedScheduleOrCourseHasNoReminder() {
        assertNull(ClassReminderPlanner.rencana(detail(schedule.copy(isDeleted = true)), wib(monday, "06:00")))
        val deletedCourse = JadwalDetail(schedule, course.copy(isDeleted = true), null, emptyList())
        assertNull(ClassReminderPlanner.rencana(deletedCourse, wib(monday, "06:00")))
    }

    @Test
    fun dayBeforeReminderLooksPastOneWeek() {
        val plan =
            ClassReminderPlanner.rencana(
                detail(schedule.copy(pengingatMenit = 24 * 60)),
                wib(monday, "09:00"),
            )!!
        assertEquals(monday.plusWeeks(1), plan.tanggal)
        assertEquals(wib(monday.plusDays(6), "08:00"), plan.waktuPengingat)
    }
}
