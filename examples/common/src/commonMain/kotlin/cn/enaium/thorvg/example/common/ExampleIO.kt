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

import cn.enaium.thorvg.TvgPixelBuffer

/** Reads a file, or returns null when it does not exist. */
expect fun readBytes(path: String): ByteArray?

/** Reads an environment variable, or null when it is unset. */
expect fun environmentVariable(name: String): String?

/** Writes a file, replacing any existing content. */
expect fun writeBytes(path: String, bytes: ByteArray)

/** Writes the ARGB buffer as an RGBA PNG. */
fun writePng(path: String, buffer: TvgPixelBuffer) {
    writeBytes(path, Png.encode(buffer.width, buffer.height, buffer.readPixels()))
}

/** Writes the ARGB array as an RGBA PNG. */
fun writePng(path: String, width: Int, height: Int, pixels: IntArray) {
    writeBytes(path, Png.encode(width, height, pixels))
}

/** Returns the first existing path from [candidates]. */
fun firstExisting(candidates: List<String>): String? = candidates.firstOrNull { readBytes(it) != null }

/** Repository-relative location of the fonts shipped as ThorVG test assets. */
fun bundledFontPath(name: String): String = "thorvg/test/resources/$name"

/** Prints the output path and a cheap pixel checksum. */
fun report(name: String, path: String, width: Int, height: Int, pixels: IntArray) {
    var hash = 17L
    var index = 0
    while (index < pixels.size) {
        hash = hash * 31 + pixels[index]
        index += maxOf(1, pixels.size / 97)
    }
    println("[$name] wrote $path (${width}x$height, checksum=${hash.toULong().toString(16)})")
}

/**
 * The first CLI argument as an output directory, then THORVG_EXAMPLE_OUTPUT
 * (set by the Gradle run tasks), then the current directory.
 */
fun outputDirectory(args: Array<String>): String =
    args.firstOrNull()?.takeIf { it.isNotBlank() }
        ?: environmentVariable("THORVG_EXAMPLE_OUTPUT")?.takeIf { it.isNotBlank() }
        ?: "."

/** Joins [directory] and [fileName] with a forward slash (accepted on every target). */
fun outputPath(directory: String, fileName: String): String =
    if (directory == "." || directory.isEmpty()) fileName else "$directory/$fileName"
