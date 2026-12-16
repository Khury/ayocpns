package com.cpns.pematangantiu.data.questions

enum class Category(val label: String) {
    SILOGISME("Silogisme"),
    PERSEN_PECAHAN("Persen & Pecahan"),
    ANGKA_HAFALAN("Angka Hafalan"),
    FIGURAL("Figural"),
}

enum class ShapeKind { POLYGON, CIRCLE, ARROW, LETTER_F, DOTS }

/** Satu kotak gambar. Rotasi dalam derajat searah jarum jam; mirrored = dicerminkan dulu sebelum diputar. */
data class Panel(
    val kind: ShapeKind,
    val sides: Int = 0,
    val rotation: Int = 0,
    val filled: Boolean = false,
    val mirrored: Boolean = false,
    val count: Int = 0,
)

/** Pilihan jawaban berupa teks atau gambar. */
data class Option(val text: String? = null, val panel: Panel? = null)

data class Question(
    val id: String,
    val category: Category,
    val concept: String,
    val prompt: String,
    /** Deret gambar di soal; elemen null digambar sebagai kotak "?". */
    val figure: List<Panel?>? = null,
    val options: List<Option>,
    val correctIndex: Int,
    val explanation: String,
)

internal fun norm(deg: Int): Int = ((deg % 360) + 360) % 360
