// Shared module bootstrap for the thorvg-kmp wasm examples.
//
// The Kotlin/Wasm actuals call into two independent Emscripten modules: SDL3
// from @enaium/sdl-kmp and ThorVG from @enaium/thorvg-kmp. Both must be
// instantiated before the Kotlin app is imported. ThorVG test assets are
// written into the ThorVG module's virtual filesystem, so the examples can use
// the same repository-relative paths as the JVM/native builds.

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

export async function initModules(canvas) {
    const [{ initSdlKmp }, { initThorVG }] = await Promise.all([
        import("@enaium/sdl-kmp"),
        import("@enaium/thorvg-kmp"),
    ]);
    await initSdlKmp(canvas === undefined || canvas === null ? {} : { canvas });
    await initThorVG();
}

export function writeAsset(path, bytes) {
    globalThis.__thorvgKmp.writeVirtualFile(path, bytesToBase64(bytes));
}

export function forceDummyVideo() {
    globalThis.sdl_kmp_SetHint("SDL_VIDEO_DRIVER", "dummy");
    globalThis.sdl_kmp_SetHint("SDL_AUDIO_DRIVER", "dummy");
}

export function appModule(app) {
    return `./apps/${app}/thorvg-kmp-examples-${app}.mjs`;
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
