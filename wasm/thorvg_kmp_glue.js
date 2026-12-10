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

// JavaScript glue between the Kotlin/Wasm bridge and the Emscripten-compiled
// ThorVG C API. Call `initThorVG()` after importing this module and before
// touching the Kotlin API:
//
//   import { initThorVG } from "@enaium/thorvg-kmp";
//   await initThorVG();

import ThorVGModule from "./thorvg_wasm.js";

let module = null;

function required() {
    if (module === null) {
        throw new Error("ThorVG WebAssembly is not initialized; call `await initThorVG()` first");
    }
    return module;
}

function bytesToBase64(bytes) {
    let binary = "";
    const chunk = 0x8000;
    for (let i = 0; i < bytes.length; i += chunk) {
        binary += String.fromCharCode.apply(null, bytes.subarray(i, Math.min(i + chunk, bytes.length)));
    }
    return btoa(binary);
}

function base64ToBytes(value) {
    const binary = atob(value);
    const bytes = new Uint8Array(binary.length);
    for (let i = 0; i < binary.length; i++) bytes[i] = binary.charCodeAt(i);
    return bytes;
}

const bridge = {
    setModule(value) {
        module = value;
    },

    ready() {
        return module !== null;
    },

    call(name, args) {
        const m = required();
        const fn = m["_" + name];
        if (typeof fn !== "function") {
            throw new Error("ThorVG WebAssembly export is missing: " + name);
        }
        const result = fn.apply(null, args);
        return typeof result === "number" ? result : 0;
    },

    alloc(size) {
        return required()._malloc(size);
    },

    free(pointer) {
        required()._free(pointer);
    },

    getI32(pointer) {
        return required().HEAP32[pointer >> 2];
    },

    setI32(pointer, value) {
        required().HEAP32[pointer >> 2] = value;
    },

    getU8(pointer) {
        return required().HEAPU8[pointer];
    },

    setU8(pointer, value) {
        required().HEAPU8[pointer] = value;
    },

    getF32(pointer) {
        return required().HEAPF32[pointer >> 2];
    },

    setF32(pointer, value) {
        required().HEAPF32[pointer >> 2] = value;
    },

    writeUtf8(value) {
        const m = required();
        const length = m.lengthBytesUTF8(value) + 1;
        const pointer = m._malloc(length);
        m.stringToUTF8(value, pointer, length);
        return pointer;
    },

    readUtf8(pointer) {
        return pointer ? required().UTF8ToString(pointer) : "";
    },

    readBytesBase64(pointer, count) {
        const m = required();
        const bytes = new Uint8Array(m.HEAPU8.buffer, pointer, count);
        return bytesToBase64(bytes);
    },

    writeBytesBase64(pointer, value) {
        const m = required();
        m.HEAPU8.set(base64ToBytes(value), pointer);
    },

    readVirtualFile(path) {
        const data = required().FS.readFile(path);
        return bytesToBase64(data);
    },

    writeVirtualFile(path, value) {
        const fs = required().FS;
        const slash = path.lastIndexOf("/");
        if (slash > 0) fs.mkdirTree(path.slice(0, slash));
        fs.writeFile(path, base64ToBytes(value));
    },

    // The C callback is only invoked synchronously by tvg_accessor_set, so a
    // temporary Emscripten function pointer is enough.
    accessorSet(accessor, paint, callback) {
        const m = required();
        const pointer = m.addFunction((paintPointer) => (callback(paintPointer) ? 1 : 0), "iii");
        try {
            return m._tvg_accessor_set(accessor, paint, pointer, 0);
        } finally {
            m.removeFunction(pointer);
        }
    },
};

globalThis.__thorvgKmp = bridge;

export async function initThorVG(options = {}) {
    if (module === null) {
        module = await ThorVGModule(options);
    }
    return module;
}

export { ThorVGModule };
