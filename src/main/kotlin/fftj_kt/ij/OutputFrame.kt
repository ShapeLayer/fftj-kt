package fftj_kt.ij

import fftj_kt.commons.HighFrequencyViewConfig
import fftj_kt.commons.ImageMeta
import fftj_kt.i18n.I18n
import fftj_kt.math.FFT3D
import fftj_kt.math.SpectrumCanvas
import fftj_kt.math.enums.*
import ij.IJ
import java.awt.Button
import java.awt.Checkbox
import java.awt.CheckboxGroup
import java.awt.Font
import java.awt.Frame
import java.awt.GridBagConstraints
import java.awt.GridBagLayout
import java.awt.GridLayout
import java.awt.Insets
import java.awt.Label
import java.awt.Panel
import java.awt.TextField
import java.awt.event.ActionEvent
import java.awt.event.ActionListener
import java.awt.event.ItemEvent
import java.awt.event.ItemListener
import java.awt.event.WindowAdapter
import java.awt.event.WindowEvent

class OutputFrame(
    title: String,
    private val imageMeta: ImageMeta,
    private val transformer: FFT3D<*>,
) : Frame(title) {

    private val showRealBtn: Button
    private val showImagBtn: Button
    private val showFrequencySpecBtn: Button
    private val showPhaseSpecBtn: Button
    private val showPowerSpecBtn: Button
    private val showFrequencySpecLogBtn: Button
    private val showPowerSpecLogBtn: Button

    private val originCBG: CheckboxGroup = CheckboxGroup()
    private val zeroOriginCB: Checkbox
    private val centerOriginCB: Checkbox

    private val canvasCBG: CheckboxGroup = CheckboxGroup()
    private val canvasOriginalCB: Checkbox
    private val canvasCustomCB: Checkbox
    private val customWidthField: TextField
    private val customHeightField: TextField
    private val customDepthField: TextField

    private val hfEnabledCB: Checkbox
    private val hfInnerField: TextField
    private val hfFloorField: TextField
    private val hfGammaField: TextField
    private val hfClipField: TextField
    private val hfPeakCB: Checkbox

    private val dataDims: Triple<Int, Int, Int> = transformer.dimensions()
    private val hfDefaults = HighFrequencyViewConfig()

    @Volatile
    private var fdOrigin: FourierDomainOrigin = FourierDomainOrigin.AT_CENTER

    init {
        addWindowListener(object : WindowAdapter() {
            override fun windowClosing(e: WindowEvent?) {
                isVisible = false
                dispose()
            }
        })

        val gridBag = GridBagLayout()
        val constr = GridBagConstraints().apply {
            fill = GridBagConstraints.BOTH
            anchor = GridBagConstraints.WEST
            insets = Insets(3, 3, 3, 3)
            ipadx = 2
            ipady = 2
            gridheight = 1
            gridwidth = 1
        }
        layout = gridBag

        val actionL = ShowAction()
        val originItemL = OriginItem()
        val canvasItemL = CanvasItem()

        // Source label
        constr.gridx = 0
        constr.gridy = 0
        constr.gridwidth = 2
        val srcLabel = imageMeta.imageTitleImag?.let {
            I18n.text("label.sourceImage.pair", "Source images: real=%s, imag=%s").format(imageMeta.imageTitleReal, it)
        } ?: I18n.text("label.sourceImage", "Source image: %s").format(imageMeta.imageTitleReal)
        makePlainLabel(srcLabel, constr)
        constr.gridwidth = 1

        // Column: Renderings
        val buttonPanel = Panel(GridLayout(0, 1, 0, 4))
        buttonPanel.background = background
        showRealBtn = createButtonComponent(I18n.text("btn.showReal", "Show %s").format(ComplexValueType.REAL_PART.displayName), actionL)
        showImagBtn = createButtonComponent(I18n.text("btn.showImag", "Show %s").format(ComplexValueType.IMAG_PART.displayName), actionL)
        showFrequencySpecBtn = createButtonComponent(I18n.text("btn.showFreq", "Show %s").format(ComplexValueType.FREQUENCY_SPECTRUM.displayName), actionL)
        showFrequencySpecLogBtn = createButtonComponent(I18n.text("btn.showFreqLog", "Show %s").format(ComplexValueType.FREQUENCY_SPECTRUM_LOG.displayName), actionL)
        showPhaseSpecBtn = createButtonComponent(I18n.text("btn.showPhase", "Show %s").format(ComplexValueType.PHASE_SPECTRUM.displayName), actionL)
        showPowerSpecBtn = createButtonComponent(I18n.text("btn.showPower", "Show %s").format(ComplexValueType.POWER_SPECTRUM.displayName), actionL)
        showPowerSpecLogBtn = createButtonComponent(I18n.text("btn.showPowerLog", "Show %s").format(ComplexValueType.POWER_SPECTRUM_LOG.displayName), actionL)
        buttonPanel.add(showRealBtn)
        buttonPanel.add(showImagBtn)
        buttonPanel.add(showFrequencySpecBtn)
        buttonPanel.add(showFrequencySpecLogBtn)
        buttonPanel.add(showPhaseSpecBtn)
        buttonPanel.add(showPowerSpecBtn)
        buttonPanel.add(showPowerSpecLogBtn)
        constr.gridx = 0
        constr.gridy = 1
        constr.weightx = 0.0
        constr.fill = GridBagConstraints.BOTH
        add(buttonPanel, constr)

        // Column: Origin & Canvas
        val originPanel = Panel(GridLayout(0, 1, 0, 4))
        originPanel.background = background
        val originTitle = createBoldLabelComponent(I18n.text("label.origin", "Fourier Domain Origin"))
        originPanel.add(originTitle)
        zeroOriginCB = createCheckboxComponent(FourierDomainOrigin.AT_ZERO.displayName, originCBG, originItemL)
        centerOriginCB = createCheckboxComponent(FourierDomainOrigin.AT_CENTER.displayName, originCBG, originItemL)
        originPanel.add(zeroOriginCB)
        originPanel.add(centerOriginCB)

        val canvasPanel = Panel(GridLayout(0, 1, 0, 4))
        canvasPanel.background = background
        canvasPanel.add(createBoldLabelComponent(I18n.text("label.canvas", "Visualization size")))
        canvasOriginalCB = createCheckboxComponent(I18n.text("canvas.original", "Use original size"), canvasCBG, canvasItemL)
        canvasCustomCB = createCheckboxComponent(I18n.text("canvas.custom", "Custom size"), canvasCBG, canvasItemL)
        canvasPanel.add(canvasOriginalCB)
        canvasPanel.add(canvasCustomCB)
        customWidthField = createTextFieldComponent(dataDims.first.toString())
        customHeightField = createTextFieldComponent(dataDims.second.toString())
        customDepthField = createTextFieldComponent(dataDims.third.toString())
        canvasPanel.add(createLabeledFieldPanel(I18n.text("canvas.custom.w", "Width"), customWidthField))
        canvasPanel.add(createLabeledFieldPanel(I18n.text("canvas.custom.h", "Height"), customHeightField))
        canvasPanel.add(createLabeledFieldPanel(I18n.text("canvas.custom.d", "Depth"), customDepthField))

        val canvasColumn = Panel(GridBagLayout())
        canvasColumn.background = background
        val colConstr = GridBagConstraints().apply {
            gridx = 0
            gridy = 0
            weightx = 1.0
            weighty = 0.0
            fill = GridBagConstraints.HORIZONTAL
            anchor = GridBagConstraints.NORTH
            insets = Insets(0, 0, 0, 0)
        }
        canvasColumn.add(originPanel, colConstr)
        
        colConstr.gridy = 1
        colConstr.insets = Insets(10, 0, 0, 0)
        canvasColumn.add(canvasPanel, colConstr)

        colConstr.gridy = 2
        colConstr.weighty = 1.0
        canvasColumn.add(Panel(), colConstr)

        constr.gridx = 1
        constr.gridy = 1
        constr.weightx = 0.0
        constr.fill = GridBagConstraints.BOTH
        add(canvasColumn, constr)

        // Column: High Frequency
        constr.gridx = 2
        constr.gridy = 1
        constr.gridwidth = 1
        constr.weightx = 1.0
        
        val hfColumnPanel = Panel(GridBagLayout())
        hfColumnPanel.background = background
        
        val hfConstr = GridBagConstraints().apply {
            gridx = 0
            gridy = 0
            weightx = 1.0
            weighty = 0.0
            fill = GridBagConstraints.HORIZONTAL
            anchor = GridBagConstraints.NORTH
            insets = Insets(0, 0, 4, 0)
        }

        hfColumnPanel.add(createBoldLabelComponent(I18n.text("hf.section", "High-frequency emphasis")), hfConstr)
        
        val detailLines = wrapDescription(
            I18n.text(
                "hf.detail",
                "Enhance the visualization by suppressing central low-frequency components and optionally showing peaks on a log scale so small features stay visible.",
            ),
            40,
        ).split('\n').filter { it.isNotBlank() }
        val detailPanel = Panel(GridLayout(detailLines.size.coerceAtLeast(1), 1, 0, 0))
        detailPanel.background = background
        for (line in detailLines) {
            val label = Label(line)
            label.font = Font("Dialog", Font.PLAIN, 12)
            label.background = background
            label.isFocusable = false
            detailPanel.add(label)
        }
        
        hfConstr.gridy++
        hfColumnPanel.add(detailPanel, hfConstr)
        
        hfConstr.gridy++

        hfEnabledCB = createStandaloneCheckboxComponent(I18n.text("hf.enableLowFreqSuppress", "Suppress low-frequency contributions"))
        hfConstr.gridy++
        hfColumnPanel.add(hfEnabledCB, hfConstr)
        
        hfPeakCB = createStandaloneCheckboxComponent(I18n.text("hf.peakLogScale", "Log-scale peak contributions"))
        hfConstr.gridy++
        hfColumnPanel.add(hfPeakCB, hfConstr)

        hfConstr.gridy++
        
        hfInnerField = createTextFieldComponent(hfDefaults.suppressionRadiusFraction.toString())
        hfFloorField = createTextFieldComponent(hfDefaults.suppressionFloor.toString())
        hfGammaField = createTextFieldComponent(hfDefaults.gamma.toString())
        hfClipField = createTextFieldComponent(hfDefaults.clipPercentile.toString())
        
        hfConstr.gridy++
        hfColumnPanel.add(createLabeledFieldPanel(I18n.text("hf.inner", "Inner radius fraction"), hfInnerField), hfConstr)
        hfConstr.gridy++
        hfColumnPanel.add(createLabeledFieldPanel(I18n.text("hf.floor", "Minimum gain inside suppressed region"), hfFloorField), hfConstr)
        hfConstr.gridy++
        hfColumnPanel.add(createLabeledFieldPanel(I18n.text("hf.gamma", "Gamma"), hfGammaField), hfConstr)
        hfConstr.gridy++
        hfColumnPanel.add(createLabeledFieldPanel(I18n.text("hf.clip", "Clip percentile"), hfClipField), hfConstr)
        
        hfConstr.gridy++
        hfConstr.weighty = 1.0
        hfColumnPanel.add(Panel(), hfConstr)

        val prevFill = constr.fill
        constr.fill = GridBagConstraints.BOTH
        constr.weighty = 1.0
        add(hfColumnPanel, constr)
        constr.fill = prevFill
        constr.weightx = 0.0
        constr.weighty = 0.0

        fdOrigin = FourierDomainOrigin.AT_CENTER
        originCBG.selectedCheckbox = centerOriginCB
        canvasCBG.selectedCheckbox = canvasOriginalCB
        hfEnabledCB.state = hfDefaults.enableSuppressLowFrequency
        hfPeakCB.state = hfDefaults.peakPixelLogScale

        updateCustomFieldsEnabled()
        updateHighFreqFieldsEnabled()

        pack()
        setLocation(100, 100)
        isVisible = true
    }

    private fun makePlainLabel(text: String, constr: GridBagConstraints): Label {
        val label = Label(text)
        add(label, constr)
        return label
    }

    private fun makeTextField(initial: String, constr: GridBagConstraints): TextField {
        val tf = TextField(initial, 8)
        add(tf, constr)
        return tf
    }

    private fun createBoldLabelComponent(text: String): Label {
        val label = Label(text)
        label.font = Font("BoldLabelFont", Font.BOLD, 12)
        return label
    }


    private fun createPlainLabelComponent(text: String): Label {
        return Label(text)
    }

    private fun createStandaloneCheckboxComponent(label: String): Checkbox {
        val cb = Checkbox(label, null, false)
        cb.addItemListener(object : ItemListener {
            override fun itemStateChanged(e: ItemEvent?) {
                updateHighFreqFieldsEnabled()
                repaint()
            }
        })
        return cb
    }

    private fun createCheckboxComponent(label: String, group: CheckboxGroup?, listener: ItemListener?): Checkbox {
        val cb = Checkbox(label, group, false)
        listener?.let { cb.addItemListener(it) }
        return cb
    }

    private fun createButtonComponent(label: String, listener: ActionListener): Button {
        val button = Button(label)
        button.addActionListener(listener)
        return button
    }

    private fun createTextFieldComponent(initial: String): TextField {
        return TextField(initial, 8)
    }

    private fun createLabeledFieldPanel(labelText: String, field: TextField): Panel {
        val row = Panel(GridLayout(1, 2, 5, 0))
        row.add(createPlainLabelComponent(labelText))
        row.add(field)
        row.background = background
        return row
    }

    private fun wrapDescription(text: String, maxLineLength: Int): String {
        if (maxLineLength <= 0 || text.length <= maxLineLength) return text
        val words = text.trim().split(' ')
        val builder = StringBuilder()
        var lineLen = 0
        for (rawWord in words) {
            if (rawWord.isEmpty()) continue
            val word = rawWord.trim()
            if (word.isEmpty()) continue
            val willFit = if (lineLen == 0) word.length <= maxLineLength else lineLen + 1 + word.length <= maxLineLength
            if (!willFit && lineLen > 0) {
                builder.append('\n')
                lineLen = 0
            } else if (lineLen > 0) {
                builder.append(' ')
                lineLen += 1
            }
            builder.append(word)
            lineLen += word.length
        }
        return builder.toString()
    }

    private inner class ShowAction : ActionListener {
        override fun actionPerformed(e: ActionEvent?) {
            val source = e?.source as? Button ?: return
            try {
                toggleEnabled(false)
                val canvas = currentCanvasSelection()
                val hfConfig = currentHighFrequencyConfig()
                when (source) {
                    showRealBtn -> transformer.toImagePlus(ComplexValueType.REAL_PART, fdOrigin, canvas, hfConfig).show()
                    showImagBtn -> transformer.toImagePlus(ComplexValueType.IMAG_PART, fdOrigin, canvas, hfConfig).show()
                    showFrequencySpecBtn -> transformer.toImagePlus(ComplexValueType.FREQUENCY_SPECTRUM, fdOrigin, canvas, hfConfig).show()
                    showFrequencySpecLogBtn -> transformer.toImagePlus(ComplexValueType.FREQUENCY_SPECTRUM_LOG, fdOrigin, canvas, hfConfig).show()
                    showPhaseSpecBtn -> transformer.toImagePlus(ComplexValueType.PHASE_SPECTRUM, fdOrigin, canvas, hfConfig).show()
                    showPowerSpecBtn -> transformer.toImagePlus(ComplexValueType.POWER_SPECTRUM, fdOrigin, canvas, hfConfig).show()
                    showPowerSpecLogBtn -> transformer.toImagePlus(ComplexValueType.POWER_SPECTRUM_LOG, fdOrigin, canvas, hfConfig).show()
                }
            } catch (oom: OutOfMemoryError) {
                IJ.error(I18n.text("error.oom", "Out of memory. Increase JVM heap (e.g., -Xmx512m) and retry."))
            } catch (t: Throwable) {
                IJ.error("FFTJ_KT", I18n.text("error.uncaught", "Uncaught error: %s").format(t.message))
                t.printStackTrace()
            } finally {
                toggleEnabled(true)
            }
        }
    }

    private inner class OriginItem : ItemListener {
        override fun itemStateChanged(e: ItemEvent?) {
            val src = e?.itemSelectable as? Checkbox ?: return
            val cbg = src.checkboxGroup ?: return
            if (cbg == originCBG) {
                fdOrigin = if (cbg.selectedCheckbox == zeroOriginCB) FourierDomainOrigin.AT_ZERO else FourierDomainOrigin.AT_CENTER
            }
            if (cbg == canvasCBG) {
                updateCustomFieldsEnabled()
            }
            repaint()
        }
    }

    private inner class CanvasItem : ItemListener {
        override fun itemStateChanged(e: ItemEvent?) {
            val src = e?.itemSelectable as? Checkbox ?: return
            val cbg = src.checkboxGroup ?: return
            if (cbg == canvasCBG && src.state) {
                updateCustomFieldsEnabled()
            }
        }
    }

    override fun getInsets(): Insets {
        val base = super.getInsets()
        return Insets(base.top + 10, base.left + 10, base.bottom + 10, base.right + 10)
    }

    private fun toggleEnabled(enabled: Boolean) {
        showRealBtn.isEnabled = enabled
        showImagBtn.isEnabled = enabled
        showFrequencySpecBtn.isEnabled = enabled
        showFrequencySpecLogBtn.isEnabled = enabled
        showPhaseSpecBtn.isEnabled = enabled
        showPowerSpecBtn.isEnabled = enabled
        showPowerSpecLogBtn.isEnabled = enabled
        zeroOriginCB.isEnabled = enabled
        centerOriginCB.isEnabled = enabled
        canvasOriginalCB.isEnabled = enabled
        canvasCustomCB.isEnabled = enabled
        customWidthField.isEnabled = enabled && canvasCBG.selectedCheckbox == canvasCustomCB
        customHeightField.isEnabled = enabled && canvasCBG.selectedCheckbox == canvasCustomCB
        customDepthField.isEnabled = enabled && canvasCBG.selectedCheckbox == canvasCustomCB
        hfEnabledCB.isEnabled = enabled
        hfPeakCB.isEnabled = enabled
        val hfFieldsEnabled = enabled && hfEnabledCB.state
        hfInnerField.isEnabled = hfFieldsEnabled
        hfFloorField.isEnabled = hfFieldsEnabled
        hfGammaField.isEnabled = hfFieldsEnabled
        hfClipField.isEnabled = hfFieldsEnabled
    }

    private fun updateCustomFieldsEnabled() {
        val enableCustom = canvasCBG.selectedCheckbox == canvasCustomCB
        customWidthField.isEnabled = enableCustom
        customHeightField.isEnabled = enableCustom
        customDepthField.isEnabled = enableCustom
    }

    private fun updateHighFreqFieldsEnabled() {
        val enableHF = hfEnabledCB.state
        hfInnerField.isEnabled = enableHF
        hfFloorField.isEnabled = enableHF
        hfGammaField.isEnabled = enableHF
        hfClipField.isEnabled = enableHF
        hfPeakCB.isEnabled = true
    }

    private fun currentCanvasSelection(): SpectrumCanvas {
        return when (canvasCBG.selectedCheckbox) {
            canvasCustomCB -> {
                val w = customWidthField.text.toIntOrNull()
                val h = customHeightField.text.toIntOrNull()
                val d = customDepthField.text.toIntOrNull()
                if (w == null || h == null || d == null || w <= 0 || h <= 0 || d <= 0) {
                    IJ.error(I18n.text("error.canvas.invalid", "Custom size is invalid. Enter positive integers."))
                    SpectrumCanvas.Original
                } else {
                    SpectrumCanvas.Custom(w, h, d)
                }
            }
            else -> SpectrumCanvas.Original
        }
    }

    private fun currentHighFrequencyConfig(): HighFrequencyViewConfig {
        val enableHF = hfEnabledCB.state
        val peakLog = hfPeakCB.state
        if (!enableHF) return HighFrequencyViewConfig(enableSuppressLowFrequency = false, peakPixelLogScale = peakLog)

        val inner = hfInnerField.text.toDoubleOrNull()?.coerceIn(0.0, 0.95) ?: hfDefaults.suppressionRadiusFraction
        val floor = hfFloorField.text.toDoubleOrNull()?.coerceIn(0.0, 1.0) ?: hfDefaults.suppressionFloor
        val gamma = hfGammaField.text.toDoubleOrNull()?.coerceAtLeast(0.1) ?: hfDefaults.gamma
        val clip = hfClipField.text.toDoubleOrNull()?.coerceIn(0.0, 1.0) ?: hfDefaults.clipPercentile
        return HighFrequencyViewConfig(
            enableSuppressLowFrequency = true,
            suppressionRadiusFraction = inner,
            suppressionFloor = floor,
            gamma = gamma,
            clipPercentile = clip,
            peakPixelLogScale = peakLog,
        )
    }
}
