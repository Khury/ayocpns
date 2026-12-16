package com.cpns.pematangantiu.data.questions

import kotlin.random.Random

/** Angka yang layak dihafal karena sering muncul: kuadrat, kubik, akar, pangkat, tripel Pythagoras, trik perkalian. */
internal object MemorizeGenerator {

    private val SUP = mapOf('0' to '⁰', '1' to '¹', '2' to '²', '3' to '³', '4' to '⁴', '5' to '⁵', '6' to '⁶', '7' to '⁷', '8' to '⁸', '9' to '⁹')
    private fun sup(n: Int) = n.toString().map { SUP.getValue(it) }.joinToString("")
    private fun pow(b: Long, e: Int): Long { var r = 1L; repeat(e) { r *= b }; return r }

    private fun cat(rng: Random, concept: String, prompt: String, ans: Long, wrong: List<Long>, expl: String) =
        buildQuestion(rng, Category.ANGKA_HAFALAN, concept, prompt, numOpt(ans), wrong.filter { it > 0 }.map { numOpt(it) }, expl)

    private fun square(rng: Random, n: Long) = cat(
        rng, "Kuadrat 11–30", "${n}² = ...", n * n,
        listOf(n * n - 10, n * n + 10, (n + 1) * (n + 1), (n - 1) * (n - 1), n * n + 20),
        "${n}² = ${formatNumber(n * n)}. Hafalkan kuadrat 11 sampai 30, sangat sering dipakai.",
    )

    private fun cube(rng: Random, n: Long) = cat(
        rng, "Kubik 1–15", "${n}³ = ...", n * n * n,
        listOf(n * n * n - 100, n * n * n + 100, (n + 1) * (n + 1) * (n + 1), (n - 1) * (n - 1) * (n - 1), n * n * (n + 1)),
        "${n}³ = ${formatNumber(n * n * n)}.",
    )

    private fun sqrt(rng: Random, m: Long) = cat(
        rng, "Akar kuadrat sempurna", "√${formatNumber(m * m)} = ...", m,
        listOf(m - 1, m + 1, m - 2, m + 2, m + 3),
        "${m}² = ${formatNumber(m * m)}, jadi √${formatNumber(m * m)} = $m. Petunjuk: angka satuan ${(m * m) % 10} berasal dari bilangan berakhiran ${unitHint(m)}.",
    )

    private fun unitHint(m: Long): String = when ((m * m) % 10) {
        1L -> "1 atau 9"; 4L -> "2 atau 8"; 9L -> "3 atau 7"; 6L -> "4 atau 6"; 5L -> "5"; else -> "0"
    }

    private fun cubeRoot(rng: Random, m: Long) = cat(
        rng, "Akar pangkat tiga", "∛${formatNumber(m * m * m)} = ...", m,
        listOf(m - 1, m + 1, m - 2, m + 2, m + 3),
        "${m}³ = ${formatNumber(m * m * m)}. Angka satuan kubik menentukan angka satuan akarnya (mis. ...8 → 2, ...2 → 8, ...7 → 3, ...3 → 7).",
    )

    private fun power(rng: Random): Question {
        val (b, e) = listOf(2L to rng.nextInt(7, 13), 3L to rng.nextInt(4, 8), 5L to rng.nextInt(3, 6)).random(rng)
        val ans = pow(b, e)
        return cat(
            rng, "Pangkat 2, 3, dan 5", "$b${sup(e)} = ...", ans,
            listOf(pow(b, e - 1), pow(b, e + 1), ans + 2 * b, ans - 2 * b, ans * 2),
            "$b${sup(e)} = ${formatNumber(ans)}. Hafalkan 2¹–2¹², 3¹–3⁷, 5¹–5⁵.",
        )
    }

    private val TRIPLES = listOf(Triple(3, 4, 5), Triple(5, 12, 13), Triple(8, 15, 17), Triple(7, 24, 25), Triple(20, 21, 29), Triple(9, 40, 41))

    private fun pythagoras(rng: Random): Question {
        val (a0, b0, c0) = TRIPLES.random(rng)
        val k = if (a0 == 3) rng.nextInt(2, 7) else rng.nextInt(1, 3)
        val a = a0 * k.toLong(); val b = b0 * k.toLong(); val c = c0 * k.toLong()
        val askHyp = rng.nextBoolean()
        val base = "($a0, $b0, $c0)"
        return if (askHyp) cat(
            rng, "Tripel Pythagoras $base", "Segitiga siku-siku memiliki sisi siku-siku $a cm dan $b cm. Panjang sisi miringnya adalah ... cm", c,
            listOf(c - k, c + k, c + 2 * k, a + b, c - 2 * k),
            "Tripel $base dikali $k → ($a, $b, $c). Tidak perlu menghitung akar.",
        ) else cat(
            rng, "Tripel Pythagoras $base", "Segitiga siku-siku memiliki sisi miring $c cm dan salah satu sisi siku-sikunya $a cm. Panjang sisi siku-siku lainnya adalah ... cm", b,
            listOf(b - k, b + k, b + 2 * k, c - a, b - 2 * k),
            "Tripel $base dikali $k → ($a, $b, $c).",
        )
    }

    private fun trick(rng: Random): Question {
        data class T(val f: Long, val unit: Long, val result: Long, val note: String)
        val t = listOf(
            T(125, 8, 1000, "125 = 1000/8"),
            T(25, 4, 100, "25 = 100/4"),
            T(75, 4, 300, "75 = 300/4"),
            T(375, 8, 3000, "375 = 3000/8"),
            T(625, 16, 10000, "625 = 10.000/16"),
        ).random(rng)
        val m = rng.nextInt(3, 13).toLong()
        val other = t.unit * m
        val ans = t.result * m
        return cat(
            rng, "Trik perkalian: ${t.note}", "${t.f} × ${formatNumber(other)} = ...", ans,
            listOf(ans - t.f, ans + t.f, ans + t.result / 2, ans - t.result / 2, ans + t.result),
            "${t.note}, jadi ${t.f} × ${formatNumber(other)} = ${formatNumber(other)} : ${t.unit} × ${formatNumber(t.result)} = $m × ${formatNumber(t.result)} = ${formatNumber(ans)}.",
        )
    }

    fun generate(rng: Random, count: Int): List<Question> {
        require(count == 8)
        val sq = (11L..30L).shuffled(rng)
        return listOf(
            square(rng, sq[0]),
            square(rng, sq[1]),
            cube(rng, rng.nextLong(5, 16)),
            sqrt(rng, rng.nextLong(21, 40)),
            cubeRoot(rng, rng.nextLong(6, 16)),
            power(rng),
            pythagoras(rng),
            trick(rng),
        )
    }
}
