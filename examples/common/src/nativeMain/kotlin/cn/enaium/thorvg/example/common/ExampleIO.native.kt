/*
 * Copyright (c) 2026 Enaium
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

@file:OptIn(kotlinx.cinterop.ExperimentalForeignApi::class)

package cn.enaium.thorvg.example.common

import kotlinx.cinterop.*
import platform.posix.SEEK_END
import platform.posix.SEEK_SET
import platform.posix.fclose
import platform.posix.fopen
import platform.posix.fread
import platform.posix.fseek
import platform.posix.ftell
import platform.posix.fwrite

actual fun environmentVariable(name: String): String? =
    platform.posix.getenv(name)?.toKString()

actual fun readBytes(path: String): ByteArray? {
    val file = fopen(path, "rb") ?: return null
    try {
        if (fseek(file, 0, SEEK_END) != 0) return null
        val size = ftell(file).toLong()
        if (size < 0 || size > Int.MAX_VALUE) return null
        if (fseek(file, 0, SEEK_SET) != 0) return null
        if (size == 0L) return ByteArray(0)
        val buffer = nativeHeap.allocArray<ByteVar>(size.toInt())
        try {
            val read = fread(buffer, 1u, size.toULong(), file)
            if (read != size.toULong()) return null
            return ByteArray(size.toInt()) { buffer[it] }
        } finally {
            nativeHeap.free(buffer)
        }
    } finally {
        fclose(file)
    }
}

actual fun writeBytes(path: String, bytes: ByteArray) {
    val file = fopen(path, "wb") ?: error("Unable to open $path for writing")
    try {
        if (bytes.isNotEmpty()) {
            bytes.usePinned { pinned ->
                val written = fwrite(pinned.addressOf(0), 1u, bytes.size.toULong(), file)
                check(written == bytes.size.toULong()) { "short write to $path" }
            }
        }
    } finally {
        fclose(file)
    }
}
