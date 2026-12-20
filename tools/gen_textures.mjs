// Генератор монотонных текстур пыли/дыма для SBW Battlefield FX.
//
//   node tools/gen_textures.mjs
//
// ВАЖНО (требование №8): во ВСЕХ пикселях (в том числе полностью прозрачных)
// RGB одинаковый — чистый белый (255,255,255). Меняется только альфа-канал.
// Итоговый цвет частицы задаётся тонировкой (rCol/gCol/bCol) в коде.
// Благодаря этому:
//   * нет тёмных «рамок» по краям (их дают пиксели RGB=0 + alpha=0 при фильтрации);
//   * при наложении частиц друг на друга нет тёмных полос — цвет остаётся
//     единым, меняется только плотность (прозрачность);
//   * максимум альфы ограничен (~0.8), текстура никогда не бывает «глухой».
import fs from 'node:fs';
import path from 'node:path';
import zlib from 'node:zlib';
import { fileURLToPath } from 'node:url';

const __dirname = path.dirname(fileURLToPath(import.meta.url));
const OUT = path.join(__dirname, '..', 'common', 'src', 'main', 'resources', 'assets', 'sbwfx', 'textures', 'particle');
const SIZE = 64;
const MAX_ALPHA = 0.8;

// ---------- PNG encoder (без зависимостей) ----------
const crcTable = (() => {
  const t = new Uint32Array(256);
  for (let n = 0; n < 256; n++) {
    let c = n;
    for (let k = 0; k < 8; k++) c = c & 1 ? 0xedb88320 ^ (c >>> 1) : c >>> 1;
    t[n] = c >>> 0;
  }
  return t;
})();
function crc32(buf) {
  let c = 0xffffffff;
  for (let i = 0; i < buf.length; i++) c = crcTable[(c ^ buf[i]) & 0xff] ^ (c >>> 8);
  return (c ^ 0xffffffff) >>> 0;
}
function chunk(type, data) {
  const len = Buffer.alloc(4);
  len.writeUInt32BE(data.length);
  const td = Buffer.concat([Buffer.from(type, 'ascii'), data]);
  const crc = Buffer.alloc(4);
  crc.writeUInt32BE(crc32(td));
  return Buffer.concat([len, td, crc]);
}
function encodePng(w, h, rgba) {
  const raw = Buffer.alloc((w * 4 + 1) * h);
  for (let y = 0; y < h; y++) {
    raw[y * (w * 4 + 1)] = 0;
    rgba.copy(raw, y * (w * 4 + 1) + 1, y * w * 4, (y + 1) * w * 4);
  }
  const ihdr = Buffer.alloc(13);
  ihdr.writeUInt32BE(w, 0);
  ihdr.writeUInt32BE(h, 4);
  ihdr[8] = 8; // bit depth
  ihdr[9] = 6; // RGBA
  return Buffer.concat([
    Buffer.from([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a]),
    chunk('IHDR', ihdr),
    chunk('IDAT', zlib.deflateSync(raw, { level: 9 })),
    chunk('IEND', Buffer.alloc(0)),
  ]);
}

// ---------- шум ----------
function hash(ix, iy, seed) {
  let h = (Math.imul(ix, 374761393) + Math.imul(iy, 668265263) + Math.imul(seed, 1442695041)) | 0;
  h = Math.imul(h ^ (h >>> 13), 1274126177);
  h ^= h >>> 16;
  return (h >>> 0) / 4294967295;
}
const fade = (t) => t * t * t * (t * (t * 6 - 15) + 10);
function noise(x, y, seed) {
  const x0 = Math.floor(x), y0 = Math.floor(y);
  const fx = fade(x - x0), fy = fade(y - y0);
  const a = hash(x0, y0, seed), b = hash(x0 + 1, y0, seed);
  const c = hash(x0, y0 + 1, seed), d = hash(x0 + 1, y0 + 1, seed);
  return a + (b - a) * fx + (c - a) * fy + (a - b - c + d) * fx * fy;
}
function fbm(x, y, seed) {
  let sum = 0, amp = 0.5, f = 1, norm = 0;
  for (let o = 0; o < 5; o++) {
    sum += amp * noise(x * f, y * f, seed + o * 17);
    norm += amp;
    amp *= 0.5;
    f *= 2;
  }
  return sum / norm;
}
const clamp = (v, a, b) => Math.min(b, Math.max(a, v));
const smooth = (e0, e1, x) => {
  const t = clamp((x - e0) / (e1 - e0), 0, 1);
  return t * t * (3 - 2 * t);
};

fs.mkdirSync(OUT, { recursive: true });
for (let variant = 0; variant < 4; variant++) {
  const seed = 101 + variant * 53;
  const buf = Buffer.alloc(SIZE * SIZE * 4);
  for (let py = 0; py < SIZE; py++) {
    for (let px = 0; px < SIZE; px++) {
      const u = ((px + 0.5) / SIZE) * 2 - 1;
      const v = ((py + 0.5) / SIZE) * 2 - 1;
      // доменное искажение -> «рваные» клубящиеся края
      const wx = u + 0.28 * (fbm(u * 1.8 + 5, v * 1.8, seed + 1) - 0.5);
      const wy = v + 0.28 * (fbm(u * 1.8, v * 1.8 + 9, seed + 2) - 0.5);
      const r = Math.hypot(wx, wy);
      const falloff = 1 - smooth(0.30, 0.97, r);
      const n = fbm(wx * 1.7 + 3, wy * 1.7 + 7, seed);
      let a = falloff * clamp((n - 0.26) * 2.3, 0, 1);
      a = Math.pow(a, 0.85);
      // гарантируем нулевую альфу на границе тайла
      const edge = Math.min(px, py, SIZE - 1 - px, SIZE - 1 - py);
      a *= smooth(0, 3, edge);
      const i = (py * SIZE + px) * 4;
      buf[i] = 255; // R  — всегда белый
      buf[i + 1] = 255; // G
      buf[i + 2] = 255; // B
      buf[i + 3] = Math.round(a * MAX_ALPHA * 255);
    }
  }
  const file = path.join(OUT, `dust_${variant}.png`);
  fs.writeFileSync(file, encodePng(SIZE, SIZE, buf));
  console.log('written', file);
}
