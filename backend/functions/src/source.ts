import { lookup } from "node:dns/promises";
import { isIP } from "node:net";

export const MAX_BYTES = 500_000;
export const MAX_CHARS = 6_000;
const TIMEOUT_MS = 8_000;
const MAX_REDIRECTS = 3;

export type Resolver = (host: string) => Promise<string[]>;
export type FetchLike = (url: URL, init: RequestInit) => Promise<Response>;

const dnsResolver: Resolver = async (host) => (await lookup(host, { all: true })).map((a) => a.address);

export function isPrivateAddress(ip: string): boolean {
  const v = ip.toLowerCase();
  if (v.startsWith("::ffff:")) return isPrivateAddress(v.slice(7));
  if (isIP(v) === 4) {
    const [a, b] = v.split(".").map(Number);
    return a === 0 || a === 10 || a === 127 || a >= 224
      || (a === 169 && b === 254)
      || (a === 172 && b >= 16 && b <= 31)
      || (a === 192 && b === 168)
      || (a === 100 && b >= 64 && b <= 127);
  }
  return v === "::" || v === "::1" || /^f[cd]/.test(v) || /^fe[89ab]/.test(v) || v.startsWith("ff");
}

export async function assertPublicUrl(raw: string, resolve: Resolver = dnsResolver): Promise<URL> {
  const u = new URL(raw);
  if (u.protocol !== "https:") throw new Error("only https");
  if (u.username || u.password) throw new Error("credentials in url");
  if (u.port && u.port !== "443") throw new Error("only port 443");
  const host = u.hostname.replace(/^\[|\]$/g, "");
  const ips = isIP(host) ? [host] : await resolve(host);
  if (ips.length === 0 || ips.some(isPrivateAddress)) throw new Error("non-public address");
  return u;
}

export function htmlToText(html: string): string {
  return html
    .replace(/<(script|style|noscript|svg|template)\b[\s\S]*?<\/\1>/gi, " ")
    .replace(/<!--[\s\S]*?-->/g, " ")
    .replace(/<[^>]+>/g, " ")
    .replace(/&nbsp;/g, " ").replace(/&lt;/g, "<").replace(/&gt;/g, ">")
    .replace(/&quot;/g, '"').replace(/&#39;/g, "'").replace(/&amp;/g, "&")
    .replace(/\s+/g, " ")
    .trim();
}

async function readLimited(res: Response, max: number): Promise<string> {
  if (!res.body) return "";
  const reader = res.body.getReader();
  const chunks: Uint8Array[] = [];
  let total = 0;
  for (;;) {
    const { done, value } = await reader.read();
    if (done) break;
    total += value.length;
    if (total > max) { await reader.cancel(); break; }
    chunks.push(value);
  }
  return new TextDecoder().decode(Buffer.concat(chunks));
}

export async function fetchSourceText(
  raw: string,
  fetchImpl: FetchLike = (u, i) => fetch(u, i),
  resolve: Resolver = dnsResolver,
): Promise<string> {
  let next = raw;
  for (let hop = 0; hop <= MAX_REDIRECTS; hop++) {
    const url = await assertPublicUrl(next, resolve);
    const res = await fetchImpl(url, {
      redirect: "manual",
      signal: AbortSignal.timeout(TIMEOUT_MS),
      headers: { "user-agent": "CurioModeration/1.0", accept: "text/html,text/plain" },
    });
    if (res.status >= 300 && res.status < 400) {
      const loc = res.headers.get("location");
      if (!loc) return "";
      next = new URL(loc, url).toString();
      continue;
    }
    if (!res.ok) return "";
    const type = res.headers.get("content-type") ?? "";
    if (!/text\/html|text\/plain/i.test(type)) return "";
    const body = await readLimited(res, MAX_BYTES);
    const text = /html/i.test(type) ? htmlToText(body) : body.replace(/\s+/g, " ").trim();
    return text.slice(0, MAX_CHARS);
  }
  return "";
}
