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

/** PCG-XSH-RR, matching thorvg.benchmark's src/common/rng.hpp. */
internal class Pcg32(seed: ULong = 12345uL, stream: ULong = 1uL) {

    private var state: ULong = 0uL
    private val inc: ULong = (stream shl 1) or 1uL

    init {
        nextU32()
        state += seed
        nextU32()
    }

    fun nextU32(): UInt {
        val old = state
        state = old * 6364136223846793005uL + inc
        val xorshifted = (((old shr 18) xor old) shr 27).toUInt()
        val rot = (old shr 59).toInt() and 31
        return (xorshifted shr rot) or (xorshifted shl ((32 - rot) and 31))
    }

    fun nextFloat01(): Float = nextU32().toFloat() / 0xFFFFFFFFu.toFloat()

    fun nextFloat(min: Float, max: Float): Float = min + nextFloat01() * (max - min)

    fun nextU8(min: UInt, max: UInt): UByte {
        if (min > max) return min.toUByte()
        val range = (max - min + 1u).toInt()
        return (min + (nextU32() % range.toUInt())).toUByte()
    }
}
