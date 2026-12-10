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

package cn.enaium.thorvg.benchmark

internal data class RectData(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val r: UByte,
    val g: UByte,
    val b: UByte,
    val a: UByte,
)

internal data class RectGenConfig(
    val canvasWidth: Int,
    val canvasHeight: Int,
    val rectCount: Int,
    val minSize: Float = 10f,
    val maxSize: Float = 200f,
    val alphaMin: UByte = 240u,
    val alphaMax: UByte = 255u,
)

internal fun generateRects(seed: ULong, frameIndex: Int, config: RectGenConfig): List<RectData> {
    val combined = seed xor (frameIndex.toULong() * 2654435761uL)
    val rng = Pcg32(combined)
    val maxX = config.canvasWidth.toFloat()
    val maxY = config.canvasHeight.toFloat()
    return List(config.rectCount) {
        val w = rng.nextFloat(config.minSize, config.maxSize)
        val h = rng.nextFloat(config.minSize, config.maxSize)
        RectData(
            x = rng.nextFloat(-w * 0.5f, maxX - w * 0.5f),
            y = rng.nextFloat(-h * 0.5f, maxY - h * 0.5f),
            w = w,
            h = h,
            r = rng.nextU8(0u, 255u),
            g = rng.nextU8(0u, 255u),
            b = rng.nextU8(0u, 255u),
            a = rng.nextU8(config.alphaMin.toUInt(), config.alphaMax.toUInt()),
        )
    }
}

internal data class CircleData(
    val cx: Float,
    val cy: Float,
    val radius: Float,
    val r: UByte,
    val g: UByte,
    val b: UByte,
    val a: UByte,
)

internal data class CircleGenConfig(
    val canvasWidth: Int,
    val canvasHeight: Int,
    val circleCount: Int,
    val minDiameter: Float = 10f,
    val maxDiameter: Float = 200f,
    val alphaMin: UByte = 240u,
    val alphaMax: UByte = 255u,
)

internal fun generateCircles(seed: ULong, frameIndex: Int, config: CircleGenConfig): List<CircleData> {
    val combined = seed xor (frameIndex.toULong() * 2654435761uL)
    val rng = Pcg32(combined)
    val maxX = config.canvasWidth.toFloat()
    val maxY = config.canvasHeight.toFloat()
    return List(config.circleCount) {
        val diameter = rng.nextFloat(config.minDiameter, config.maxDiameter)
        CircleData(
            cx = rng.nextFloat(0f, maxX),
            cy = rng.nextFloat(0f, maxY),
            radius = diameter * 0.5f,
            r = rng.nextU8(0u, 255u),
            g = rng.nextU8(0u, 255u),
            b = rng.nextU8(0u, 255u),
            a = rng.nextU8(config.alphaMin.toUInt(), config.alphaMax.toUInt()),
        )
    }
}

internal enum class PathVerb { MOVE, LINE, CUBIC, CLOSE }

internal data class PathCommand(
    val verb: PathVerb,
    val x1: Float = 0f,
    val y1: Float = 0f,
    val x2: Float = 0f,
    val y2: Float = 0f,
    val x3: Float = 0f,
    val y3: Float = 0f,
)

internal data class DesignerStrokeData(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val strokeWidth: Float,
    val r: UByte,
    val g: UByte,
    val b: UByte,
    val kind: Int,
)

private val connectorCommands = listOf(
    PathCommand(PathVerb.MOVE, 0.08f, 0.80f),
    PathCommand(PathVerb.CUBIC, 0.28f, 0.80f, 0.32f, 0.68f, 0.50f, 0.50f),
    PathCommand(PathVerb.CUBIC, 0.68f, 0.32f, 0.72f, 0.20f, 0.92f, 0.20f),
)

private val elbowCommands = listOf(
    PathCommand(PathVerb.MOVE, 0.08f, 0.20f),
    PathCommand(PathVerb.LINE, 0.38f, 0.20f),
    PathCommand(PathVerb.CUBIC, 0.446274f, 0.20f, 0.50f, 0.253726f, 0.50f, 0.32f),
    PathCommand(PathVerb.LINE, 0.50f, 0.68f),
    PathCommand(PathVerb.CUBIC, 0.50f, 0.746274f, 0.553726f, 0.80f, 0.62f, 0.80f),
    PathCommand(PathVerb.LINE, 0.92f, 0.80f),
)

private val speechBubbleCommands = listOf(
    PathCommand(PathVerb.MOVE, 0.25f, 0.14f),
    PathCommand(PathVerb.LINE, 0.74f, 0.14f),
    PathCommand(PathVerb.CUBIC, 0.88f, 0.14f, 0.94f, 0.24f, 0.94f, 0.37f),
    PathCommand(PathVerb.LINE, 0.94f, 0.60f),
    PathCommand(PathVerb.CUBIC, 0.94f, 0.74f, 0.84f, 0.82f, 0.70f, 0.82f),
    PathCommand(PathVerb.LINE, 0.48f, 0.82f),
    PathCommand(PathVerb.LINE, 0.32f, 0.96f),
    PathCommand(PathVerb.LINE, 0.35f, 0.82f),
    PathCommand(PathVerb.LINE, 0.25f, 0.82f),
    PathCommand(PathVerb.CUBIC, 0.12f, 0.82f, 0.06f, 0.74f, 0.06f, 0.60f),
    PathCommand(PathVerb.LINE, 0.06f, 0.37f),
    PathCommand(PathVerb.CUBIC, 0.06f, 0.24f, 0.12f, 0.14f, 0.25f, 0.14f),
    PathCommand(PathVerb.CLOSE),
)

private val pathTemplates = listOf(connectorCommands, elbowCommands, speechBubbleCommands)

internal fun pathTemplate(kind: Int): List<PathCommand> = pathTemplates[kind % pathTemplates.size]

internal data class DesignerStrokeGenConfig(
    val canvasWidth: Int,
    val canvasHeight: Int,
    val shapeCount: Int,
)

internal fun generateDesignerStrokes(seed: ULong, config: DesignerStrokeGenConfig): List<DesignerStrokeData> {
    val rng = Pcg32(seed)
    return List(config.shapeCount) { index ->
        val w = rng.nextFloat(48f, 200f)
        val h = rng.nextFloat(48f, 200f)
        DesignerStrokeData(
            x = rng.nextFloat(-w * 0.5f, config.canvasWidth - w * 0.5f),
            y = rng.nextFloat(-h * 0.5f, config.canvasHeight - h * 0.5f),
            w = w,
            h = h,
            r = rng.nextU8(0u, 255u),
            g = rng.nextU8(0u, 255u),
            b = rng.nextU8(0u, 255u),
            strokeWidth = rng.nextFloat(2f, 8f),
            kind = index % 3,
        )
    }
}
