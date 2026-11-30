export const MAX_POSTS_PER_DAY = 10;

export type Post = {
  kind: "thread" | "reply";
  themeId: string;
  title: string;
  body: string;
  sourceUrl?: string;
  authorUid: string;
};

export type CheckResult = { ok: true } | { ok: false; reason: string };

const fail = (reason: string): CheckResult => ({ ok: false, reason });

export function basicChecks(p: Post): CheckResult {
  if (p.kind === "thread") {
    const t = p.title.trim();
    if (t.length < 3 || t.length > 120) return fail("Titlul trebuie să aibă între 3 și 120 de caractere");
  }
  const b = p.body.trim();
  if (b.length < 1 || p.body.length > 2000) return fail("Textul trebuie să aibă între 1 și 2000 de caractere");
  if (p.sourceUrl !== undefined) {
    if (p.sourceUrl.length > 500 || !/^https:\/\/\S+$/.test(p.sourceUrl)) return fail("Sursa trebuie să fie un link https://");
  }
  return { ok: true };
}

export function rateCheck(count: number): CheckResult {
  return count > MAX_POSTS_PER_DAY ? fail("Ai atins limita de 10 postări pe zi") : { ok: true };
}
