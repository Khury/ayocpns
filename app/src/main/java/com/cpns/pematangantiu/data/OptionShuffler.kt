package com.cpns.pematangantiu.data

import kotlin.random.Random

/**
 * Urutan pilihan jawaban diacak setiap kali tes dimulai, lalu tetap sama selama tes itu
 * (termasuk saat kembali ke soal sebelumnya). Kalau ada percobaan sebelumnya, posisi
 * jawaban benar diusahakan pindah dari posisi sebelumnya supaya yang dihafal isi jawabannya,
 * bukan hurufnya.
 *
 * @return untuk tiap soal, daftar indeks pilihan asli sesuai urutan tampil (posisi 0 = A).
 */
object OptionShuffler {
    fun orders(
        correctIndices: List<Int>,
        optionCount: Int,
        previousCorrectPositions: List<Int?>?,
        random: Random = Random.Default,
    ): List<List<Int>> = correctIndices.mapIndexed { i, correct ->
        val avoid = previousCorrectPositions?.getOrNull(i)
        var order = (0 until optionCount).shuffled(random)
        var tries = 0
        while (avoid != null && order.indexOf(correct) == avoid && tries < 50) {
            order = (0 until optionCount).shuffled(random)
            tries++
        }
        order
    }

    fun encode(order: List<Int>): String = order.joinToString(",")
    fun decode(s: String, optionCount: Int): List<Int> =
        s.split(",").mapNotNull { it.trim().toIntOrNull() }.takeIf { it.size == optionCount && it.sorted() == (0 until optionCount).toList() }
            ?: (0 until optionCount).toList()
}
