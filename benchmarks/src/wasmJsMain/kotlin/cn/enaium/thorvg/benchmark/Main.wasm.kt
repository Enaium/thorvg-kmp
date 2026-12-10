package cn.enaium.thorvg.benchmark

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsFun(
    """(start) => {
        const url = new URL("bootstrap.mjs", document.baseURI).href;
        import(/* webpackIgnore: true */ url)
            .then((runtime) => runtime.startRuntime(true))
            .then(() => start())
            .catch((error) => console.error("benchmark wasm startup failed", error && (error.stack || error.message || error)));
    }""",
)
private external fun startWhenRuntimeReady(start: () -> Unit)

fun main() {
    startWhenRuntimeReady {
        val code = runBenchmarks(
            arrayOf(
                "--benchmark=rect",
                "--present=renderer",
                "--frames=10",
                "--warmup=2",
                "--width=800",
                "--height=600",
                "--count=200",
                "--output=none",
            ),
        )
        println("benchmark exit=$code")
    }
}
