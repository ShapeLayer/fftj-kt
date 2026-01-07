package fftj_kt.math

object DoubleOps : RealOps<Double> {
    override val zero: Double = 0.0
    override val one: Double = 1.0

    override fun fromDouble(value: Double): Double = value
    override fun toDouble(value: Double): Double = value

    override fun add(a: Double, b: Double): Double = a + b
    override fun subtract(a: Double, b: Double): Double = a - b
    override fun multiply(a: Double, b: Double): Double = a * b
    override fun divide(a: Double, b: Double): Double = a / b
}
