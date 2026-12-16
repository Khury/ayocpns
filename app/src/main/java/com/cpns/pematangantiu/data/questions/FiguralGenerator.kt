package com.cpns.pematangantiu.data.questions

import kotlin.random.Random

/** Soal gambar yang cukup diamati tanpa coretan: rotasi, jumlah sisi, jumlah titik, cermin, dan gambar yang berbeda. */
internal object FiguralGenerator {

    private fun fig(rng: Random, concept: String, prompt: String, figure: List<Panel?>?, correct: Panel, wrong: List<Panel>, expl: String) =
        buildQuestion(rng, Category.FIGURAL, concept, prompt, Option(panel = correct), wrong.map { Option(panel = it) }, expl, figure)

    private const val NEXT = "Gambar yang tepat untuk mengganti tanda tanya adalah ..."

    private fun arrowRotation(rng: Random): Question {
        val start = rng.nextInt(8) * 45
        val step = listOf(45, 90, 135, -45, -90).random(rng)
        val seq = (0 until 4).map { Panel(ShapeKind.ARROW, rotation = norm(start + it * step)) }
        val ans = norm(start + 4 * step)
        val wrong = (0 until 8).map { it * 45 }.filter { it != ans }.shuffled(rng).map { Panel(ShapeKind.ARROW, rotation = it) }
        val dir = if (step > 0) "searah" else "berlawanan arah"
        return fig(rng, "Rotasi tetap ${kotlin.math.abs(step)}°", NEXT, seq + null, Panel(ShapeKind.ARROW, rotation = ans), wrong,
            "Panah berputar ${kotlin.math.abs(step)}° $dir jarum jam setiap langkah.")
    }

    private fun polygonSides(rng: Random): Question {
        val s0 = rng.nextInt(3, 5)
        val alternate = rng.nextBoolean()
        fun filledAt(i: Int) = alternate && i % 2 == 1
        val seq = (0 until 4).map { Panel(ShapeKind.POLYGON, sides = s0 + it, filled = filledAt(it)) }
        val ansSides = s0 + 4
        val correct = Panel(ShapeKind.POLYGON, sides = ansSides, filled = filledAt(4))
        val wrong = buildList {
            if (alternate) add(Panel(ShapeKind.POLYGON, sides = ansSides, filled = !filledAt(4)))
            for (s in listOf(ansSides - 1, ansSides + 1, ansSides + 2, ansSides - 2)) add(Panel(ShapeKind.POLYGON, sides = s, filled = filledAt(4)))
        }
        val extra = if (alternate) " Arsiran berselang-seling." else ""
        return fig(rng, "Jumlah sisi bertambah satu", NEXT, seq + null, correct, wrong,
            "Jumlah sisi: $s0, ${s0 + 1}, ${s0 + 2}, ${s0 + 3}, maka berikutnya $ansSides sisi.$extra")
    }

    private fun dotCount(rng: Random): Question {
        val c0 = rng.nextInt(1, 3)
        val d = rng.nextInt(1, 3)
        val seq = (0 until 4).map { Panel(ShapeKind.DOTS, count = c0 + it * d) }
        val ans = c0 + 4 * d
        val wrong = listOf(ans - 1, ans + 1, ans + 2, ans - 2, ans + 3).filter { it >= 1 }.map { Panel(ShapeKind.DOTS, count = it) }
        return fig(rng, "Deret jumlah titik (+$d)", NEXT, seq + null, Panel(ShapeKind.DOTS, count = ans), wrong,
            "Jumlah titik bertambah $d: ${seq.joinToString(", ") { it.count.toString() }}, maka berikutnya $ans.")
    }

    private fun mirror(rng: Random): Question {
        val r = rng.nextInt(4) * 90
        val shown = Panel(ShapeKind.LETTER_F, rotation = r)
        val correct = Panel(ShapeKind.LETTER_F, rotation = norm(-r), mirrored = true)
        val wrong = listOf(
            shown,
            Panel(ShapeKind.LETTER_F, rotation = norm(r + 180)),
            Panel(ShapeKind.LETTER_F, rotation = norm(-r + 180), mirrored = true),
            Panel(ShapeKind.LETTER_F, rotation = norm(r + 90)),
            Panel(ShapeKind.LETTER_F, rotation = norm(-r + 90), mirrored = true),
        )
        return fig(rng, "Pencerminan terhadap garis vertikal",
            "Jika gambar berikut dicerminkan terhadap garis vertikal (kiri ↔ kanan), hasilnya adalah ...",
            listOf(shown), correct, wrong,
            "Cermin vertikal menukar kiri dan kanan, sedangkan atas dan bawah tetap. Jangan tertukar dengan rotasi.")
    }

    private fun oddOneOut(rng: Random): Question {
        val rots = (0 until 4).map { it * 90 }.shuffled(rng)
        val correct = Panel(ShapeKind.LETTER_F, rotation = rng.nextInt(4) * 90, mirrored = true)
        val wrong = rots.map { Panel(ShapeKind.LETTER_F, rotation = it) }
        return fig(rng, "Rotasi vs pencerminan",
            "Empat gambar berikut adalah gambar yang sama yang diputar, kecuali satu. Gambar yang berbeda adalah ...",
            null, correct, wrong,
            "Empat gambar lainnya hanya diputar. Gambar yang benar adalah hasil pencerminan, tidak bisa didapat dengan memutar.")
    }

    private fun triangleRotateFill(rng: Random): Question {
        val start = rng.nextInt(4) * 90
        fun at(i: Int) = Panel(ShapeKind.POLYGON, sides = 3, rotation = norm(start + i * 90), filled = i % 2 == 1)
        val seq = (0 until 4).map { at(it) }
        val correct = at(4)
        val wrong = buildList {
            add(correct.copy(filled = !correct.filled))
            for (k in 1..3) {
                val rot = norm(correct.rotation + k * 90)
                add(correct.copy(rotation = rot))
                add(correct.copy(rotation = rot, filled = !correct.filled))
            }
        }.shuffled(rng)
        return fig(rng, "Dua pola sekaligus: rotasi 90° dan arsiran", NEXT, seq + null, correct, wrong,
            "Segitiga berputar 90° searah jarum jam setiap langkah, dan arsiran berselang-seling (kosong, isi, kosong, isi, kosong).")
    }

    private val TYPES: List<(Random) -> Question> = listOf(
        ::arrowRotation, ::polygonSides, ::dotCount, ::mirror, ::oddOneOut, ::triangleRotateFill,
    )

    fun generate(rng: Random, count: Int): List<Question> {
        val order = TYPES.shuffled(rng)
        return (0 until count).map { order[it % order.size](rng) }
    }
}
