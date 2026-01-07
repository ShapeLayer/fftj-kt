package fftj_kt.math

interface RealOps<T : Number> {
    val zero: T
    val one: T

    fun fromDouble(value: Double): T
    fun toDouble(value: T): Double

    fun add(a: T, b: T): T
    fun subtract(a: T, b: T): T
    fun multiply(a: T, b: T): T
    fun divide(a: T, b: T): T

    fun negate(value: T): T = subtract(zero, value)
}
