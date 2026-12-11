import { createHash, randomUUID, webcrypto } from 'node:crypto';
import { readFile, writeFile } from 'node:fs/promises';

const { subtle } = webcrypto;
const ALGORITHM = { name: 'ECDSA', namedCurve: 'P-256' };
const KEY_FILE = process.env.DPOP_KEY_FILE ?? '.dpop-key.json';

const [method, url, accessToken] = process.argv.slice(2);
if (!method || !url) {
  console.error('uso: node scripts/dpop-proof.mjs <METODO> <URL> [TOKEN]');
  process.exit(1);
}

const base64url = (data) => Buffer.from(data).toString('base64url');

async function loadPrivateJwk() {
  try {
    return JSON.parse(await readFile(KEY_FILE, 'utf8'));
  } catch (error) {
    if (error.code !== 'ENOENT') throw error;
    const pair = await subtle.generateKey(ALGORITHM, true, ['sign', 'verify']);
    const jwk = await subtle.exportKey('jwk', pair.privateKey);
    await writeFile(KEY_FILE, JSON.stringify(jwk), { mode: 0o600 });
    return jwk;
  }
}

const privateJwk = await loadPrivateJwk();
const privateKey = await subtle.importKey('jwk', privateJwk, ALGORITHM, false, ['sign']);
const { kty, crv, x, y } = privateJwk;

const htu = new URL(url);
htu.search = '';
htu.hash = '';

const header = { typ: 'dpop+jwt', alg: 'ES256', jwk: { kty, crv, x, y } };
const payload = {
  htm: method.toUpperCase(),
  htu: htu.toString(),
  iat: Math.floor(Date.now() / 1000),
  jti: randomUUID(),
  ...(accessToken && { ath: base64url(createHash('sha256').update(accessToken).digest()) }),
};

const signingInput = `${base64url(JSON.stringify(header))}.${base64url(JSON.stringify(payload))}`;
const signature = await subtle.sign({ name: 'ECDSA', hash: 'SHA-256' }, privateKey, Buffer.from(signingInput));
process.stdout.write(`${signingInput}.${base64url(signature)}\n`);
