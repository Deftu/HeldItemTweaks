package dev.deftu.helditemtweaks.editor

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import org.polyfrost.oneconfig.api.config.v1.Property

class StoredText<T>(
    private val prop: Property<*>,
    private val decode: (String) -> T,
    private val encode: (T) -> String,
) {
    var value by mutableStateOf(decode(read()))
        private set

    private var written = read()

    private fun read(): String = prop.getAs<String?>() ?: ""

    fun commit(next: T) {
        value = next
        val encoded = encode(next)
        if (encoded != written) {
            written = encoded
            prop.setAs(encoded)
        }
    }

    internal fun poll() {
        val stored = read()
        if (stored != written) {
            written = stored
            value = decode(stored)
        }
    }
}

@Composable
fun <T> rememberStoredText(prop: Property<*>, decode: (String) -> T, encode: (T) -> String): StoredText<T> {
    val state = remember(prop) { StoredText(prop, decode, encode) }
    LaunchedEffect(state) {
        while (true) {
            delay(1000)
            state.poll()
        }
    }
    return state
}
