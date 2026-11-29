package com.staryo.campusmews.feature.sample.rule

import com.staryo.campusmews.model.common.Box
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals

class MockCatsOfTest {
    private val dim = 64

    private fun dot(a: FloatArray, b: FloatArray) = a.indices.sumOf { a[it].toDouble() * b[it] }

    @Test
    fun aPlainCatLooksLikeItsSampleCat() {
        val cats = mockCatsOf(listOf(DemoPhoto("abc", listOf(DemoCat("siti", listOf(1, 2, 3, 4))))), dim).getValue("abc")
        
        assertEquals(Box(1, 2, 3, 4), cats.single().box)
        assertContentEquals(sampleCatVector("siti", dim), cats.single().embedding)
    }

    @Test
    fun aLookalikeSitsAtTheGivenSimilarityToItsTarget() {
        val cat = DemoCat("cat15", listOf(0, 0, 9, 9), DemoLookalike("siti", 0.86))
        val vector = mockCatsOf(listOf(DemoPhoto("abc", listOf(cat))), dim).getValue("abc").single().embedding
        
        assertEquals(0.86, dot(vector, sampleCatVector("siti", dim)), 1e-5)
        assertEquals(1.0, dot(vector, vector), 1e-5)
    }

    @Test
    fun everyCatInAPhotoIsKept() {
        val photo = DemoPhoto("abc", listOf(DemoCat("pair-1", listOf(0, 0, 4, 4)), DemoCat("pair-2", listOf(5, 5, 9, 9))))
        
        assertEquals(2, mockCatsOf(listOf(photo), dim).getValue("abc").size)
    }
}
