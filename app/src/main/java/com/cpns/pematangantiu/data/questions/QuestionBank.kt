package com.cpns.pematangantiu.data.questions

import com.cpns.pematangantiu.data.ExamRules
import kotlin.random.Random

/**
 * Bank soal pematangan TIU. Soal dibangkitkan secara deterministik dari seed paket,
 * jadi paket yang sama selalu berisi soal yang sama (penting untuk fitur review).
 * Komposisi per paket: 8 silogisme, 12 persen & pecahan, 8 angka hafalan, 7 figural.
 */
object QuestionBank {
    const val PACKAGE_COUNT = 5

    private val cache = mutableMapOf<Int, List<Question>>()

    @Synchronized
    fun packageQuestions(packageId: Int): List<Question> = cache.getOrPut(packageId) { generate(packageId) }

    private fun generate(packageId: Int): List<Question> {
        require(packageId in 1..PACKAGE_COUNT)
        val rng = Random(20261216 + packageId * 7919)
        val qs = buildList {
            addAll(SyllogismGenerator.generate(rng, packageId, 8))
            addAll(PercentGenerator.generate(rng, 12))
            addAll(MemorizeGenerator.generate(rng, 8))
            addAll(FiguralGenerator.generate(rng, 7))
        }
        check(qs.size == ExamRules.TIU_QUESTION_COUNT)
        return qs.mapIndexed { i, q -> q.copy(id = "P$packageId-${i + 1}") }
    }
}

internal fun buildQuestion(
    rng: Random,
    category: Category,
    concept: String,
    prompt: String,
    correct: Option,
    distractors: List<Option>,
    explanation: String,
    figure: List<Panel?>? = null,
): Question {
    val unique = distractors.distinct().filter { it != correct }
    require(unique.size >= 4) { "Distraktor kurang untuk: $prompt" }
    val options = (listOf(correct) + unique.take(4)).shuffled(rng)
    return Question(
        id = "",
        category = category,
        concept = concept,
        prompt = prompt,
        figure = figure,
        options = options,
        correctIndex = options.indexOf(correct),
        explanation = explanation,
    )
}

internal fun textOpt(s: String) = Option(text = s)
internal fun numOpt(n: Long) = Option(text = formatNumber(n))
internal fun formatNumber(n: Long): String {
    val s = kotlin.math.abs(n).toString().reversed().chunked(3).joinToString(".").reversed()
    return if (n < 0) "-$s" else s
}
