// Browser bootstrap for the standard Kotlin/Wasm browser tasks.
//
// The generated Kotlin/Wasm module starts its own main() immediately, so the
// app calls startRuntime() from main and only runs the SDL loop after both
// Emscripten modules and the ThorVG test assets are ready.

export const ASSET_FILES = [
    "thorvg/test/resources/test0.svg",
    "thorvg/test/resources/test1.svg",
    "thorvg/test/resources/test2.svg",
    "thorvg/test/resources/test3.svg",
    "thorvg/test/resources/test4.svg",
    "thorvg/test/resources/test.png",
    "thorvg/test/resources/test.jpg",
    "thorvg/test/resources/test.webp",
    "thorvg/test/resources/rawimage_200x300.raw",
    "thorvg/test/resources/test.lot",
    "thorvg/test/resources/PublicSans-Regular.ttf",
];

export async function startRuntime(loadExampleAssets = true) {
    const canvas = ensureCanvas();
    const sdl = await import("./vendor/@enaium/sdl-kmp/sdl_kmp_glue.js");
    const tvg = await import("./vendor/@enaium/thorvg-kmp/thorvg_kmp_glue.js");
    await sdl.initSdlKmp({ canvas });
    await tvg.initThorVG();

    if (loadExampleAssets) {
        for (const path of ASSET_FILES) {
            const response = await fetch(new URL(`assets/${path}`, import.meta.url));
            if (!response.ok) {
                throw new Error(`unable to load wasm asset ${path}: ${response.status}`);
            }
            globalThis.__thorvgKmp.writeVirtualFile(
                path,
                bytesToBase64(new Uint8Array(await response.arrayBuffer())),
            );
        }
    }
}

function ensureCanvas() {
    let canvas = document.getElementById("canvas");
    if (canvas) return canvas;
    canvas = document.createElement("canvas");
    canvas.id = "canvas";
    canvas.width = 800;
    canvas.height = 800;
    document.body.style.margin = "0";
    document.body.style.overflow = "hidden";
    canvas.style.width = "100vw";
    canvas.style.height = "100vh";
    canvas.style.display = "block";
    document.body.appendChild(canvas);
    return canvas;
}

function bytesToBase64(bytes) {
    let binary = "";
    const chunk = 0x8000;
    for (let i = 0; i < bytes.length; i += chunk) {
        binary += String.fromCharCode.apply(
            null,
            bytes.subarray(i, Math.min(i + chunk, bytes.length)),
        );
    }
    return btoa(binary);
}
