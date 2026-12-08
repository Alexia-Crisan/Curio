export const MAX_POSTS_PER_DAY = 10;

export type Post = {
  kind: "thread" | "reply";
  themeId: string;
  title: string;
  body: string;
  sourceUrl?: string;
  authorUid: string;
  thread?: { title: string; body: string };
};

export type CheckResult = { ok: true } | { ok: false; reason: string; code: string };

const fail = (reason: string, code: string): CheckResult => ({ ok: false, reason, code });

export function basicChecks(p: Post): CheckResult {
  if (p.kind === "thread") {
    const t = p.title.trim();
    if (t.length < 3 || t.length > 120) return fail("Titlul trebuie să aibă între 3 și 120 de caractere", "invalid");
  }
  const b = p.body.trim();
  if (b.length < 1 || p.body.length > 2000) return fail("Textul trebuie să aibă între 1 și 2000 de caractere", "invalid");
  if (p.sourceUrl !== undefined) {
    if (p.sourceUrl.length > 500 || !/^https:\/\/\S+$/.test(p.sourceUrl)) return fail("Sursa trebuie să fie un link https://", "invalid");
  }
  return { ok: true };
}

export function rateCheck(count: number): CheckResult {
  return count > MAX_POSTS_PER_DAY ? fail("Ai atins limita de 10 postări pe zi", "rate_limit") : { ok: true };
}

export type PersonalData = "email" | "telefon" | "cnp";

const EMAIL = /[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(?:\.[A-Za-z0-9-]+)*\.[A-Za-z]{2,}/;
// Romanian mobile and landline numbers: 07xx xxx xxx, 02xx/03xx xxx xxx, with +40 or 0040 instead of the 0.
const PHONE_RO = /(?<![\d+])(?:\+40|0040|0)[\s.-]?[237]\d{2}[\s.-]?\d{3}[\s.-]?\d{3}(?!\d)/;
// Any other international number written with a + and at least 8 digits.
const PHONE_INTL = /(?<![\d\w])\+[1-9]\d{0,2}(?:[\s.-]?\d){7,12}(?!\d)/;
const CNP_CANDIDATE = /(?<!\d)[1-9]\d{12}(?!\d)/g;
const CNP_WEIGHTS = [2, 7, 9, 1, 4, 6, 3, 5, 8, 2, 7, 9];

/** True only for a 13-digit string with a valid date and a valid control digit. */
export function isCnp(s: string): boolean {
  if (!/^[1-9]\d{12}$/.test(s)) return false;
  const d = s.split("").map(Number);
  const month = d[3] * 10 + d[4];
  const day = d[5] * 10 + d[6];
  if (month < 1 || month > 12 || day < 1 || day > 31) return false;
  const sum = CNP_WEIGHTS.reduce((acc, w, i) => acc + w * d[i], 0);
  const control = sum % 11 === 10 ? 1 : sum % 11;
  return control === d[12];
}

/** Finds e-mail addresses, phone numbers and CNPs, without any AI. Returns the kinds found, each once. */
export function findPersonalData(text: string): PersonalData[] {
  const found: PersonalData[] = [];
  if (EMAIL.test(text)) found.push("email");
  if (PHONE_RO.test(text) || PHONE_INTL.test(text)) found.push("telefon");
  if ((text.match(CNP_CANDIDATE) ?? []).some(isCnp)) found.push("cnp");
  return found;
}

export function personalDataCheck(p: Post): CheckResult {
  const kinds = findPersonalData(`${p.title}\n${p.body}`);
  if (kinds.length === 0) return { ok: true };
  const names = kinds.map((k) => (k === "email" ? "e-mail" : k === "telefon" ? "telefon" : "CNP"));
  return fail(`Conține date personale (${names.join(", ")})`, "personal_data");
}
