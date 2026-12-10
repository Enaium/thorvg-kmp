# @enaium/thorvg-kmp

Emscripten-compiled [ThorVG](https://github.com/thorvg/thorvg) module and the
JavaScript glue used by the `thorvg-kmp` Kotlin/Wasm target.

```js
import { initThorVG } from "@enaium/thorvg-kmp";

await initThorVG();       // must resolve before Kotlin/Wasm calls ThorVG
await import("./app.mjs"); // the Kotlin/Wasm executable starts now
```

`initThorVG(options)` forwards `options` to the Emscripten module factory
(`locateFile`, `print`, ...). The module is single-threaded and uses the
software (CPU) canvas.

The glue also exposes `writeVirtualFile(path, base64)` and
`readVirtualFile(path)` for the Emscripten MEMFS, so file-based loaders and
`TvgSaver` can exchange data with the host.

Kotlin code depends on the Maven artifact:

```kotlin
implementation("cn.enaium.thorvg:thorvg-kmp:1.0.0-fixed.1.1.4")
```
