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

import cn.enaium.sdl.SDL
import cn.enaium.sdl.SDLInitFlags

internal fun runBenchmarks(args: Array<String>): Int {
    val parsed = parseCli(args)
    when (parsed) {
        is CliResult.Help -> {
            println(usage())
            return 0
        }
        is CliResult.Error -> {
            println("Error: ${parsed.message}")
            println(usage())
            return 2
        }
        is CliResult.Run -> Unit
    }
    val options = (parsed as CliResult.Run).options

    SDL.setMainReady()
    if (!SDL.init(SDLInitFlags.VIDEO or SDLInitFlags.EVENTS)) {
        println("SDL_Init failed: ${SDL.error()}")
        return 1
    }

    var ok = true
    try {
        for (workload in options.benchmarks) {
            for (api in options.presentApis) {
                if (!runSingleBenchmark(options, workload, api)) ok = false
            }
        }
    } finally {
        SDL.quit()
    }
    return if (ok) 0 else 1
}
