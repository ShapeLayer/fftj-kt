package fftj_kt.ij

import fftj_kt.commons.ImageMeta
import fftj_kt.i18n.I18n
import fftj_kt.math.FFT3DDouble
import fftj_kt.math.FFT3D
import fftj_kt.math.FFT3DFloat
import fftj_kt.math.enums.*
import ij.IJ
import ij.ImagePlus
import ij.WindowManager
import ij.gui.GenericDialog
import ij.plugin.PlugIn

class FFTJPlugin : PlugIn {
    override fun run(arg: String?) {
        try {
            if (arg.equals("about", ignoreCase = true)) {
                showAbout()
                return
            }

            if (IJ.versionLessThan("1.53t")) {
                IJ.error(PLUGIN_TITLE, I18n.text("error.version", "Requires ImageJ 1.53t or newer."))
                return
            }

            val ids = WindowManager.getIDList() ?: run {
                IJ.noImage()
                return
            }

            val images = ids.toList().mapNotNull { id -> WindowManager.getImage(id)?.let { id to it } }
            if (images.isEmpty()) {
                IJ.noImage()
                return
            }

            val titles = images.map { it.second.title }.toTypedArray()
            val titlesWithNone = arrayOf("<none>", *titles)

            val focusedId = WindowManager.getCurrentImage()?.id
            val focusedIndex = focusedId?.let { id -> images.indexOfFirst { it.first == id } }?.takeIf { it >= 0 } ?: -1
            val realDefaultIndex = if (focusedIndex >= 0) focusedIndex + 1 else 0

            val gd = GenericDialog(PLUGIN_TITLE)
            gd.addChoice(I18n.text("dialog.real", "Real part of input:"), titlesWithNone, titlesWithNone[realDefaultIndex])
            gd.addChoice(I18n.text("dialog.imag", "Imaginary part of input:"), titlesWithNone, titlesWithNone.first())
            gd.addChoice(
                I18n.text("dialog.precision", "Complex Number Precision:"),
                arrayOf(ComplexPrecision.SINGLE.displayName, ComplexPrecision.DOUBLE.displayName),
                ComplexPrecision.SINGLE.displayName,
            )
            gd.addChoice(
                I18n.text("dialog.direction", "FFT Direction:"),
                arrayOf(I18n.text("dialog.forward", "forward"), I18n.text("dialog.inverse", "inverse")),
                I18n.text("dialog.forward", "forward"),
            )
            gd.showDialog()
            if (gd.wasCanceled()) return

            val realChoiceIndex = gd.nextChoiceIndex
            val imagChoiceIndex = gd.nextChoiceIndex
            val precisionChoice = gd.nextChoiceIndex
            val directionChoice = gd.nextChoiceIndex

            val real = if (realChoiceIndex == 0) null else images.getOrNull(realChoiceIndex - 1)?.second
            if (real == null) {
                IJ.error(I18n.text("error.realSelection", "Invalid real part selection."))
                return
            }
            val imaginary = if (imagChoiceIndex == 0) null else images.getOrNull(imagChoiceIndex - 1)?.second

            if (!isGrayscale(real) || (imaginary != null && !isGrayscale(imaginary))) {
                IJ.error(I18n.text("error.grayscale", "Only 8/16/32-bit grayscale images are supported."))
                return
            }

            val dimCheck = validatePowerOfTwo(real, imaginary)
            if (dimCheck != null) {
                val (msg, suggestion) = dimCheck
                val gdWarn = GenericDialog(PLUGIN_TITLE)
                gdWarn.addMessage(msg)
                if (suggestion != null) {
                    gdWarn.addCheckbox(
                        I18n.text(
                            "pad.checkbox",
                            "Pad to %sx%sx%s (zero-fill)",
                        ).format(suggestion.first, suggestion.second, suggestion.third),
                        true,
                    )
                }
                gdWarn.showDialog()
                if (gdWarn.wasCanceled()) return
                if (suggestion != null && gdWarn.getNextBoolean()) {
                    val (tw, th, tz) = suggestion
                    padToPowerOfTwo(real, imaginary, tw, th, tz).also { (pr, pi) ->
                        // replace references for downstream processing
                        process(realChoiceIndex, imagChoiceIndex, pr, pi, precisionChoice, directionChoice)
                    }
                    return
                } else {
                    IJ.error(PLUGIN_TITLE, msg)
                    return
                }
            }

            process(realChoiceIndex, imagChoiceIndex, real, imaginary, precisionChoice, directionChoice)
        } catch (t: Throwable) {
            IJ.error(PLUGIN_TITLE, I18n.text("error.failed", "Failed: %s").format(t.message))
            IJ.log("[FFTJ_KT] ${t.javaClass.simpleName}: ${t.message}")
            t.printStackTrace()
        }
    }

    private fun process(
        realChoiceIndex: Int,
        imagChoiceIndex: Int,
        real: ImagePlus,
        imaginary: ImagePlus?,
        precisionChoice: Int,
        directionChoice: Int,
    ) {
        val transformer = if (precisionChoice == 0) FFT3DFloat() else FFT3DDouble()
        transformer.setData(real.stack, imaginary?.stack)
            val direction = if (directionChoice == 0) FFT3D.Direction.FORWARD else FFT3D.Direction.INVERSE
        transformer.fft(direction)
        OutputFrame(PLUGIN_TITLE, ImageMeta(real.title, imaginary?.title), transformer)
    }

    // Returns error message and optional suggested padded dims when not power-of-two.
    internal fun validatePowerOfTwo(real: ImagePlus, imaginary: ImagePlus?): Pair<String, Triple<Int, Int, Int>?>? {
        val w = real.width
        val h = real.height
        val z = real.stackSize
        if (!isPowerOfTwo(w) || !isPowerOfTwo(h) || !isPowerOfTwo(z)) {
            return I18n.text("error.pow2", "Only power-of-two dimensions are supported. Got %sx%sx%s.")
                .format(w, h, z) to Triple(nextPow2(w), nextPow2(h), nextPow2(z))
        }

        if (imaginary != null) {
            if (imaginary.width != w || imaginary.height != h || imaginary.stackSize != z) {
                return I18n.text("error.mismatch", "Real/imaginary stacks must have identical dimensions.") to null
            }
            if (!isPowerOfTwo(imaginary.width) || !isPowerOfTwo(imaginary.height) || !isPowerOfTwo(imaginary.stackSize)) {
                return I18n.text("error.imagPow2", "Imaginary stack must also be power-of-two sized.") to
                    Triple(nextPow2(imaginary.width), nextPow2(imaginary.height), nextPow2(imaginary.stackSize))
            }
        }
        return null
    }

    private fun isPowerOfTwo(value: Int): Boolean = value > 0 && value and (value - 1) == 0

    private fun nextPow2(value: Int): Int {
        var v = 1
        while (v < value) v = v shl 1
        return v
    }

    private fun padToPowerOfTwo(real: ImagePlus, imaginary: ImagePlus?, tw: Int, th: Int, tz: Int): Pair<ImagePlus, ImagePlus?> {
        fun padStack(src: ImagePlus, targetW: Int, targetH: Int, targetZ: Int): ImagePlus {
            val srcStack = src.stack
            val dst = ij.ImageStack(targetW, targetH)
            val srcZ = srcStack.size
            for (z in 1..targetZ) {
                val fp = ij.process.FloatProcessor(targetW, targetH)
                if (z <= srcZ) {
                    val srcProc = srcStack.getProcessor(z)
                    for (x in 0 until srcProc.width.coerceAtMost(targetW)) {
                        for (y in 0 until srcProc.height.coerceAtMost(targetH)) {
                            fp.putPixelValue(x, y, srcProc.getPixelValue(x, y).toDouble())
                        }
                    }
                }
                dst.addSlice(fp)
            }
            return ImagePlus(src.title + " [padded]", dst)
        }

        val paddedReal = padStack(real, tw, th, tz)
        val paddedImag = imaginary?.let { padStack(it, tw, th, tz) }
        return paddedReal to paddedImag
    }

    private fun showAbout() {
        IJ.showMessage(
            I18n.text("about.title", "About $PLUGIN_TITLE"),
            I18n.text(
                "about.body",
                "FFTJ (Kotlin)\nModernized 3D FFT plugin derived from the original FFTJ.\nSupports single/double precision forward/inverse transforms.",
            ),
        )
    }

    private fun isGrayscale(image: ImagePlus): Boolean {
        return image.type == ImagePlus.GRAY8 || image.type == ImagePlus.GRAY16 || image.type == ImagePlus.GRAY32
    }

    companion object {
        private const val PLUGIN_TITLE = "FFTJ — A 3D FFT implementation"
    }
}
