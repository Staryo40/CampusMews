package com.staryo.campusmews.feature.sample.rule

import kotlin.math.abs
import kotlin.math.sqrt
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class SampleCatVectorTest {
    @Test
    fun sameCatSameVector() {
        assertContentEquals(sampleCatVector("siti", 64), sampleCatVector("siti", 64))
    }

    @Test
    fun differentCatsDiffer() {
        assertFalse(sampleCatVector("siti", 64).contentEquals(sampleCatVector("ocil", 64)))
    }

    @Test
    fun vectorHasUnitLength() {
        val length = sqrt(sampleCatVector("cat87", 1024).sumOf { (it * it).toDouble() })
        
        assertTrue(abs(length - 1.0) < 1e-4)
    }
}
