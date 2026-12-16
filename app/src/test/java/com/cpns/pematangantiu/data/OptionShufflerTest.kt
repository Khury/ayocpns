package com.cpns.pematangantiu.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class OptionShufflerTest {

    @Test
    fun everyOrderIsAPermutation() {
        val orders = OptionShuffler.orders(List(35) { it % 5 }, 5, null, Random(1))
        assertEquals(35, orders.size)
        orders.forEach { assertEquals((0 until 5).toList(), it.sorted()) }
    }

    @Test
    fun correctAnswerMovesAwayFromPreviousPosition() {
        val correct = List(35) { it % 5 }
        repeat(20) { seed ->
            val first = OptionShuffler.orders(correct, 5, null, Random(seed))
            val prevPositions = first.mapIndexed { i, o -> o.indexOf(correct[i]) }
            val second = OptionShuffler.orders(correct, 5, prevPositions, Random(seed + 100))
            second.forEachIndexed { i, o -> assertNotEquals(prevPositions[i], o.indexOf(correct[i])) }
        }
    }

    @Test
    fun ordersDifferBetweenAttempts() {
        val correct = List(35) { 0 }
        val a = OptionShuffler.orders(correct, 5, null, Random(7))
        val b = OptionShuffler.orders(correct, 5, null, Random(8))
        assertTrue(a != b)
    }

    @Test
    fun encodeDecodeRoundTripAndFallback() {
        val o = listOf(3, 0, 4, 1, 2)
        assertEquals(o, OptionShuffler.decode(OptionShuffler.encode(o), 5))
        assertEquals((0 until 5).toList(), OptionShuffler.decode("rusak", 5))
        assertEquals((0 until 5).toList(), OptionShuffler.decode("0,0,1,2,3", 5))
    }
}
