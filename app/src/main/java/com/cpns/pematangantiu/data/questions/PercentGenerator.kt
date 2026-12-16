package com.cpns.pematangantiu.data.questions

import java.math.BigDecimal
import kotlin.random.Random

internal data class Frac(val n: Int, val d: Int) {
    val value: Double get() = n.toDouble() / d
    val text: String get() = "$n/$d"
}

internal fun gcd(a: Int, b: Int): Int = if (b == 0) kotlin.math.abs(a) else gcd(b, a % b)

/** 5/8 -> "62,5%", 1/3 -> "33 1/3%". */
internal fun percentText(n: Int, d: Int): String {
    val num = 100 * n
    val g = gcd(num, d)
    val a = num / g
    val b = d / g
    if (b == 1) return "$a%"
    var x = b
    while (x % 2 == 0) x /= 2
    while (x % 5 == 0) x /= 5
    if (x == 1) {
        val dec = BigDecimal(a).divide(BigDecimal(b)).stripTrailingZeros().toPlainString().replace('.', ',')
        return "$dec%"
    }
    val whole = a / b
    val rem = a % b
    return if (whole == 0) "$rem/$b%" else "$whole $rem/$b%"
}

/** Konversi persen ↔ pecahan yang tidak bulat tetapi sering muncul di TIU. */
internal object PercentGenerator {

    val FRACS: List<Frac> = listOf(
        1 to 3, 2 to 3, 1 to 6, 5 to 6, 1 to 7, 2 to 7, 3 to 7, 4 to 7, 5 to 7,
        1 to 8, 3 to 8, 5 to 8, 7 to 8, 1 to 9, 2 to 9, 4 to 9, 5 to 9,
        1 to 11, 1 to 12, 5 to 12, 7 to 12, 11 to 12, 1 to 15, 1 to 16, 3 to 16,
        5 to 16, 7 to 16, 9 to 16, 3 to 40, 1 to 40, 9 to 8, 5 to 4, 7 to 4, 4 to 3,
        7 to 6, 3 to 5, 2 to 5, 4 to 5, 3 to 4, 1 to 20, 1 to 25, 3 to 2,
    ).map { (n, d) -> Frac(n, d) }

    private fun nearest(f: Frac, k: Int): List<Frac> =
        FRACS.filter { it != f }.sortedBy { kotlin.math.abs(it.value - f.value) }.take(k)

    private fun hint(f: Frac): String =
        if (f.n == 1) "${percentText(1, f.d)} = 1/${f.d}."
        else "1/${f.d} = ${percentText(1, f.d)}, jadi ${f.n}/${f.d} = ${f.n} × ${percentText(1, f.d)} = ${percentText(f.n, f.d)}."

    private fun toFraction(rng: Random, f: Frac) = buildQuestion(
        rng, Category.PERSEN_PECAHAN, "Persen → pecahan: ${percentText(f.n, f.d)} = ${f.text}",
        "${percentText(f.n, f.d)} sama dengan pecahan ...",
        textOpt(f.text), nearest(f, 6).map { textOpt(it.text) }, hint(f),
    )

    private fun toPercent(rng: Random, f: Frac) = buildQuestion(
        rng, Category.PERSEN_PECAHAN, "Pecahan → persen: ${f.text} = ${percentText(f.n, f.d)}",
        "${f.text} sama dengan ...",
        textOpt(percentText(f.n, f.d)), nearest(f, 6).map { textOpt(percentText(it.n, it.d)) }, hint(f),
    )

    private fun applyPercent(rng: Random, f: Frac): Question {
        val maxK = maxOf(3, 480 / f.d)
        val k = rng.nextInt(3, minOf(maxK, 25) + 1)
        val base = f.d * k
        val ans = f.n.toLong() * k
        val cands = listOf(ans + k, ans - k, ans + 2 * k, ans - 2 * k, ans + 3 * k, ans + 5 * k, ans + 4 * k)
            .filter { it > 0 }
        return buildQuestion(
            rng, Category.PERSEN_PECAHAN, "Hitung cepat: ${percentText(f.n, f.d)} = ${f.text}",
            "${percentText(f.n, f.d)} dari ${formatNumber(base.toLong())} adalah ...",
            numOpt(ans), cands.map { numOpt(it) },
            "${percentText(f.n, f.d)} = ${f.text}. Jadi ${formatNumber(base.toLong())} : ${f.d} × ${f.n} = $k × ${f.n} = ${formatNumber(ans)}.",
        )
    }

    private fun compare(rng: Random, largest: Boolean): Question {
        val sorted = FRACS.filter { it.value < 1.0 }.sortedBy { it.value }
        // Ambil 5 pecahan yang nilainya berdekatan supaya harus dikonversi ke persen.
        val start = rng.nextInt(0, sorted.size - 10)
        val picks = (start until start + 10 step 2).map { sorted[it] }
        val target = if (largest) picks.maxBy { it.value } else picks.minBy { it.value }
        val order = picks.sortedBy { it.value }.joinToString(" < ") { "${it.text} (${percentText(it.n, it.d)})" }
        return buildQuestion(
            rng, Category.PERSEN_PECAHAN, "Membandingkan pecahan lewat persen",
            "Di antara pecahan berikut, yang nilainya paling ${if (largest) "besar" else "kecil"} adalah ...",
            textOpt(target.text), picks.filter { it != target }.map { textOpt(it.text) },
            "Ubah ke persen: $order.",
        )
    }

    fun generate(rng: Random, count: Int): List<Question> {
        require(count == 12)
        val pool = FRACS.shuffled(rng)
        val out = mutableListOf<Question>()
        var i = 0
        repeat(3) { out += toFraction(rng, pool[i++]) }
        repeat(3) { out += toPercent(rng, pool[i++]) }
        repeat(4) { out += applyPercent(rng, pool[i++]) }
        out += compare(rng, largest = true)
        out += compare(rng, largest = false)
        return out
    }
}
