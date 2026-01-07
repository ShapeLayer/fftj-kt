package fftj_kt.math

import fftj_kt.commons.HighFrequencyViewConfig
import fftj_kt.i18n.I18n
import fftj_kt.ij.displayName
import fftj_kt.math.enums.*
import ij.ImagePlus
import ij.ImageStack
import ij.process.FloatProcessor
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

abstract class FFT3D<T : Number>(
    private val ops: RealOps<T>,
    val precision: ComplexPrecision,
) {
    protected abstract fun newComplex(re: Double = 0.0, im: Double = 0.0): Complex<T>
    protected abstract fun newInstance(): FFT3D<T>

    private var data: Array<Array<Array<Complex<T>>>>? = null
    private var dataDimX: Int = 0
    private var dataDimY: Int = 0
    private var dataDimZ: Int = 0

    val changes = ChangeNotifier<FFT3D<T>>()

    fun setData(real: ImageStack, imaginary: ImageStack? = null) {
        require(imaginary == null || (real.width == imaginary.width && real.height == imaginary.height && real.size == imaginary.size)) {
            "Source stacks with real and imaginary part must share identical dimensions."
        }

        dataDimX = real.width
        dataDimY = real.height
        dataDimZ = real.size

        val target = Array(dataDimX) { Array(dataDimY) { Array(dataDimZ) { newComplex() } } }

        for (z in 0 until dataDimZ) {
            val realProcessor = real.getProcessor(z + 1)
            val imagProcessor = imaginary?.getProcessor(z + 1)
            for (x in 0 until dataDimX) {
                for (y in 0 until dataDimY) {
                    val re = realProcessor.getPixelValue(x, y).toDouble()
                    val im = imagProcessor?.getPixelValue(x, y)?.toDouble() ?: 0.0
                    target[x][y][z].set(re, im)
                }
            }
        }

        data = target
        notifyChange()
    }

    fun setData(source: Array<Array<Array<Complex<T>>>>) {
        require(source.isNotEmpty()) { "'source' cannot be empty." }
        dataDimX = source.size
        dataDimY = source.first().size
        dataDimZ = source.first().first().size
        data = source
        notifyChange()
    }

    fun getData(): Array<Array<Array<Complex<T>>>>? = data

    fun dimensions(): Triple<Int, Int, Int> {
        ensureData()
        return Triple(dataDimX, dataDimY, dataDimZ)
    }

    fun deepCopy(): FFT3D<T> {
        val src = ensureData()
        val clone = newInstance()
        val copied = Array(dataDimX) { x ->
            Array(dataDimY) { y ->
                Array(dataDimZ) { z -> newComplex(src[x][y][z].real(), src[x][y][z].imag()) }
            }
        }
        clone.dataDimX = dataDimX
        clone.dataDimY = dataDimY
        clone.dataDimZ = dataDimZ
        clone.data = copied
        clone.notifyChange()
        return clone
    }

    fun isOfEqualSize(other: FFT3D<*>): Boolean {
        if (data == null) return other.getData() == null
        return dataDimX == other.dataDimX && dataDimY == other.dataDimY && dataDimZ == other.dataDimZ
    }

    fun fft(direction: Direction = Direction.FORWARD) {
        ensureData()
        fft3D(direction)
    }

    fun ifft() {
        fft(Direction.INVERSE)
    }

    fun rearrangeData() {
        val current = ensureData()

        val halfDimX = (dataDimX / 2.0).roundToInt()
        val halfDimY = (dataDimY / 2.0).roundToInt()
        val halfDimZ = (dataDimZ / 2.0).roundToInt()

        val buffer = arrayOfNulls<Complex<T>>(maxOf(dataDimX / 2, dataDimY / 2, dataDimZ / 2))

        for (y in 0 until dataDimY) {
            for (z in 0 until dataDimZ) {
                for (x in 0 until dataDimX / 2) buffer[x] = current[x][y][z]
                for (x in 0 until halfDimX) current[x][y][z] = current[x + dataDimX / 2][y][z]
                for (x in halfDimX until dataDimX) current[x][y][z] = buffer[x - halfDimX]!!
            }
        }

        for (x in 0 until dataDimX) {
            for (z in 0 until dataDimZ) {
                for (y in 0 until dataDimY / 2) buffer[y] = current[x][y][z]
                for (y in 0 until halfDimY) current[x][y][z] = current[x][y + dataDimY / 2][z]
                for (y in halfDimY until dataDimY) current[x][y][z] = buffer[y - halfDimY]!!
            }
        }

        for (x in 0 until dataDimX) {
            for (y in 0 until dataDimY) {
                for (z in 0 until dataDimZ / 2) buffer[z] = current[x][y][z]
                for (z in 0 until halfDimZ) current[x][y][z] = current[x][y][z + dataDimZ / 2]
                for (z in halfDimZ until dataDimZ) current[x][y][z] = buffer[z - halfDimZ]!!
            }
        }

        notifyChange()
    }

    fun getRearrangedDataReferences(): Array<Array<Array<Complex<T>>>> {
        val current = ensureData()

        val halfDimX = (dataDimX / 2.0).roundToInt()
        val halfDimY = (dataDimY / 2.0).roundToInt()
        val halfDimZ = (dataDimZ / 2.0).roundToInt()

        val rearranged = Array(dataDimX) { Array(dataDimY) { arrayOfNulls<Complex<T>>(dataDimZ) } }

        for (x in 0 until halfDimX) {
            for (y in 0 until halfDimY) {
                for (z in 0 until halfDimZ) {
                    rearranged[x][y][z] = current[x + dataDimX / 2][y + dataDimY / 2][z + dataDimZ / 2]
                }
            }
        }

        for (x in halfDimX until dataDimX) {
            for (y in 0 until halfDimY) {
                for (z in 0 until halfDimZ) {
                    rearranged[x][y][z] = current[x - halfDimX][y + dataDimY / 2][z + dataDimZ / 2]
                }
            }
        }

        for (x in 0 until halfDimX) {
            for (y in halfDimY until dataDimY) {
                for (z in 0 until halfDimZ) {
                    rearranged[x][y][z] = current[x + dataDimX / 2][y - halfDimY][z + dataDimZ / 2]
                }
            }
        }

        for (x in halfDimX until dataDimX) {
            for (y in halfDimY until dataDimY) {
                for (z in 0 until halfDimZ) {
                    rearranged[x][y][z] = current[x - halfDimX][y - halfDimY][z + dataDimZ / 2]
                }
            }
        }

        for (x in 0 until halfDimX) {
            for (y in 0 until halfDimY) {
                for (z in halfDimZ until dataDimZ) {
                    rearranged[x][y][z] = current[x + dataDimX / 2][y + dataDimY / 2][z - halfDimZ]
                }
            }
        }

        for (x in halfDimX until dataDimX) {
            for (y in 0 until halfDimY) {
                for (z in halfDimZ until dataDimZ) {
                    rearranged[x][y][z] = current[x - halfDimX][y + dataDimY / 2][z - halfDimZ]
                }
            }
        }

        for (x in 0 until halfDimX) {
            for (y in halfDimY until dataDimY) {
                for (z in halfDimZ until dataDimZ) {
                    rearranged[x][y][z] = current[x + dataDimX / 2][y - halfDimY][z - halfDimZ]
                }
            }
        }

        for (x in halfDimX until dataDimX) {
            for (y in halfDimY until dataDimY) {
                for (z in halfDimZ until dataDimZ) {
                    rearranged[x][y][z] = current[x - halfDimX][y - halfDimY][z - halfDimZ]
                }
            }
        }

        @Suppress("UNCHECKED_CAST")
        return rearranged as Array<Array<Array<Complex<T>>>>
    }

    fun toImagePlus(
        type: ComplexValueType,
        fdOrigin: FourierDomainOrigin = FourierDomainOrigin.AT_ZERO,
        canvas: SpectrumCanvas = SpectrumCanvas.Original,
        hfConfig: HighFrequencyViewConfig = HighFrequencyViewConfig(),
    ): ImagePlus {
        val source = if (fdOrigin == FourierDomainOrigin.AT_CENTER) getRearrangedDataReferences() else ensureData()

        val (targetX, targetY, targetZ) = when (canvas) {
            SpectrumCanvas.Original -> Triple(dataDimX, dataDimY, dataDimZ)
            SpectrumCanvas.AutoGrow -> autoGrowDims(source, type)
            is SpectrumCanvas.Custom -> Triple(
                maxOf(dataDimX, canvas.width),
                maxOf(dataDimY, canvas.height),
                maxOf(dataDimZ, canvas.depth),
            )
        }

        val offsetX = (targetX - dataDimX) / 2
        val offsetY = (targetY - dataDimY) / 2
        val offsetZ = (targetZ - dataDimZ) / 2
        val lowFreqOrigin = when (fdOrigin) {
            FourierDomainOrigin.AT_CENTER -> Triple(targetX / 2.0, targetY / 2.0, targetZ / 2.0)
            FourierDomainOrigin.AT_ZERO -> Triple(offsetX.toDouble(), offsetY.toDouble(), offsetZ.toDouble())
        }

        fun maxDiff(origin: Double, maxExclusive: Int): Double =
            max(origin, (maxExclusive - 1) - origin)

        val maxRadius = sqrt(
            maxDiff(lowFreqOrigin.first, targetX).pow(2) +
                maxDiff(lowFreqOrigin.second, targetY).pow(2) +
                maxDiff(lowFreqOrigin.third, targetZ).pow(2),
        ).coerceAtLeast(1e-9)

        fun radialWeight(px: Int, py: Int, pz: Int): Double {
            if (!hfConfig.enableSuppressLowFrequency) return 1.0
            val dx = px - lowFreqOrigin.first
            val dy = py - lowFreqOrigin.second
            val dz = pz - lowFreqOrigin.third
            val dNorm = sqrt(dx * dx + dy * dy + dz * dz) / maxRadius
            val inner = hfConfig.suppressionRadiusFraction.coerceIn(0.0, 0.95)
            val t = ((dNorm - inner) / (1.0 - inner)).coerceIn(0.0, 1.0)
            val floor = hfConfig.suppressionFloor.coerceIn(0.0, 1.0)
            val eased = t.pow(hfConfig.gamma)
            return (floor + (1.0 - floor) * eased).coerceIn(0.0, 1.0)
        }

        val stack = ImageStack(targetX, targetY)

        for (z in 0 until targetZ) {
            val slice = FloatProcessor(targetX, targetY)
            val srcZ = z - offsetZ
            if (srcZ !in 0 until dataDimZ) {
                stack.addSlice(null, slice)
                continue
            }

            val temp = DoubleArray(dataDimX * dataDimY)
            var validCount = 0

            for (y in 0 until dataDimY) {
                val targetPy = y + offsetY
                if (targetPy !in 0 until targetY) continue
                for (x in 0 until dataDimX) {
                    val targetPx = x + offsetX
                    if (targetPx !in 0 until targetX) continue

                    val rawValue = source[x][y][srcZ].value(type)
                    val magnitude = kotlin.math.abs(rawValue)

                    if (magnitude == 0.0) {
                        temp[validCount++] = 0.0
                        continue
                    }

                    val logScaled = if (hfConfig.peakPixelLogScale) kotlin.math.ln(1.0 + magnitude) else magnitude
                    val weight = radialWeight(targetPx, targetPy, z)
                    val emphasized = (logScaled * weight).coerceAtLeast(0.0)

                    temp[validCount++] = emphasized
                }
            }

            if (validCount == 0) {
                stack.addSlice(null, slice)
                continue
            }

            val sorted = temp.copyOf(validCount).also { it.sort() }
            val percentileIndex = if (hfConfig.enableSuppressLowFrequency) {
                (hfConfig.clipPercentile * (validCount - 1)).roundToInt().coerceIn(0, validCount - 1)
            } else {
                validCount - 1
            }
            val clipValue = sorted[percentileIndex].coerceAtLeast(1e-9)
            val scale = 255.0 / clipValue

            var readIndex = 0
            for (y in 0 until dataDimY) {
                val targetPy = y + offsetY
                if (targetPy !in 0 until targetY) continue
                for (x in 0 until dataDimX) {
                    val targetPx = x + offsetX
                    if (targetPx !in 0 until targetX) continue
                    val scaled = (temp[readIndex] * scale).coerceIn(0.0, 255.0)
                    slice.putPixelValue(targetPx, targetPy, scaled)
                    readIndex++
                }
            }

            stack.addSlice(null, slice)
        }

        val titleTemplate = I18n.text("title.output", "%s With Origin %s (%s)")
        val title = titleTemplate.format(type.displayName, fdOrigin.displayName, precision.displayName)
        return ImagePlus(title, stack).apply { changes = true }
    }

    private fun fft3D(direction: Direction) {
        val current = ensureData()
        val nx = current.size
        val ny = current[0].size
        val nz = current[0][0].size

        val nxPowerOf2 = isPowerOfTwo(nx)
        val nyPowerOf2 = isPowerOfTwo(ny)
        val nzPowerOf2 = isPowerOfTwo(nz)

        val referenceBuffer = newComplex()
        val objectBuffer = Array(maxOf(nx, ny, nz)) { newComplex() }
        val temporarySource = Array(maxOf(nx, ny, nz)) { newComplex() }

        for (z in 0 until nz) {
            for (y in 0 until ny) {
                for (x in 0 until nx) temporarySource[x] = current[x][y][z]

                if (nxPowerOf2) {
                    fft1D(direction, temporarySource, nx, referenceBuffer)
                } else {
                    dft1D(direction, temporarySource, nx, objectBuffer)
                }

                for (x in 0 until nx) current[x][y][z] = temporarySource[x]
            }
        }

        for (z in 0 until nz) {
            for (x in 0 until nx) {
                for (y in 0 until ny) temporarySource[y] = current[x][y][z]

                if (nyPowerOf2) {
                    fft1D(direction, temporarySource, ny, referenceBuffer)
                } else {
                    dft1D(direction, temporarySource, ny, objectBuffer)
                }

                for (y in 0 until ny) current[x][y][z] = temporarySource[y]
            }
        }

        for (y in 0 until ny) {
            for (x in 0 until nx) {
                if (nzPowerOf2) {
                    fft1D(direction, current[x][y], nz, referenceBuffer)
                } else {
                    dft1D(direction, current[x][y], nz, objectBuffer)
                }
            }
        }

        notifyChange()
    }

    private fun isPowerOfTwo(value: Int): Boolean = value > 0 && value and (value - 1) == 0

    private fun calculateLog2(length: Int): Int {
        require(isPowerOfTwo(length)) { "Argument 'length' is zero or not a power of 2." }
        var log = 0
        var i = length
        while (i > 1) {
            i = i shr 1
            log++
        }
        return log
    }

    private fun fft1D(direction: Direction, source: Array<Complex<T>>, sourceLength: Int, buffer: Complex<T>) {
        val lengthLog2 = calculateLog2(sourceLength)

        var i2 = sourceLength shr 1
        var j = 0
        for (i in 0 until sourceLength - 1) {
            if (i < j) {
                val temp = source[i]
                source[i] = source[j]
                source[j] = temp
            }
            var k = i2
            while (k <= j) {
                j -= k
                k = k shr 1
            }
            j += k
        }

        var c1 = -1.0
        var c2 = 0.0
        var l2 = 1
        for (l in 0 until lengthLog2) {
            val l1 = l2
            l2 = l2 shl 1
            var u1 = 1.0
            var u2 = 0.0
            for (jIndex in 0 until l1) {
                var i = jIndex
                while (i < sourceLength) {
                    val i1 = i + l1
                    buffer.set(
                        u1 * source[i1].real() - u2 * source[i1].imag(),
                        u1 * source[i1].imag() + u2 * source[i1].real(),
                    )
                    source[i1].set(
                        source[i].real() - buffer.real(),
                        source[i].imag() - buffer.imag(),
                    )
                    source[i].add(buffer)
                    i += l2
                }
                val z = u1 * c1 - u2 * c2
                u2 = u1 * c2 + u2 * c1
                u1 = z
            }
            c2 = sqrt((1 - c1) / 2.0)
            if (direction == Direction.FORWARD) c2 = -c2
            c1 = sqrt((1 + c1) / 2.0)
        }

        if (direction == Direction.FORWARD) {
            for (i in 0 until sourceLength) source[i].divide(sourceLength.toDouble())
        }
    }

    private fun dft1D(direction: Direction, source: Array<Complex<T>>, sourceLength: Int, buffer: Array<Complex<T>>) {
        for (i in 0 until sourceLength) {
            buffer[i].set(0.0, 0.0)
            var arg = -2.0 * PI * i / sourceLength
            if (direction == Direction.INVERSE) arg = -arg
            for (k in 0 until sourceLength) {
                val cosArg = kotlin.math.cos(k * arg)
                val sinArg = kotlin.math.sin(k * arg)
                buffer[i].add(
                    source[k].real() * cosArg - source[k].imag() * sinArg,
                    source[k].real() * sinArg + source[k].imag() * cosArg,
                )
            }
        }

        if (direction == Direction.FORWARD) {
            for (i in 0 until sourceLength) buffer[i].divide(sourceLength.toDouble())
        }

        for (i in 0 until sourceLength) source[i].set(buffer[i])
    }

    private fun notifyChange() {
        changes.notify(this)
    }

    private fun ensureData(): Array<Array<Array<Complex<T>>>> {
        return data ?: error("Data to process must be set first. Use setData().")
    }

    private fun autoGrowDims(source: Array<Array<Array<Complex<T>>>>, type: ComplexValueType): Triple<Int, Int, Int> {
        var globalMax = Double.NEGATIVE_INFINITY
        var edgeMax = Double.NEGATIVE_INFINITY
        var edgeX = 0
        var edgeY = 0
        var edgeZ = 0

        for (x in source.indices) {
            for (y in source[x].indices) {
                for (z in source[x][y].indices) {
                    val value = source[x][y][z].value(type)
                    if (value > globalMax) {
                        globalMax = value
                    }
                    val isEdge = x == 0 || y == 0 || z == 0 || x == dataDimX - 1 || y == dataDimY - 1 || z == dataDimZ - 1
                    if (isEdge && value > edgeMax) {
                        edgeMax = value
                        edgeX = x
                        edgeY = y
                        edgeZ = z
                    }
                }
            }
        }

        fun growIfEdge(dim: Int, index: Int): Int {
            if (dim <= 1) return dim
            val onEdge = index == 0 || index == dim - 1
            return if (onEdge) dim * 2 else dim
        }

        // Only grow when edge energy is meaningful relative to the DC/center energy.
        val shouldGrow = edgeMax > 0 && globalMax > 0 && edgeMax >= globalMax * 0.05

        return if (shouldGrow) {
            Triple(
                growIfEdge(dataDimX, edgeX),
                growIfEdge(dataDimY, edgeY),
                growIfEdge(dataDimZ, edgeZ),
            )
        } else {
            Triple(dataDimX, dataDimY, dataDimZ)
        }
    }

    private fun Complex<T>.real(): Double = ops.toDouble(re)
    private fun Complex<T>.imag(): Double = ops.toDouble(im)

    enum class Direction { FORWARD, INVERSE }
}
