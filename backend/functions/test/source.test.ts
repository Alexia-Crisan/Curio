import { describe, it, expect } from "vitest";
import { isPrivateAddress, assertPublicUrl, fetchSourceText, htmlToText, MAX_CHARS } from "../src/source";

const publicDns = async () => ["93.184.216.34"];
const res = (body: string, init: { status?: number; type?: string; location?: string } = {}) =>
  new Response(init.status && init.status >= 300 && init.status < 400 ? null : body, {
    status: init.status ?? 200,
    headers: { "content-type": init.type ?? "text/html", ...(init.location ? { location: init.location } : {}) },
  });

describe("isPrivateAddress", () => {
  it.each(["127.0.0.1", "10.1.2.3", "172.16.0.1", "192.168.1.1", "169.254.169.254", "100.64.0.1", "0.0.0.0", "::1", "fd00::1", "fe80::1", "::ffff:127.0.0.1"])(
    "%s is private", (ip) => expect(isPrivateAddress(ip)).toBe(true));
  it.each(["93.184.216.34", "8.8.8.8", "2606:4700::1111"])("%s is public", (ip) => expect(isPrivateAddress(ip)).toBe(false));
});

describe("assertPublicUrl", () => {
  it("refuses http", async () => expect(assertPublicUrl("http://nasa.gov", publicDns)).rejects.toThrow());
  it("refuses other ports", async () => expect(assertPublicUrl("https://nasa.gov:8443", publicDns)).rejects.toThrow());
  it("refuses a name that resolves to metadata", async () =>
    expect(assertPublicUrl("https://evil.example", async () => ["169.254.169.254"])).rejects.toThrow());
  it("refuses an IP literal in a private range", async () => expect(assertPublicUrl("https://10.0.0.1/", publicDns)).rejects.toThrow());
  it("accepts a public https url", async () => expect((await assertPublicUrl("https://nasa.gov/x", publicDns)).hostname).toBe("nasa.gov"));
});

describe("fetchSourceText", () => {
  it("returns plain text from html", async () => {
    const t = await fetchSourceText("https://nasa.gov", async () => res("<html><script>x()</script><p>Olympus&nbsp;Mons</p></html>"), publicDns);
    expect(t).toBe("Olympus Mons");
  });
  it("blocks a redirect to a private address", async () => {
    let calls = 0;
    const f = async () => { calls++; return res("", { status: 302, location: "https://internal.example/" }); };
    const dns = async (h: string) => (h === "internal.example" ? ["10.0.0.5"] : ["93.184.216.34"]);
    await expect(fetchSourceText("https://nasa.gov", f, dns)).rejects.toThrow();
    expect(calls).toBe(1);
  });
  it("ignores non-text content", async () =>
    expect(await fetchSourceText("https://nasa.gov/a.pdf", async () => res("%PDF", { type: "application/pdf" }), publicDns)).toBe(""));
  it("returns empty on 404", async () =>
    expect(await fetchSourceText("https://nasa.gov", async () => res("nope", { status: 404 }), publicDns)).toBe(""));
  it(`caps the text at ${MAX_CHARS} chars`, async () =>
    expect((await fetchSourceText("https://nasa.gov", async () => res("a ".repeat(20000), { type: "text/plain" }), publicDns)).length).toBeLessThanOrEqual(MAX_CHARS));
  it("htmlToText drops comments and styles", () => expect(htmlToText("<style>p{}</style><!-- x --><b>Da</b>")).toBe("Da"));
});
