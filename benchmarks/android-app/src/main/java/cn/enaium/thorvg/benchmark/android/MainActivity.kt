package cn.enaium.thorvg.benchmark.android

import android.util.Log
import cn.enaium.sdl.SDL
import cn.enaium.thorvg.benchmark.runBenchmarks
import org.libsdl.app.SDLActivity

/**
 * Runs the benchmark on SDL's dedicated activity thread. The benchmark uses
 * the SDL_Renderer presentation path; `--output=none` keeps Android from
 * writing desktop benchmark JSON files.
 */
class MainActivity : SDLActivity() {

    override fun getLibraries(): Array<String> = arrayOf("sdl_jni")

    override fun main() {
        try {
            val code = runBenchmarks(
                arrayOf(
                    "--benchmark=rect",
                    "--present=renderer",
                    "--frames=120",
                    "--warmup=10",
                    "--width=800",
                    "--height=600",
                    "--count=500",
                    "--output=none",
                ),
            )
            Log.i(TAG, "benchmark exit=$code")
        } catch (t: Throwable) {
            Log.e(TAG, "benchmark failed", t)
        } finally {
            SDL.quit()
            runOnUiThread { finish() }
        }
    }

    private companion object {
        const val TAG = "ThorVGBenchmark"
    }
}
