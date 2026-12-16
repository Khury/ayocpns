package com.cpns.pematangantiu.data

/**
 * Kerangka besar tes di aplikasi. Passing grade formasi umum SKD 2026
 * (KepmenPANRB No. 674 Tahun 2026, Lampiran II): TWK 65, TIU 80, TKP 166.
 * Nilai maksimal: TWK 150, TIU 175, TKP 225, total 550.
 */
enum class TestType(
    val title: String,
    val description: String,
    val questionCount: Int,
    val timeLimitMs: Long,
    val maxScore: Int,
    /** Ambang batas resmi; null untuk SKD utuh karena kelulusannya per subtes. */
    val passingGrade: Int?,
    val passingNote: String,
    val built: Boolean,
) {
    SKD(
        "SKD utuh", "TWK, TIU, dan TKP dalam satu sesi seperti tes CAT BKN.",
        110, 100 * 60_000L, 550, null,
        "Lulus jika TWK ≥ 65, TIU ≥ 80, dan TKP ≥ 166 (jumlah minimal 311)", built = false,
    ),
    TWK(
        "TWK", "Tes Wawasan Kebangsaan.",
        30, ExamRules.TIU_TIME_LIMIT_MS, 150, 65, "Passing grade 65 dari 150", built = false,
    ),
    TIU_MATANG(
        "Pematangan TIU", "Konsep tanpa coretan: persen ↔ pecahan, angka hafalan, silogisme dasar, figural.",
        35, ExamRules.TIU_TIME_LIMIT_MS, 175, 80, "Acuan passing grade TIU 80 dari 175", built = true,
    ),
    TIU_REAL(
        "TIU sebenarnya", "Simulasi TIU lengkap: verbal, numerik, dan figural seperti tes asli.",
        35, ExamRules.TIU_TIME_LIMIT_MS, 175, 80, "Passing grade 80 dari 175", built = false,
    ),
    TKP(
        "TKP", "Tes Karakteristik Pribadi (nilai 1–5 per soal).",
        45, ExamRules.TIU_TIME_LIMIT_MS, 225, 166, "Passing grade 166 dari 225", built = false,
    ),
}
