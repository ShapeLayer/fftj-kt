package fftj_kt.math

object FloatOps : RealOps<Float> {
    override val zero: Float = 0f
    override val one: Float = 1f

    override fun fromDouble(value: Double): Float = value.toFloat()
    override fun toDouble(value: Float): Double = value.toDouble()

    override fun add(a: Float, b: Float): Float = a + b
    override fun subtract(a: Float, b: Float): Float = a - b
    override fun multiply(a: Float, b: Float): Float = a * b
    override fun divide(a: Float, b: Float): Float = a / b
}
