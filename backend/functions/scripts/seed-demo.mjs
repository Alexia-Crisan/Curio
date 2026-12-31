// Demo data for the forum: 6 test accounts and a moderator, threads and replies on Space and Art,
// plus one post waiting for a moderator and one rejected post.
//
// Everything this script creates has an id that starts with "demo-", and every account
// uses an @curio.test address (.test is a reserved domain, it can never be a real inbox).
// Posts are written already moderated (status "approved", moderation.by = "seed"), so the
// LLM is never called and nothing is charged.
//
// Usage (from backend/functions):
//   Real project:  $env:GOOGLE_APPLICATION_CREDENTIALS="C:\keys\curio-admin.json"
//                  $env:DEMO_PASSWORD="<a password for the demo accounts>"
//                  node scripts/seed-demo.mjs --project curio-65354
//   Emulators:     $env:FIRESTORE_EMULATOR_HOST="127.0.0.1:8080"; $env:FIREBASE_AUTH_EMULATOR_HOST="127.0.0.1:9099"
//                  node scripts/seed-demo.mjs --project demo-curio
//   Remove it all: add --reset

import { initializeApp, applicationDefault } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { getFirestore, Timestamp } from "firebase-admin/firestore";

const args = process.argv.slice(2);
const projectArg = args.indexOf("--project");
const projectId = projectArg >= 0 ? args[projectArg + 1] : undefined;
const reset = args.includes("--reset");
const usingEmulator = Boolean(process.env.FIRESTORE_EMULATOR_HOST);

if (!projectId) {
  console.error("Refusing to run: pass --project curio-65354 (real) or --project demo-curio (emulators).");
  process.exit(1);
}
if (!usingEmulator && projectId !== "curio-65354") {
  console.error(`Refusing to run against "${projectId}" without the emulators.`);
  process.exit(1);
}
if (usingEmulator && !process.env.FIREBASE_AUTH_EMULATOR_HOST) {
  console.error("Set FIREBASE_AUTH_EMULATOR_HOST too, or the accounts would be created in the real project.");
  process.exit(1);
}
const password = process.env.DEMO_PASSWORD;
if (!reset && (!password || password.length < 8)) {
  console.error("Set DEMO_PASSWORD (at least 8 characters) in the terminal. It is never stored in the repo.");
  process.exit(1);
}

initializeApp(usingEmulator ? { projectId } : { projectId, credential: applicationDefault() });
const auth = getAuth();
const db = getFirestore();

const DAY = 24 * 60 * 60 * 1000;
const now = Date.now();
const at = (daysAgo, hour = 12, minute = 0) => {
  const d = new Date(now - daysAgo * DAY);
  d.setHours(hour, minute, 0, 0);
  return Timestamp.fromDate(d);
};
const seeded = (when) => ({ reason: "", code: "ok", sourceSupports: null, by: "seed", at: when });

export const USERS = [
  { uid: "demo-ana", name: "Ana M.", email: "ana@curio.test", themes: ["space"] },
  { uid: "demo-radu", name: "Radu T.", email: "radu@curio.test", themes: ["space", "art"] },
  { uid: "demo-ioana", name: "Ioana P.", email: "ioana@curio.test", themes: ["art"] },
  { uid: "demo-vlad", name: "Vlad C.", email: "vlad@curio.test", themes: ["space"] },
  { uid: "demo-mara", name: "Mara S.", email: "mara@curio.test", themes: ["art", "space"] },
  { uid: "demo-teo", name: "Teo D.", email: "teo@curio.test", themes: ["art"] },
  // Can approve and reject posts on the real project: run --reset after the presentation.
  { uid: "demo-moderator", name: "Moderator", email: "moderator@curio.test", themes: ["space", "art"], role: "moderator" },
];
const nameOf = (uid) => USERS.find((u) => u.uid === uid).name;

// status: approved unless stated. Replies: [author, text, daysAgo, hour, sourceUrl?]
export const THREADS = [
  {
    id: "demo-t01", theme: "space", author: "demo-ana", day: 9, hour: 19,
    title: "Cât de înalt e de fapt Olympus Mons?",
    body: "Am citit în aplicație că are aproape 22 km. Asta înseamnă de aproape trei ori Everestul? Mi se pare enorm pentru o planetă mai mică decât Pământul.",
    sourceUrl: "https://science.nasa.gov/mars/facts/",
    replies: [
      ["demo-vlad", "Da, cam 21–22 km față de baza lui. Pe Marte gravitația e mai mică și nu există plăci tectonice care să miște scoarța, așa că lava s-a tot adunat în același loc milioane de ani.", 9, 20],
      ["demo-radu", "Și e atât de lat încât, dacă ai sta pe el, nici n-ai vedea că ești pe un munte: panta e foarte lină.", 8, 9],
      ["demo-ana", "Wow, nu mă gândisem la asta. Mersi!", 8, 10],
    ],
  },
  {
    id: "demo-t02", theme: "space", author: "demo-vlad", day: 7, hour: 21,
    title: "Inelele lui Saturn vor dispărea?",
    body: "Am auzit că inelele lui Saturn se pierd încet, că materialul cade pe planetă. E adevărat sau e doar un titlu de presă?",
    replies: [
      ["demo-ana", "E adevărat, dar pe termen foarte lung: estimările vorbesc de sute de milioane de ani. Fenomenul se numește „ring rain”.", 7, 22, "https://science.nasa.gov/saturn/"],
      ["demo-mara", "Și în 2025 păreau să dispară pentru că le vedeam din profil, dar asta e doar perspectiva de pe Pământ.", 6, 8],
      ["demo-vlad", "Deci nu trebuie să mă grăbesc să le văd la telescop :)", 6, 9],
      ["demo-radu", "Totuși merită, chiar și cu un telescop mic se văd frumos.", 5, 18],
    ],
  },
  {
    id: "demo-t03", theme: "space", author: "demo-radu", day: 5, hour: 20,
    title: "Ce cometă se mai vede anul acesta?",
    body: "După cardurile despre comete m-am apucat să caut. Știe cineva o hartă sau o aplicație bună ca să găsesc comete vizibile cu binoclul?",
    replies: [
      ["demo-vlad", "Eu folosesc Stellarium, are și comete dacă actualizezi datele din setări.", 5, 21],
      ["demo-ana", "Contează mult să ieși din oraș. În Timișoara poluarea luminoasă le face aproape invizibile.", 4, 8],
    ],
  },
  {
    id: "demo-t04", theme: "space", author: "demo-teo", day: 3, hour: 13,
    title: "De ce vedem mereu aceeași față a Lunii?",
    body: "Am înțeles că Luna se rotește, dar atunci de ce nu vedem niciodată partea cealaltă?",
    replies: [
      ["demo-ana", "Pentru că o rotație în jurul axei durează exact cât o rotație în jurul Pământului. Se numește rotație sincronă și a apărut din cauza mareelor.", 3, 14],
      ["demo-teo", "Deci și Pământul ar ajunge la fel față de Lună, peste foarte mult timp?", 3, 15],
      ["demo-vlad", "Teoretic da, dar Soarele s-ar schimba mult înainte să se întâmple asta.", 2, 9],
    ],
  },
  {
    id: "demo-t05", theme: "art", author: "demo-ioana", day: 8, hour: 18,
    title: "Câte versiuni ale „Dormitorului” a pictat Van Gogh?",
    body: "Cardul spune că versiunea de la Art Institute of Chicago e una din mai multe. Câte sunt și prin ce diferă?",
    sourceUrl: "https://www.artic.edu/artworks/28560/the-bedroom",
    replies: [
      ["demo-teo", "Trei: prima e la Amsterdam (Muzeul Van Gogh), a doua la Chicago, a treia, mai mică, la Musée d'Orsay. Diferă culorile pereților și tablourile de pe perete.", 8, 20],
      ["demo-mara", "Mie îmi place că a pictat camera ca să sugereze odihnă, dar perspectiva e intenționat strâmbă.", 7, 11],
      ["demo-ioana", "Interesant, n-am observat perspectiva până acum. Mă uit din nou.", 7, 12],
    ],
  },
  {
    id: "demo-t06", theme: "art", author: "demo-teo", day: 6, hour: 17,
    title: "Punctele din „O duminică pe insula La Grande Jatte”",
    body: "Seurat a pictat tabloul doar din puncte mici de culoare. Cum de, de la distanță, culorile par amestecate?",
    replies: [
      ["demo-ioana", "Se numește pointilism: ochiul nostru amestecă punctele când le vedem de departe, deci amestecul se face în ochi, nu pe paletă.", 6, 19],
      ["demo-radu", "E un fel de ecran de telefon pictat de mână, cu pixeli :)", 5, 10],
      ["demo-teo", "Exact la asta mă gândeam!", 5, 11],
    ],
  },
  {
    id: "demo-t07", theme: "art", author: "demo-mara", day: 4, hour: 10,
    title: "Wheat Field with Cypresses: why cypresses?",
    body: "I found the card about this painting really interesting. Does anyone know why Van Gogh painted cypresses so often? I read that he compared them to Egyptian obelisks.",
    replies: [
      ["demo-ioana", "Da, într-o scrisoare către fratele lui spune că chiparoșii sunt frumoși ca liniile și proporțiile unui obelisc egiptean.", 4, 12],
      ["demo-teo", "Și i-a pictat mult cât a stat la Saint-Rémy, din fereastra azilului.", 3, 18],
    ],
  },
  {
    id: "demo-t08", theme: "art", author: "demo-radu", day: 2, hour: 20,
    title: "„Cina cea de Taină”: de ce s-a degradat atât de repede?",
    body: "Am văzut pe card că Leonardo a experimentat cu tehnica. Ce a făcut diferit?",
    replies: [
      ["demo-mara", "A pictat pe perete uscat cu tempera și ulei, nu în frescă pe tencuială udă. Așa putea lucra încet, dar vopseaua n-a aderat bine.", 2, 21],
    ],
  },
  // For the moderator queue: personal data, held before any LLM call.
  {
    id: "demo-t09", theme: "space", author: "demo-vlad", day: 1, hour: 16, status: "needs_review",
    moderation: { reason: "Conține date personale (telefon)", code: "personal_data" },
    title: "Vând telescop Dobson 8 inch",
    body: "Îl vând pentru că mă mut. Cine e interesat mă poate suna la 0700 000 000.",
    replies: [],
  },
  // For "My posts" of Radu: rejected as off topic.
  {
    id: "demo-t10", theme: "space", author: "demo-radu", day: 1, hour: 22, status: "rejected",
    moderation: { reason: "Nu ține de tema Spațiu", code: "off_topic" },
    title: "Meciul de aseară",
    body: "Ce gol a fost în minutul 90!",
    replies: [],
  },
];

async function upsertUser(u) {
  try {
    await auth.updateUser(u.uid, { email: u.email, password, displayName: u.name, emailVerified: true });
  } catch (e) {
    if (e.code !== "auth/user-not-found") throw e;
    await auth.createUser({ uid: u.uid, email: u.email, password, displayName: u.name, emailVerified: true });
  }
}

async function seed() {
  for (const u of USERS) {
    await upsertUser(u);
    await db.doc(`users/${u.uid}`).set({
      displayName: u.name, themes: u.themes, role: u.role ?? "user", createdAt: at(12, 9),
    });
  }

  const approvedThreads = {};
  const approvedReplies = {};
  for (const t of THREADS) {
    const status = t.status ?? "approved";
    const created = at(t.day, t.hour);
    const replies = t.replies.map(([author, body, day, hour, sourceUrl], i) => ({
      id: `demo-r${String(i + 1).padStart(2, "0")}`, author, body, created: at(day, hour), sourceUrl,
    }));
    const thread = {
      themeId: t.theme, authorUid: t.author, authorName: nameOf(t.author),
      title: t.title, body: t.body, status,
      moderation: t.moderation ? { ...seeded(created), ...t.moderation } : seeded(created),
      reportCount: 0, replyCount: status === "approved" ? replies.length : 0, createdAt: created,
      ...(t.sourceUrl ? { sourceUrl: t.sourceUrl } : {}),
    };
    await db.doc(`threads/${t.id}`).set(thread);
    if (status === "approved") approvedThreads[t.author] = (approvedThreads[t.author] ?? 0) + 1;
    for (const r of replies) {
      await db.doc(`threads/${t.id}/replies/${r.id}`).set({
        authorUid: r.author, authorName: nameOf(r.author), body: r.body,
        status: "approved", moderation: seeded(r.created), reportCount: 0, createdAt: r.created,
        ...(r.sourceUrl ? { sourceUrl: r.sourceUrl } : {}),
      });
      approvedReplies[r.author] = (approvedReplies[r.author] ?? 0) + 1;
    }
  }

  // The same numbers threadStats/replyStats would compute, so the forum badges work at once.
  for (const u of USERS) {
    await db.doc(`users/${u.uid}`).update({
      "stats.threadsApproved": approvedThreads[u.uid] ?? 0,
      "stats.repliesApproved": approvedReplies[u.uid] ?? 0,
      "stats.updatedAt": Timestamp.now(),
    });
  }
  const replyTotal = THREADS.reduce((n, t) => n + t.replies.length, 0);
  console.log(`Done: ${USERS.length} accounts, ${THREADS.length} threads, ${replyTotal} replies.`);
  console.log("Sign in with any of: " + USERS.map((u) => u.email).join(", "));
}

async function removeAll() {
  for (const t of THREADS) {
    const replies = await db.collection(`threads/${t.id}/replies`).listDocuments();
    for (const r of replies) await r.delete();
    await db.doc(`threads/${t.id}`).delete();
  }
  for (const u of USERS) {
    await db.doc(`users/${u.uid}`).delete();
    try { await auth.deleteUser(u.uid); } catch (e) { if (e.code !== "auth/user-not-found") throw e; }
  }
  console.log("Removed every demo account, thread and reply.");
}

await (reset ? removeAll() : seed());
