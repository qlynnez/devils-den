// Instala (ou reinstala) o banco opcional "parchment-mappings" do MCP mcmodding SEM o menu interativo.
// Por que existe: `npx mcmodding-mcp manage` le' teclas (setas/espaco) e nao roda por script.
// Faz o mesmo que dist/cli/manage.js: baixa o .zst do release, descomprime, confere o SHA-256 do
// manifesto e grava o manifesto ao lado. Usado em 03/10/2026 (release v0.5.0). Requer Node >= 22.15.
// Uso: node lab/mcp_instala_mappings.mjs [tag]     (tag padrao: v0.5.0)
import fs from 'fs';
import path from 'path';
import crypto from 'crypto';
import zlib from 'zlib';
import { Readable } from 'stream';
import { pipeline } from 'stream/promises';

const DATA_DIR = path.join(process.env.APPDATA, 'mcmodding-mcp');
const TAG = process.argv[2] || 'v0.5.0';
const base = `https://github.com/OGMatrix/mcmodding-mcp/releases/download/${TAG}`;
const dbFile = 'parchment-mappings.db';
const manifestName = 'parchment-mappings-manifest.json';

const manifest = await (await fetch(`${base}/${manifestName}`)).json();
console.log('manifesto remoto:', JSON.stringify(manifest));

const dest = path.join(DATA_DIR, dbFile);
const tmp = dest + '.tmp';
const res = await fetch(`${base}/${dbFile}.zst`);
if (!res.ok) throw new Error('download falhou: ' + res.status);
const zstd = zlib.createZstdDecompress({ params: { [zlib.constants.ZSTD_d_windowLogMax]: 29 } });
await pipeline(Readable.fromWeb(res.body), zstd, fs.createWriteStream(tmp));

const hash = crypto.createHash('sha256');
await pipeline(fs.createReadStream(tmp), hash);
const actual = hash.digest('hex');
if (manifest.hash && actual !== manifest.hash) {
  fs.unlinkSync(tmp);
  throw new Error(`hash divergente: esperado ${manifest.hash}, obtido ${actual}`);
}
console.log('hash OK:', actual, manifest.hash ? '(conferido com o manifesto)' : '(manifesto sem hash)');
if (fs.existsSync(dest)) fs.unlinkSync(dest);
fs.renameSync(tmp, dest);
fs.writeFileSync(path.join(DATA_DIR, manifestName), JSON.stringify(manifest, null, 2));
console.log('instalado:', dest, (fs.statSync(dest).size / 1e6).toFixed(1), 'MB');
