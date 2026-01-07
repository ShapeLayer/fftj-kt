package fftj_kt.math

import fftj_kt.math.enums.*
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.ln

class Complex<T : Number>(
    var re: T,
    var im: T,
    private val ops: RealOps<T>,
) : Cloneable {

    fun set(re: Double, im: Double) {
        this.re = ops.fromDouble(re)
        this.im = ops.fromDouble(im)
    }

    fun set(other: Complex<T>) {
        re = other.re
        im = other.im
    }

    fun conjugateInPlace() {
        im = ops.negate(im)
    }

    fun conjugated(): Complex<T> = Complex(re, ops.negate(im), ops)

    fun add(other: Complex<T>) {
        re = ops.add(re, other.re)
        im = ops.add(im, other.im)
    }

    fun add(re: Double, im: Double) {
        this.re = ops.add(this.re, ops.fromDouble(re))
        this.im = ops.add(this.im, ops.fromDouble(im))
    }

    fun add(real: Double) {
        re = ops.add(re, ops.fromDouble(real))
    }

    fun divide(other: Complex<T>) {
        val divisor = powerTerm(other)
        val real = (ops.toDouble(re) * ops.toDouble(other.re) + ops.toDouble(im) * ops.toDouble(other.im)) / divisor
        val imag = (ops.toDouble(im) * ops.toDouble(other.re) - ops.toDouble(re) * ops.toDouble(other.im)) / divisor
        set(real, imag)
    }

    fun divide(realDivisor: Double) {
        set(ops.toDouble(re) / realDivisor, ops.toDouble(im) / realDivisor)
    }

    fun multiply(other: Complex<T>) {
        val real = ops.toDouble(re) * ops.toDouble(other.re) - ops.toDouble(im) * ops.toDouble(other.im)
        val imag = ops.toDouble(re) * ops.toDouble(other.im) + ops.toDouble(im) * ops.toDouble(other.re)
        set(real, imag)
    }

    fun multiply(realMultiplier: Double) {
        set(ops.toDouble(re) * realMultiplier, ops.toDouble(im) * realMultiplier)
    }

    fun abs(): Double = hypot(ops.toDouble(re), ops.toDouble(im))

    fun frequencySpectrum(): Double = abs()

    fun frequencySpectrumLog(): Double = ln(1.0 + abs())

    fun phaseSpectrum(): Double = atan2(ops.toDouble(im), ops.toDouble(re))

    fun powerSpectrum(): Double = powerTerm(this)

    fun powerSpectrumLog(): Double = ln(1.0 + powerSpectrum())

    fun value(type: ComplexValueType): Double = when (type) {
        ComplexValueType.ABS -> abs()
        ComplexValueType.IMAG_PART -> ops.toDouble(im)
        ComplexValueType.REAL_PART -> ops.toDouble(re)
        ComplexValueType.FREQUENCY_SPECTRUM -> frequencySpectrum()
        ComplexValueType.FREQUENCY_SPECTRUM_LOG -> frequencySpectrumLog()
        ComplexValueType.PHASE_SPECTRUM -> phaseSpectrum()
        ComplexValueType.POWER_SPECTRUM -> powerSpectrum()
        ComplexValueType.POWER_SPECTRUM_LOG -> powerSpectrumLog()
    }

    override fun equals(other: Any?): Boolean {
        if (other !is Complex<*>) return false
        return re.toDouble() == other.re.toDouble() && im.toDouble() == other.im.toDouble()
    }

    override fun hashCode(): Int = 31 * re.toDouble().hashCode() + im.toDouble().hashCode()

    public override fun clone(): Complex<T> = Complex(re, im, ops)

    private fun powerTerm(value: Complex<T>): Double {
        val r = ops.toDouble(value.re)
        val i = ops.toDouble(value.im)
        return r * r + i * i
    }

    companion object {
        fun <T : Number> normalizeToMaxAbsValue(data: Array<Array<Array<Complex<T>>>>, targetMax: Double) {
            var max = Double.MIN_VALUE
            for (x in data.indices) {
                for (y in data[x].indices) {
                    for (z in data[x][y].indices) {
                        max = maxOf(max, data[x][y][z].abs())
                    }
                }
            }

            if (max == 0.0) return

            val scale = targetMax / max
            for (x in data.indices) {
                for (y in data[x].indices) {
                    for (z in data[x][y].indices) {
                        data[x][y][z].multiply(scale)
                    }
                }
            }
        }
    }
}
