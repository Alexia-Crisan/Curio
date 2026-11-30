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
