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

package cn.enaium.thorvg.example.common

/**
 * Minimal dependency-free PNG encoder (RGBA8, filter 0, stored deflate blocks).
 *
 * Examples use it to turn ThorVG's ARGB pixel buffer into an inspectable
 * image on every target without pulling zlib or java.awt into the build.
 */
object Png {

    fun encode(width: Int, height: Int, argb: IntArray, offset: Int = 0): ByteArray {
        require(width > 0 && height > 0) { "invalid image size: $width x $height" }
        require(argb.size - offset >= width * height) {
            "pixel array too small: ${argb.size - offset} < ${width * height}"
        }

        // Raw scanlines: one filter byte (None) followed by RGBA pixels.
        val raw = ByteArray(height * (1 + width * 4))
        var rawIndex = 0
        for (y in 0 until height) {
            raw[rawIndex++] = 0
            val row = offset + y * width
            for (x in 0 until width) {
                val color = argb[row + x]
                raw[rawIndex++] = (color ushr 16).toByte()
                raw[rawIndex++] = (color ushr 8).toByte()
                raw[rawIndex++] = color.toByte()
                raw[rawIndex++] = (color ushr 24).toByte()
            }
        }

        val out = ByteBuilder(raw.size / 2 + 1024)
        out.bytes(byteArrayOf(0x89.toByte(), 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A))

        val ihdr = ByteArray(13)
        writeInt(ihdr, 0, width)
        writeInt(ihdr, 4, height)
        ihdr[8] = 8   // bit depth
        ihdr[9] = 6   // RGBA
        ihdr[10] = 0  // compression
        ihdr[11] = 0  // filter
        ihdr[12] = 0  // interlace
        out.chunk("IHDR", ihdr)
        out.chunk("IDAT", zlibStored(raw))
        out.chunk("IEND", ByteArray(0))
        return out.toByteArray()
    }

    private fun zlibStored(data: ByteArray): ByteArray {
        val out = ByteBuilder(data.size + data.size / 65535 * 5 + 16)
        // CMF=0x78, FLG=0x01 (no dictionary, fastest level); (0x7801 % 31 == 0).
        out.byte(0x78)
        out.byte(0x01)
        var offset = 0
        if (data.isEmpty()) {
            // Single empty final stored block.
            out.byte(0x01)
            out.le16(0)
            out.le16(0xFFFF)
        }
        while (offset < data.size) {
            val length = minOf(65535, data.size - offset)
            val last = offset + length == data.size
            out.byte(if (last) 0x01 else 0x00)
            out.le16(length)
            out.le16(length.inv() and 0xFFFF)
            out.bytes(data, offset, length)
            offset += length
        }
        out.u32(adler32(data))
        return out.toByteArray()
    }

    private fun adler32(data: ByteArray): Int {
        var a = 1
        var b = 0
        for (byte in data) {
            a = (a + (byte.toInt() and 0xFF)) % 65521
            b = (b + a) % 65521
        }
        return (b shl 16) or a
    }

    private val crcTable = IntArray(256).also { table ->
        for (n in 0 until 256) {
            var c = n
            repeat(8) {
                c = if (c and 1 != 0) (c ushr 1) xor 0xEDB88320.toInt() else c ushr 1
            }
            table[n] = c
        }
    }

    private fun crc32(type: String, data: ByteArray): Int {
        var crc = 0xFFFFFFFF.toInt()
        for (char in type.encodeToByteArray()) {
            crc = crcTable[(crc xor char.toInt()) and 0xFF] xor (crc ushr 8)
        }
        for (byte in data) {
            crc = crcTable[(crc xor byte.toInt()) and 0xFF] xor (crc ushr 8)
        }
        return crc.inv()
    }

    private fun writeInt(target: ByteArray, offset: Int, value: Int) {
        target[offset] = (value ushr 24).toByte()
        target[offset + 1] = (value ushr 16).toByte()
        target[offset + 2] = (value ushr 8).toByte()
        target[offset + 3] = value.toByte()
    }

    private class ByteBuilder(capacity: Int) {
        private var data = ByteArray(capacity.coerceAtLeast(64))
        private var size = 0

        private fun ensure(extra: Int) {
            if (size + extra <= data.size) return
            var next = data.size * 2
            while (next < size + extra) next *= 2
            data = data.copyOf(next)
        }

        fun byte(value: Int) {
            ensure(1)
            data[size++] = value.toByte()
        }

        fun le16(value: Int) {
            byte(value and 0xFF)
            byte((value ushr 8) and 0xFF)
        }

        fun u32(value: Int) {
            byte((value ushr 24) and 0xFF)
            byte((value ushr 16) and 0xFF)
            byte((value ushr 8) and 0xFF)
            byte(value and 0xFF)
        }

        fun bytes(value: ByteArray) = bytes(value, 0, value.size)

        fun bytes(value: ByteArray, offset: Int, count: Int) {
            ensure(count)
            value.copyInto(data, size, offset, offset + count)
            size += count
        }

        fun chunk(type: String, payload: ByteArray) {
            u32(payload.size)
            val typeBytes = type.encodeToByteArray()
            bytes(typeBytes)
            bytes(payload)
            u32(crc32(type, payload))
        }

        fun toByteArray(): ByteArray = data.copyOf(size)
    }
}
