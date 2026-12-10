import cn.enaium.thorvg.benchmark.runBenchmarks
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.toKString
import kotlin.system.exitProcess

@OptIn(ExperimentalForeignApi::class)
fun main() {
    // Kotlin/Native executables do not receive argv through main(); use an
    // environment variable for CLI options when running the native binary.
    val args = platform.posix.getenv("THORVG_BENCHMARK_ARGS")
        ?.toKString()
        ?.split(' ')
        ?.filter { it.isNotBlank() }
        ?.toTypedArray()
        ?: emptyArray()
    exitProcess(runBenchmarks(args))
}
