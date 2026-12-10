import { ASSET_FILES, appModule, initModules, writeAsset } from "./bootstrap.mjs";

const canvas = document.getElementById("canvas");
await initModules(canvas);

for (const path of ASSET_FILES) {
    const response = await fetch(new URL(`assets/${path}`, import.meta.url));
    if (!response.ok) {
        throw new Error(`unable to load wasm asset ${path}: ${response.status}`);
    }
    writeAsset(path, new Uint8Array(await response.arrayBuffer()));
}

const app = new URLSearchParams(location.search).get("app") ?? "thorvg_shapes";
document.title = `thorvg-kmp ${app}`;
await import(appModule(app));
