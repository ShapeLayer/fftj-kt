package fftj_kt.math

sealed class SpectrumCanvas {
    object Original : SpectrumCanvas()
    object AutoGrow : SpectrumCanvas()
    data class Custom(val width: Int, val height: Int, val depth: Int) : SpectrumCanvas()
}
