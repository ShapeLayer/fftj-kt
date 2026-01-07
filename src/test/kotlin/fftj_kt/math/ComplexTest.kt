package fftj_kt.math

import fftj_kt.math.enums.ComplexValueType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.math.atan2
import kotlin.math.ln

class ComplexTest {

    private val doubleEpsilon = 1e-9
    private val floatEpsilon = 1e-5f

    @Test
    fun testDoubleInitializationAndSetters() {
        val c = Complex(1.0, 2.0, DoubleOps)
        assertEquals(1.0, c.re, doubleEpsilon)
        assertEquals(2.0, c.im, doubleEpsilon)

        c.set(3.0, 4.0)
        assertEquals(3.0, c.re, doubleEpsilon)
        assertEquals(4.0, c.im, doubleEpsilon)

        val other = Complex(5.0, 6.0, DoubleOps)
        c.set(other)
        assertEquals(5.0, c.re, doubleEpsilon)
        assertEquals(6.0, c.im, doubleEpsilon)
    }

    @Test
    fun testDoubleConjugate() {
        val c = Complex(1.0, 2.0, DoubleOps)

        val conjugated = c.conjugated()
        assertEquals(1.0, conjugated.re, doubleEpsilon)
        assertEquals(-2.0, conjugated.im, doubleEpsilon)
        assertEquals(1.0, c.re, doubleEpsilon)
        assertEquals(2.0, c.im, doubleEpsilon)

        c.conjugateInPlace()
        assertEquals(1.0, c.re, doubleEpsilon)
        assertEquals(-2.0, c.im, doubleEpsilon)
    }

    @Test
    fun testDoubleAddition() {
        val c = Complex(1.0, 2.0, DoubleOps)

        c.add(Complex(3.0, 4.0, DoubleOps))
        assertEquals(4.0, c.re, doubleEpsilon)
        assertEquals(6.0, c.im, doubleEpsilon)

        c.add(1.0, 1.0)
        assertEquals(5.0, c.re, doubleEpsilon)
        assertEquals(7.0, c.im, doubleEpsilon)

        c.add(2.0)
        assertEquals(7.0, c.re, doubleEpsilon)
        assertEquals(7.0, c.im, doubleEpsilon)
    }

    @Test
    fun testDoubleMultiplication() {
        val c = Complex(1.0, 2.0, DoubleOps)
        c.multiply(Complex(3.0, 4.0, DoubleOps))
        assertEquals(-5.0, c.re, doubleEpsilon)
        assertEquals(10.0, c.im, doubleEpsilon)

        c.multiply(2.0)
        assertEquals(-10.0, c.re, doubleEpsilon)
        assertEquals(20.0, c.im, doubleEpsilon)
    }

    @Test
    fun testDoubleDivision() {
        val c = Complex(1.0, 2.0, DoubleOps)
        c.divide(Complex(3.0, 4.0, DoubleOps))

        assertEquals(0.44, c.re, doubleEpsilon)
        assertEquals(0.08, c.im, doubleEpsilon)

        c.divide(2.0)
        assertEquals(0.22, c.re, doubleEpsilon)
        assertEquals(0.04, c.im, doubleEpsilon)
    }

    @Test
    fun testDoubleSpectrumAndMathFunctions() {
        val c = Complex(3.0, 4.0, DoubleOps)

        assertEquals(5.0, c.abs(), doubleEpsilon)
        assertEquals(5.0, c.frequencySpectrum(), doubleEpsilon)
        assertEquals(ln(1.0 + 5.0), c.frequencySpectrumLog(), doubleEpsilon)

        assertEquals(atan2(4.0, 3.0), c.phaseSpectrum(), doubleEpsilon)

        assertEquals(25.0, c.powerSpectrum(), doubleEpsilon)
        assertEquals(ln(1.0 + 25.0), c.powerSpectrumLog(), doubleEpsilon)
    }

    @Test
    fun testDoubleValueByEnum() {
        val c = Complex(3.0, 4.0, DoubleOps)

        assertEquals(5.0, c.value(ComplexValueType.ABS), doubleEpsilon)
        assertEquals(3.0, c.value(ComplexValueType.REAL_PART), doubleEpsilon)
        assertEquals(4.0, c.value(ComplexValueType.IMAG_PART), doubleEpsilon)
        assertEquals(25.0, c.value(ComplexValueType.POWER_SPECTRUM), doubleEpsilon)
    }

    @Test
    fun testDoubleCloneAndEquality() {
        val c1 = Complex(1.0, 2.0, DoubleOps)
        val c2 = c1.clone()

        assertNotSame(c1, c2)
        assertEquals(c1, c2)
        assertEquals(c1.hashCode(), c2.hashCode())

        c2.re = 5.0
        assertNotEquals(c1, c2)
    }

    @Test
    fun testDoubleArrayNormalization() {
        val c1 = Complex(1.0, 0.0, DoubleOps)
        val c2 = Complex(3.0, 4.0, DoubleOps)

        val data = arrayOf(arrayOf(arrayOf(c1, c2)))

        Complex.normalizeToMaxAbsValue(data, 10.0)

        assertEquals(2.0, c1.re, doubleEpsilon)
        assertEquals(0.0, c1.im, doubleEpsilon)

        assertEquals(6.0, c2.re, doubleEpsilon)
        assertEquals(8.0, c2.im, doubleEpsilon)
        assertEquals(10.0, c2.abs(), doubleEpsilon)
    }

    @Test
    fun testFloatGenericsAndOperations() {
        val cFloat = Complex(1.0f, 2.0f, FloatOps)

        assertEquals(1.0f, cFloat.re, floatEpsilon)
        assertEquals(2.0f, cFloat.im, floatEpsilon)

        cFloat.add(Complex(0.5f, 0.5f, FloatOps))
        assertEquals(1.5f, cFloat.re, floatEpsilon)
        assertEquals(2.5f, cFloat.im, floatEpsilon)

        cFloat.conjugateInPlace()
        assertEquals(1.5f, cFloat.re, floatEpsilon)
        assertEquals(-2.5f, cFloat.im, floatEpsilon)

        cFloat.set(10.0, 20.0)
        assertEquals(10.0f, cFloat.re, floatEpsilon)
        assertEquals(20.0f, cFloat.im, floatEpsilon)
    }
}
