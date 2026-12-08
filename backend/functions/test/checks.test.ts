import { describe, it, expect } from "vitest";
import { basicChecks, findPersonalData, isCnp, personalDataCheck, rateCheck, type Post } from "../src/checks";

const post = (o: Partial<Post> = {}): Post => ({
  kind: "thread", themeId: "space", title: "Olympus Mons", body: "Cel mai înalt vulcan.", authorUid: "u1", ...o,
});

describe("basicChecks", () => {
  it("accepts a normal thread", () => expect(basicChecks(post()).ok).toBe(true));
  it("rejects a short title", () => expect(basicChecks(post({ title: "ab" })).ok).toBe(false));
  it("ignores title length for replies", () => expect(basicChecks(post({ kind: "reply", title: "" })).ok).toBe(true));
  it("rejects an empty body", () => expect(basicChecks(post({ body: "   " })).ok).toBe(false));
  it("rejects a body over 2000", () => expect(basicChecks(post({ body: "x".repeat(2001) })).ok).toBe(false));
  it("rejects http links", () => expect(basicChecks(post({ sourceUrl: "http://nasa.gov" })).ok).toBe(false));
  it("rejects javascript: links", () => expect(basicChecks(post({ sourceUrl: "javascript:alert(1)" })).ok).toBe(false));
  it("accepts https links", () => expect(basicChecks(post({ sourceUrl: "https://nasa.gov/mars" })).ok).toBe(true));
});

describe("rateCheck", () => {
  it("allows the 10th post", () => expect(rateCheck(10).ok).toBe(true));
  it("blocks the 11th post", () => expect(rateCheck(11).ok).toBe(false));
});

describe("personal data", () => {
  it.each([
    ["an e-mail address", "Scrie-mi la ana.pop@gmail.com", ["email"]],
    ["a Romanian mobile number", "Sună-mă: 0722 123 456", ["telefon"]],
    ["a mobile number without spaces", "0722123456", ["telefon"]],
    ["a mobile number with +40", "+40 722-123-456", ["telefon"]],
    ["a Timișoara landline", "Telefon 0256 123 456", ["telefon"]],
    ["a foreign number", "Call +44 20 7946 0958", ["telefon"]],
    ["a valid CNP", "CNP 1800101221144", ["cnp"]],
    ["several kinds at once", "ana@x.ro sau 0722123456", ["email", "telefon"]],
  ] as const)("finds %s", (_name, text, kinds) => {
    expect(findPersonalData(text)).toEqual(kinds);
  });

  it.each([
    "Olympus Mons are 22 km înălțime.",
    "Soarele are 4,6 miliarde de ani, adică 4.600.000.000.",
    "Distanța medie e 384400 km, iar Venus e la 0.723 UA de Soare.",
    "Pictat în 1889, inventar 1993.132.",
    "Un număr lung care nu e CNP: 1800101221145.",
    "Temperatura ajunge la +40 °C.",
    "Vezi https://science.nasa.gov/mars/facts",
  ])("does not flag ordinary text: %s", (text) => {
    expect(findPersonalData(text)).toEqual([]);
  });

  it("checks the CNP control digit and date", () => {
    expect(isCnp("1800101221144")).toBe(true);
    expect(isCnp("2961231350016")).toBe(true);
    expect(isCnp("1800101221145")).toBe(false);
    expect(isCnp("1801301221144")).toBe(false);
  });

  it("looks at the title too, and names what it found", () => {
    const r = personalDataCheck(post({ title: "Sunați la 0722123456", body: "Detalii în privat." }));
    expect(r).toEqual({ ok: false, reason: "Conține date personale (telefon)", code: "personal_data" });
  });
});
