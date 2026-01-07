package fftj_kt.ij

import ij.ImagePlus
import ij.ImageStack
import ij.process.FloatProcessor
import java.util.Locale
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class FFTJPluginTest {
    private var originalLocale: Locale? = null

    @BeforeTest
    fun setLocale() {
        originalLocale = Locale.getDefault()
        Locale.setDefault(Locale.ENGLISH)
    }

    @AfterTest
    fun restoreLocale() {
        originalLocale?.let { Locale.setDefault(it) }
    }

    private fun makeStack(width: Int, height: Int, depth: Int): ImagePlus {
        val stack = ImageStack(width, height)
        repeat(depth) {
            stack.addSlice(FloatProcessor(width, height))
        }
        return ImagePlus("test", stack)
    }

    @Test
    fun `power-of-two dims pass validation`() {
        val plugin = FFTJPlugin()
        val real = makeStack(4, 4, 4)
        val result = plugin.validatePowerOfTwo(real, null)
        assertNull(result)
    }

    @Test
    fun `non power-of-two dims fail validation`() {
        val plugin = FFTJPlugin()
        val real = makeStack(3, 4, 4)
        val result = plugin.validatePowerOfTwo(real, null)
        assertEquals("Only power-of-two dimensions are supported. Got 3x4x4." to Triple(4, 4, 4), result)
    }

    @Test
    fun `imaginary stack must match dimensions`() {
        val plugin = FFTJPlugin()
        val real = makeStack(4, 4, 4)
        val imag = makeStack(4, 4, 2)
        val result = plugin.validatePowerOfTwo(real, imag)
        assertEquals("Real/imaginary stacks must have identical dimensions." to null, result)
    }
}