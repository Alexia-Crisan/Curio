# Forum data model (Firestore)

| Path | Fields | Who writes |
| --- | --- | --- |
| `users/{uid}` | `displayName` (1–40), `themes: string[]` (≤5), `role: "user" \| "moderator"`, `createdAt`, `stats?: {threadsApproved, repliesApproved, updatedAt}` | the user (role always "user"); moderators set by hand in the console; `stats` only by the server |
| `threads/{id}` | `themeId`, `authorUid`, `authorName`, `title` (3–120), `body` (1–2000), `sourceUrl?` (https, ≤500), `status`, `moderation?: {reason, code, sourceSupports, by, at}`, `reportCount`, `replyCount`, `createdAt`, `editedAt?` | the author creates and edits with `status: "pending"`; moderators and the server change `status` and `moderation` |
| `threads/{id}/replies/{id}` | `authorUid`, `authorName`, `body`, `sourceUrl?`, `status`, `moderation?`, `reportCount`, `createdAt`, `editedAt?` | same as threads |
| `moderationUsage/{uid}` | `day` (UTC, `2027-01-05`), `checks` | only the server; no client can read it |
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
- `reportCount` is incremented by `onReport`; at every third report an approved post goes to `needs_review`, so after a moderator approves it again, three new reports are needed.
- An author gets at most 30 automatic checks a day, edits included. After that, posts wait for a moderator with the code `rate_limit` and the LLM is not called.
- If a counter changes while a post is being checked, the result is still written. If the text changes, the new text gets its own check.
- Deleting a thread deletes its replies (`cleanupThread`).
- The app must NOT write `replyCount` or `reportCount` after creation (create them as 0).

## Account privacy and deletion (A9)

- `users/{uid}` contains only `displayName` (1–40), `themes` (≤5), `role`, `createdAt`, plus `stats` written only by the server.
- E-mail addresses live ONLY in Firebase Authentication and are never stored in Firestore documents.
- `users/{uid}` documents are readable only by their owner and moderators.
- When an account is deleted, `onUserDeleted` (Auth trigger in region europe-west3) deletes `users/{uid}` and non-approved posts, and anonymizes approved posts and reports (`{ authorUid: "deleted", authorName: "Utilizator șters" }`).

## On-topic check, personal data and social counters (A7)

- The LLM gets the theme's name and topics (`functions/src/themes.ts`, kept equal to the app's content files by `test/themes.test.ts`); a reply is judged together with its thread's title and text. The verdict has `on_topic: "da" | "partial" | "nu"`: `nu` → `rejected` ("Nu ține de tema …"), `partial` → `needs_review`. Offensive text and spam are still checked first.
- E-mail addresses, phone numbers and valid CNPs in a title or text send the post to `needs_review` ("Conține date personale") **before** the LLM is called, so personal data never leaves Firebase.
- `moderation.code` is a stable code next to the Romanian `reason`, for the app to translate: `ok`, `offensive`, `spam`, `off_topic`, `partly_off_topic`, `risky_advice`, `no_source`, `source_unreadable`, `source_contradicts`, `source_partial`, `invalid`, `unknown_theme`, `rate_limit`, `personal_data`, `auto_failed`, `reported`, `manual` (a moderator's decision).
- `users/{uid}.stats.threadsApproved` and `stats.repliesApproved` = how many of the user's threads and replies are approved now. `threadStats` and `replyStats` recount them (a count query, so a repeated trigger cannot double-count) whenever a post becomes approved or stops being approved (edit, report, deletion). They use `update()`, so a deleted account is never re-created. Needs the two `(authorUid, status)` indexes.
- Clients can read their own `stats` but cannot write them (rules: create and update accept only the listed keys).
