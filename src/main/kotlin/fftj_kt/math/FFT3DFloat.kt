package fftj_kt.math

import fftj_kt.math.enums.ComplexPrecision

class FFT3DFloat : FFT3D<Float>(FloatOps, ComplexPrecision.SINGLE) {
    override fun newComplex(re: Double, im: Double): Complex<Float> = Complex(FloatOps.fromDouble(re), FloatOps.fromDouble(im), FloatOps)
    override fun newInstance(): FFT3D<Float> = FFT3DFloat()
}
