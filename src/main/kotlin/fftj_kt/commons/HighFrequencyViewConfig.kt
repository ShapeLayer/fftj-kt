package fftj_kt.commons

data class HighFrequencyViewConfig(
    val enableSuppressLowFrequency: Boolean = false,
    val suppressionRadiusFraction: Double = 0.12,   // 0.0 ~ 0.95: Central suppression radius (normalized value)
    val suppressionFloor: Double = 0.1,             // Minimum retention ratio in the central suppression area (0.0~1.0)
    val gamma: Double = 1.8,                        // Strength of high-frequency emphasis
    val clipPercentile: Double = 0.995,             // Clipping ratio for top values
    val peakPixelLogScale: Boolean = false,         // Whether to use log scaling for peak pixels
)
