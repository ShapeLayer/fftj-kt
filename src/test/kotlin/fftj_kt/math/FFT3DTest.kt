package fftj_kt.math

import fftj_kt.math.enums.ComplexValueType
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import kotlin.random.Random

class FFT3DTest {

    private val doubleDelta = 1e-9
    private val floatDelta = 1e-4f

    @Test
    fun testDoubleRoundTripPowerOfTwo() {
        val size = 8
        val fft = FFT3DDouble()
        val originalData = createRandomDoubleData(size, size, size)

        fft.setData(originalData)
        val copyForComparison = fft.deepCopy()

        fft.fft()
        fft.ifft()

        val resultData = fft.getData()!!

        assertArrayEquals3D(copyForComparison.getData()!!, resultData, doubleDelta)
    }

    @Test
    fun testDoubleRoundTripArbitrarySize() {
        val size = 5
        val fft = FFT3DDouble()
        val originalData = createRandomDoubleData(size, size, size)

        fft.setData(originalData)
        val copyForComparison = fft.deepCopy()

        fft.fft()
        fft.ifft()

        val resultData = fft.getData()!!

        assertArrayEquals3D(copyForComparison.getData()!!, resultData, doubleDelta)
    }

    @Test
    fun testFloatRoundTrip() {
        val size = 4
        val fft = FFT3DFloat()
        val originalData = createRandomFloatData(size, size, size)

        fft.setData(originalData)
        val copyForComparison = fft.deepCopy()

        fft.fft()
        fft.ifft()

        val resultData = fft.getData()!!

        assertArrayEquals3DFloat(copyForComparison.getData()!!, resultData, floatDelta)
    }

    @Test
    fun testDimensions() {
        val fft = FFT3DDouble()
        val data = createRandomDoubleData(4, 6, 8)
        fft.setData(data)

        val dims = fft.dimensions()
        assertEquals(4, dims.first)
        assertEquals(6, dims.second)
        assertEquals(8, dims.third)
    }

    @Test
    fun testDeepCopy() {
        val fft = FFT3DDouble()
        val data = createRandomDoubleData(2, 2, 2)
        fft.setData(data)

        val clone = fft.deepCopy()

        assertNotSame(fft, clone)
        assertNotSame(fft.getData(), clone.getData())
        assertTrue(fft.isOfEqualSize(clone))

        val originalVal = fft.getData()!![0][0][0]
        originalVal.set(100.0, 100.0)

        val cloneVal = clone.getData()!![0][0][0]
        assertNotEquals(originalVal.re, cloneVal.re, doubleDelta)
    }

    @Test
    fun testRearrangeData() {
        val fft = FFT3DDouble()

        val data = Array(4) { Array(4) { Array(4) { Complex(0.0, 0.0, DoubleOps) } } }

        data[0][0][0].set(10.0, 0.0)
        data[3][3][3].set(20.0, 0.0)

        fft.setData(data)
        fft.rearrangeData()

        val result = fft.getData()!!

        assertEquals(10.0, result[2][2][2].re, doubleDelta)
        assertEquals(20.0, result[1][1][1].re, doubleDelta)
    }

    @Test
    fun testGetRearrangedDataReferences() {
        val fft = FFT3DDouble()
        val data = Array(4) { Array(4) { Array(4) { Complex(0.0, 0.0, DoubleOps) } } }
        data[0][0][0].set(100.0, 0.0)

        fft.setData(data)

        val rearranged = fft.getRearrangedDataReferences()

        assertEquals(100.0, rearranged[2][2][2].re, doubleDelta)

        assertEquals(100.0, fft.getData()!![0][0][0].re, doubleDelta)
    }

    @Test
    fun testAutoGrowLogic() {
        val fft = FFT3DDouble()

        val data = Array(4) { Array(4) { Array(4) { Complex(1.0, 0.0, DoubleOps) } } }

        data[0][0][0].set(100.0, 0.0)
        data[1][1][1].set(10.0, 0.0)

        fft.setData(data)

        val imagePlus = fft.toImagePlus(
            type = ComplexValueType.ABS,
            canvas = SpectrumCanvas.AutoGrow
        )

        val stack = imagePlus.stack
        assertEquals(8, stack.width)
        assertEquals(8, stack.height)
        assertEquals(8, stack.size)
    }

    private fun createRandomDoubleData(x: Int, y: Int, z: Int): Array<Array<Array<Complex<Double>>>> {
        return Array(x) {
            Array(y) {
                Array(z) {
                    Complex(Random.nextDouble(), Random.nextDouble(), DoubleOps)
                }
            }
        }
    }

    private fun createRandomFloatData(x: Int, y: Int, z: Int): Array<Array<Array<Complex<Float>>>> {
        return Array(x) {
            Array(y) {
                Array(z) {
                    Complex(Random.nextFloat(), Random.nextFloat(), FloatOps)
                }
            }
        }
    }

    private fun assertArrayEquals3D(expected: Array<Array<Array<Complex<Double>>>>, actual: Array<Array<Array<Complex<Double>>>>, delta: Double) {
        assertEquals(expected.size, actual.size)
        assertEquals(expected[0].size, actual[0].size)
        assertEquals(expected[0][0].size, actual[0][0].size)

        for (x in expected.indices) {
            for (y in expected[x].indices) {
                for (z in expected[x][y].indices) {
                    assertEquals(expected[x][y][z].re, actual[x][y][z].re, delta, "Mismatch at [$x][$y][$z] Real")
                    assertEquals(expected[x][y][z].im, actual[x][y][z].im, delta, "Mismatch at [$x][$y][$z] Imag")
                }
            }
        }
    }

    private fun assertArrayEquals3DFloat(expected: Array<Array<Array<Complex<Float>>>>, actual: Array<Array<Array<Complex<Float>>>>, delta: Float) {
        assertEquals(expected.size, actual.size)
        assertEquals(expected[0].size, actual[0].size)
        assertEquals(expected[0][0].size, actual[0][0].size)

        for (x in expected.indices) {
            for (y in expected[x].indices) {
                for (z in expected[x][y].indices) {
                    assertEquals(expected[x][y][z].re, actual[x][y][z].re, delta, "Mismatch at [$x][$y][$z] Real")
                    assertEquals(expected[x][y][z].im, actual[x][y][z].im, delta, "Mismatch at [$x][$y][$z] Imag")
                }
            }
        }
    }
}
