package com.cpns.pematangantiu.data.questions

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class QuestionBankTest {

    private val all = (1..QuestionBank.PACKAGE_COUNT).map { QuestionBank.packageQuestions(it) }

    @Test
    fun everyPackageHas35QuestionsWithTheExpectedMix() {
        all.forEach { qs ->
            assertEquals(35, qs.size)
            assertEquals(8, qs.count { it.category == Category.SILOGISME })
            assertEquals(12, qs.count { it.category == Category.PERSEN_PECAHAN })
            assertEquals(8, qs.count { it.category == Category.ANGKA_HAFALAN })
            assertEquals(7, qs.count { it.category == Category.FIGURAL })
        }
    }

    @Test
    fun everyQuestionHasFiveDistinctOptionsAndAValidAnswer() {
        all.flatten().forEach { q ->
            assertEquals(q.prompt, 5, q.options.size)
            assertEquals(q.prompt, 5, q.options.distinct().size)
            assertTrue(q.prompt, q.correctIndex in 0..4)
            q.options.forEach { assertTrue(q.prompt, (it.text != null) xor (it.panel != null)) }
        }
    }

    @Test
    fun generationIsDeterministic() {
        // Review bergantung pada ini: soal yang sama harus terbangkit ulang dengan urutan pilihan yang sama.
        val again = QuestionBank.packageQuestions(3)
        assertEquals(all[2], again)
    }

    @Test
    fun packagesAreDifferent() {
        for (i in all.indices) for (j in i + 1 until all.size) {
            assertNotEquals(all[i].map { it.prompt }, all[j].map { it.prompt })
        }
    }

    @Test
    fun percentTextFormatsCommonValues() {
        assertEquals("62,5%", percentText(5, 8))
        assertEquals("33 1/3%", percentText(1, 3))
        assertEquals("6,25%", percentText(1, 16))
        assertEquals("112,5%", percentText(9, 8))
        assertEquals("14 2/7%", percentText(1, 7))
        assertEquals("8 1/3%", percentText(1, 12))
        assertEquals("7,5%", percentText(3, 40))
    }

    @Test
    fun percentToFractionAnswersAreCorrect() {
        val re = Regex("^(.+%) sama dengan pecahan \\.\\.\\.$")
        val qs = all.flatten().filter { re.matches(it.prompt) }
        assertTrue(qs.isNotEmpty())
        qs.forEach { q ->
            val pct = re.find(q.prompt)!!.groupValues[1]
            val (n, d) = q.options[q.correctIndex].text!!.split("/").map { it.toInt() }
            assertEquals(pct, percentText(n, d))
            // Tidak boleh ada pilihan lain yang nilainya sama.
            q.options.filterIndexed { i, _ -> i != q.correctIndex }.forEach {
                val (a, b) = it.text!!.split("/").map { s -> s.toInt() }
                assertNotEquals(pct, percentText(a, b))
            }
        }
    }

    @Test
    fun percentOfNumberAnswersAreCorrect() {
        val re = Regex("^(.+)% dari ([\\d.]+) adalah \\.\\.\\.$")
        val qs = all.flatten().filter { re.matches(it.prompt) }
        assertEquals(20, qs.size)
        qs.forEach { q ->
            val (pctText, nText) = re.find(q.prompt)!!.destructured
            val frac = PercentGenerator.FRACS.first { percentText(it.n, it.d) == "$pctText%" }
            val n = nText.replace(".", "").toLong()
            val expected = n * frac.n / frac.d
            assertEquals(0, (n * frac.n) % frac.d)
            assertEquals(formatNumber(expected), q.options[q.correctIndex].text)
        }
    }

    @Test
    fun squareAndRootAnswersAreCorrect() {
        val sq = Regex("^(\\d+)² = \\.\\.\\.$")
        val rt = Regex("^√([\\d.]+) = \\.\\.\\.$")
        all.flatten().forEach { q ->
            sq.find(q.prompt)?.let {
                val n = it.groupValues[1].toLong()
                assertEquals(formatNumber(n * n), q.options[q.correctIndex].text)
            }
            rt.find(q.prompt)?.let {
                val v = it.groupValues[1].replace(".", "").toLong()
                val ans = q.options[q.correctIndex].text!!.toLong()
                assertEquals(v, ans * ans)
            }
        }
    }

    @Test
    fun figuralOptionsAreVisuallyDistinct() {
        all.flatten().filter { it.category == Category.FIGURAL }.forEach { q ->
            val keys = q.options.map { o ->
                val p = o.panel!!
                // Segitiga memiliki simetri putar 120°.
                val rot = if (p.kind == ShapeKind.POLYGON) norm(p.rotation) % (360 / p.sides) else norm(p.rotation)
                listOf(p.kind, p.sides, rot, p.filled, p.mirrored, p.count)
            }
            assertEquals(q.prompt, 5, keys.distinct().size)
        }
    }
}
