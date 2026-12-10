// Headless Node runner for every thorvg-kmp SDL example.
//
// SDL3's Emscripten driver expects browser globals even in dummy-driver mode,
// so stub the minimal browser surface. The dummy video driver lets the shared
// example host render every scene once and quit.

globalThis.window = {
    matchMedia: () => ({ addEventListener: () => {} }),
    addEventListener: () => {},
    requestAnimationFrame: (cb) => setTimeout(cb, 16),
    screenX: 0,
    screenY: 0,
    innerWidth: 800,
    innerHeight: 800,
    devicePixelRatio: 1,
    location: { href: "http://localhost/" },
};
globalThis.requestAnimationFrame = (cb) => setTimeout(cb, 16);
globalThis.screen = { width: 800, height: 800, availWidth: 800, availHeight: 800 };
globalThis.document = {
    createElement: (tag) => ({
        tagName: tag.toUpperCase(),
        style: {},
        width: 800,
        height: 800,
        getContext: () => null,
        addEventListener: () => {},
        setPointerCapture: () => {},
    }),
    getElementById: () => null,
    querySelector: () => null,
    addEventListener: () => {},
    body: { appendChild: () => {} },
    head: { appendChild: () => {} },
    createEvent: () => ({ initEvent: () => {} }),
    visibilityState: "visible",
};
Object.defineProperty(globalThis, "navigator", {
    configurable: true,
    value: {
        userAgent: "node",
        platform: "node",
        hardwareConcurrency: 4,
        language: "en",
        languages: ["en"],
    },
});
globalThis.performance = { now: () => Date.now() };
globalThis.CanvasRenderingContext2D = function () {};
globalThis.AudioContext = class {
    constructor() { this.sampleRate = 48000; }
    createBuffer() { return { getChannelData: () => new Float32Array(0) }; }
    createBufferSource() { return { connect: () => {}, start: () => {}, buffer: null }; }
    createScriptProcessor() { return { connect: () => {} }; }
    createAnalyser() { return { connect: () => {} }; }
    createGain() { return { connect: () => {}, gain: { value: 1 } }; }
    destination = {};
    resume() { return Promise.resolve(); }
};

import { readFileSync } from "node:fs";
import { ASSET_FILES, appModule, forceDummyVideo, initModules, writeAsset } from "./bootstrap.mjs";

const app = process.argv[2];
if (!app) {
    console.error("usage: node runner.mjs <example>");
    process.exit(2);
}

const watchdog = setTimeout(() => {
    console.error(`[${app}] wasm example timed out`);
    process.exit(3);
}, 60_000);
watchdog.unref();

await initModules();
forceDummyVideo();
for (const path of ASSET_FILES) {
    writeAsset(path, readFileSync(new URL(`assets/${path}`, import.meta.url)));
}
await import(new URL(appModule(app), import.meta.url).href);
