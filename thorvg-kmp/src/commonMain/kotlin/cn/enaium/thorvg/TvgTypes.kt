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

package cn.enaium.thorvg

import kotlin.jvm.JvmInline

/**
 * A ThorVG API result code.
 */
enum class TvgResult(val code: Int) {
    SUCCESS(0),
    INVALID_ARGUMENT(1),
    INSUFFICIENT_CONDITION(2),
    FAILED_ALLOCATION(3),
    MEMORY_CORRUPTION(4),
    NOT_SUPPORTED(5),
    SYSTEM_ERROR(6),
    UNKNOWN(255);

    val isSuccess: Boolean get() = this == SUCCESS

    companion object {
        fun from(code: Int): TvgResult = entries.firstOrNull { it.code == code } ?: UNKNOWN
    }
}

/** Thrown when a ThorVG operation fails. */
class TvgException(
    val result: TvgResult,
    message: String,
) : RuntimeException(message)

/** Throws [TvgException] unless this result is [TvgResult.SUCCESS]. */
fun TvgResult.require(action: String = "ThorVG operation"): Unit {
    if (!isSuccess) throw TvgException(this, "$action failed: $this")
}

internal fun Int.toTvgResult(): TvgResult = TvgResult.from(this)

internal fun Int.requireSuccess(action: String): TvgResult =
    toTvgResult().also { if (!it.isSuccess) throw TvgException(it, "$action failed: $it") }

/** Rendering engine behavior flags accepted by [TvgCanvas.sw]. */
@JvmInline
value class TvgEngineOption(val value: Int) {
    infix fun or(other: TvgEngineOption): TvgEngineOption = TvgEngineOption(value or other.value)

    companion object {
        val NONE = TvgEngineOption(0)
        val DEFAULT = TvgEngineOption(1)
        val SMART_RENDER = TvgEngineOption(2)
        val ALIASED = TvgEngineOption(4)
    }
}

/** Pixel organization of a [TvgPixelBuffer] target. */
enum class TvgColorspace(val code: Int) {
    ABGR8888(0),
    ARGB8888(1),
    ABGR8888S(2),
    ARGB8888S(3),
    GRAYSCALE8(4),
    XBGR8888(5),
    XRGB8888(6),
    UNKNOWN(255),
}

enum class TvgMaskMethod(val code: Int) {
    NONE(0),
    ALPHA(1),
    INVERSE_ALPHA(2),
    LUMA(3),
    INVERSE_LUMA(4),
    ADD(5),
    SUBTRACT(6),
    INTERSECT(7),
    DIFFERENCE(8),
    LIGHTEN(9),
    DARKEN(10),
}

enum class TvgBlendMethod(val code: Int) {
    NORMAL(0),
    MULTIPLY(1),
    SCREEN(2),
    OVERLAY(3),
    DARKEN(4),
    LIGHTEN(5),
    COLOR_DODGE(6),
    COLOR_BURN(7),
    HARD_LIGHT(8),
    SOFT_LIGHT(9),
    DIFFERENCE(10),
    EXCLUSION(11),
    HUE(12),
    SATURATION(13),
    COLOR(14),
    LUMINOSITY(15),
    ADD(16),
    COMPOSITION(255),
}

enum class TvgType(val code: Int) {
    UNDEF(0),
    SHAPE(1),
    SCENE(2),
    PICTURE(3),
    TEXT(4),
    LINEAR_GRADIENT(10),
    RADIAL_GRADIENT(11),
    CONIC_GRADIENT(12),
}

enum class TvgStrokeCap(val code: Int) {
    BUTT(0),
    ROUND(1),
    SQUARE(2),
}

enum class TvgStrokeJoin(val code: Int) {
    MITER(0),
    ROUND(1),
    BEVEL(2),
}

/** How a gradient behaves outside its bounds. */
enum class TvgSpread(val code: Int) {
    PAD(0),
    REFLECT(1),
    REPEAT(2),
}

enum class TvgFillRule(val code: Int) {
    NON_ZERO(0),
    EVEN_ODD(1),
}

enum class TvgTextWrap(val code: Int) {
    NONE(0),
    CHARACTER(1),
    WORD(2),
    SMART(3),
    ELLIPSIS(4),
}

enum class TvgFilterMethod(val code: Int) {
    BILINEAR(0),
    NEAREST(1),
}

/** Path commands accepted by [TvgShape.appendPath]. */
object TvgPathCommand {
    const val CLOSE: Byte = 0
    const val MOVE_TO: Byte = 1
    const val LINE_TO: Byte = 2
    const val CUBIC_TO: Byte = 3
}

/** A path expressed as ThorVG path commands plus interleaved x/y points. */
data class TvgPath(
    val commands: ByteArray,
    val points: FloatArray,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is TvgPath) return false
        return commands.contentEquals(other.commands) && points.contentEquals(other.points)
    }

    override fun hashCode(): Int = 31 * commands.contentHashCode() + points.contentHashCode()
}

/** An 8-bit RGBA color. */
data class TvgColor(
    val r: Int,
    val g: Int,
    val b: Int,
    val a: Int = 255,
) {
    /** Packs the color as 0xAARRGGBB. */
    fun toArgb(): Int =
        (a.coerceIn(0, 255) shl 24) or
            (r.coerceIn(0, 255) shl 16) or
            (g.coerceIn(0, 255) shl 8) or
            b.coerceIn(0, 255)

    companion object {
        val BLACK = TvgColor(0, 0, 0)
        val WHITE = TvgColor(255, 255, 255)
        val TRANSPARENT = TvgColor(0, 0, 0, 0)

        fun fromArgb(argb: Int): TvgColor = TvgColor(
            r = (argb shr 16) and 0xFF,
            g = (argb shr 8) and 0xFF,
            b = argb and 0xFF,
            a = (argb ushr 24) and 0xFF,
        )
    }
}

/** One gradient stop. [offset] is in the range 0..1. */
data class TvgColorStop(
    val offset: Float,
    val color: TvgColor,
)

data class TvgPoint(val x: Float, val y: Float)

data class TvgRect(val x: Float, val y: Float, val width: Float, val height: Float)

data class TvgRegion(val xMin: Int, val yMin: Int, val xMax: Int, val yMax: Int)

/**
 * A 3x3 affine transform. The matrix is laid out as
 * `[e11 e12 e13; e21 e22 e23; e31 e32 e33]`, matching `Tvg_Matrix`.
 */
data class TvgMatrix(
    val e11: Float = 1f, val e12: Float = 0f, val e13: Float = 0f,
    val e21: Float = 0f, val e22: Float = 1f, val e23: Float = 0f,
    val e31: Float = 0f, val e32: Float = 0f, val e33: Float = 1f,
) {
    fun toFloatArray(): FloatArray =
        floatArrayOf(e11, e12, e13, e21, e22, e23, e31, e32, e33)

    companion object {
        val IDENTITY = TvgMatrix()

        fun translation(x: Float, y: Float): TvgMatrix = TvgMatrix(e13 = x, e23 = y)

        fun scale(sx: Float, sy: Float = sx): TvgMatrix = TvgMatrix(e11 = sx, e22 = sy)

        fun rotation(degrees: Float): TvgMatrix {
            val radians = degrees * (PI_F / 180f)
            val cos = kotlin.math.cos(radians)
            val sin = kotlin.math.sin(radians)
            return TvgMatrix(e11 = cos, e12 = -sin, e21 = sin, e22 = cos)
        }

        internal fun from(values: FloatArray): TvgMatrix = TvgMatrix(
            values[0], values[1], values[2],
            values[3], values[4], values[5],
            values[6], values[7], values[8],
        )

        private const val PI_F = 3.1415927f
    }
}

data class TvgTextMetrics(
    val ascent: Float,
    val descent: Float,
    val lineGap: Float,
    val advance: Float,
)

data class TvgGlyphMetrics(
    val advance: Float,
    val bearing: Float,
    val min: TvgPoint,
    val max: TvgPoint,
    /** The next character in the text, or null at the end. */
    val next: String?,
)
