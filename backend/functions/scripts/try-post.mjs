import { initializeApp } from "firebase-admin/app";
import { getFirestore, FieldValue } from "firebase-admin/firestore";

if (!process.env.FIRESTORE_EMULATOR_HOST) {
  console.error("Refusing to run: FIRESTORE_EMULATOR_HOST is not set.");
  process.exit(1);
}
initializeApp({ projectId: "demo-curio" });
const db = getFirestore();
const [title, body, sourceUrl] = process.argv.slice(2);
const ref = await db.collection("threads").add({
  themeId: "space", authorUid: "tester", authorName: "Tester",
  title, body, ...(sourceUrl ? { sourceUrl } : {}),
  status: "pending", reportCount: 0, replyCount: 0, createdAt: FieldValue.serverTimestamp(),
});
for (let i = 0; i < 40; i++) {
  await new Promise((r) => setTimeout(r, 1000));
  const d = (await ref.get()).data();
  if (d.status !== "pending") { console.log(d.status, JSON.stringify(d.moderation)); process.exit(0); }
}
console.log("still pending after 40 s");
