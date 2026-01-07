package fftj_kt.math

import java.util.concurrent.CopyOnWriteArrayList

class ChangeNotifier<T> {
    private val listeners = CopyOnWriteArrayList<(T) -> Unit>()

    fun subscribe(listener: (T) -> Unit): () -> Unit {
        listeners += listener
        return { listeners.remove(listener) }
    }

    fun notify(value: T) {
        listeners.forEach { it(value) }
    }
}
