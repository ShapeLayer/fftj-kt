package fftj_kt.i18n

import java.util.*

object I18n {
    private const val BUNDLE = "fftj_kt.messages"

    private val bundle: ResourceBundle? by lazy {
        try {
            ResourceBundle.getBundle(BUNDLE, Locale.getDefault())
        } catch (_: MissingResourceException) {
            null
        }
    }

    fun text(key: String, fallback: String): String {
        return try {
            bundle?.getString(key) ?: fallback
        } catch (_: MissingResourceException) {
            fallback
        }
    }
}
