package com.cpns.pematangantiu.data

/**
 * Aturan SKD CPNS 2026 (KepmenPANRB No. 674 Tahun 2026):
 * 110 soal (TWK 30, TIU 35, TKP 45) dalam 100 menit.
 * Waktu TIU di aplikasi ini = waktu SKD / 3.
 */
object ExamRules {
    const val SKD_DURATION_MINUTES = 100
    const val TIU_QUESTION_COUNT = 35
    const val TIU_TIME_LIMIT_MS: Long = SKD_DURATION_MINUTES * 60_000L / 3 // 33 menit 20 detik
    /** Skor TIU: benar 5, salah/kosong 0. */
    const val POINTS_PER_CORRECT = 5
}
