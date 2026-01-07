package fftj_kt.ij

import fftj_kt.i18n.I18n
import fftj_kt.math.enums.ComplexPrecision
import fftj_kt.math.enums.ComplexValueType
import fftj_kt.math.enums.FourierDomainOrigin

val ComplexValueType.displayName: String
    get() = when (this) {
        ComplexValueType.ABS -> I18n.text("complexValue.abs", "Abs")
        ComplexValueType.IMAG_PART -> I18n.text("complexValue.imag", "Imaginary Part")
        ComplexValueType.REAL_PART -> I18n.text("complexValue.real", "Real Part")
        ComplexValueType.FREQUENCY_SPECTRUM -> I18n.text("complexValue.frequency", "Frequency Spectrum")
        ComplexValueType.FREQUENCY_SPECTRUM_LOG -> I18n.text("complexValue.frequencyLog", "Frequency Spectrum (logarithmic)")
        ComplexValueType.PHASE_SPECTRUM -> I18n.text("complexValue.phase", "Phase Spectrum")
        ComplexValueType.POWER_SPECTRUM -> I18n.text("complexValue.power", "Power Spectrum")
        ComplexValueType.POWER_SPECTRUM_LOG -> I18n.text("complexValue.powerLog", "Power Spectrum (logarithmic)")
    }

val ComplexPrecision.displayName: String
    get() = when (this) {
        ComplexPrecision.SINGLE -> I18n.text("precision.single", "Single Precision")
        ComplexPrecision.DOUBLE -> I18n.text("precision.double", "Double Precision")
    }

val FourierDomainOrigin.displayName: String
    get() = when (this) {
        FourierDomainOrigin.AT_ZERO -> I18n.text("origin.zero", "At (0,0,0)")
        FourierDomainOrigin.AT_CENTER -> I18n.text("origin.center", "At Volume-Center")
    }
