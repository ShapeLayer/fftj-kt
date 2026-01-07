package fftj_kt.math

import fftj_kt.math.enums.ComplexPrecision

class FFT3DDouble : FFT3D<Double>(DoubleOps, ComplexPrecision.DOUBLE) {
    override fun newComplex(re: Double, im: Double): Complex<Double> = Complex(re, im, DoubleOps)
    override fun newInstance(): FFT3D<Double> = FFT3DDouble()
}
