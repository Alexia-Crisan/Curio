# Forum data model (Firestore)

| Path | Fields | Who writes |
| --- | --- | --- |
| `users/{uid}` | `displayName` (≤30), `themes: string[]`, `role: "user" \| "moderator"`, `createdAt` | the user (role always "user"); moderators set by hand in the console |
| `threads/{id}` | `themeId`, `authorUid`, `authorName`, `title` (3–120), `body` (1–2000), `sourceUrl?` (https, ≤500), `status`, `moderation?: {reason, sourceSupports, by, at}`, `reportCount`, `replyCount`, `createdAt`, `editedAt?` | the author creates and edits with `status: "pending"`; moderators and the server change `status` and `moderation` |
| `threads/{id}/replies/{id}` | `authorUid`, `authorName`, `body`, `sourceUrl?`, `status`, `moderation?`, `reportCount`, `createdAt`, `editedAt?` | same as threads |
| `reports/{id}` | `reporterUid`, `path` (e.g. `threads/abc` or `threads/abc/replies/xyz`), `reason`, `createdAt` | any signed-in user; read only by moderators |

`status` is one of `pending`, `approved`, `rejected`, `needs_review`.
Timestamps are `serverTimestamp()` when written from the app.

## Queries the app may run (each needs the filter shown, or the rules refuse it)

| Screen | Query |
| --- | --- |
| Forum, one theme | `threads` where `themeId == X` and `status == "approved"` order by `createdAt desc` |
| My posts | `threads` where `authorUid == me` order by `createdAt desc` |
| Thread replies | `threads/{id}/replies` where `status == "approved"` order by `createdAt asc`, plus a second query where `authorUid == me` |
| Moderator queue | `threads` where `status == "needs_review"` order by `createdAt asc` (moderators only) |

## Server-side moderation (A5)

- Functions in `backend/functions` (region europe-west3) moderate every thread/reply whose `status` becomes `pending` or whose content changes while pending.
- They write `status` (`approved` | `rejected` | `needs_review`) and `moderation: { reason, sourceSupports, by: "auto" | "reports", at }`. Moderators from the app write `by: "<their uid>"`.
- `reason` is a short Romanian text the app shows to the author when `status == "rejected"`.
- `replyCount` on a thread = number of approved replies (kept by `countReplies`).
- `reportCount` is incremented by `onReport`; at 3 distinct reporters an approved post goes to `needs_review`.
- Deleting a thread deletes its replies (`cleanupThread`).
- The app must NOT write `replyCount` or `reportCount` after creation (create them as 0).

## Account privacy and deletion (A9)

- `users/{uid}` contains only `displayName` (1–40), `themes` (≤5), `role`, `createdAt`, plus `stats` written only by the server.
- E-mail addresses live ONLY in Firebase Authentication and are never stored in Firestore documents.
- `users/{uid}` documents are readable only by their owner and moderators.
- When an account is deleted, `onUserDeleted` (Auth trigger in region europe-west3) deletes `users/{uid}` and non-approved posts, and anonymizes approved posts and reports (`{ authorUid: "deleted", authorName: "Utilizator șters" }`).
