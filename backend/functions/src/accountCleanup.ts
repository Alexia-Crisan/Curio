export type PostRef = { path: string; status: string };
export type CleanupPlan = { deletePaths: string[]; anonymizePaths: string[] };

export function planCleanup(uid: string, posts: PostRef[]): CleanupPlan {
  const deletePaths: string[] = [`users/${uid}`, `moderationUsage/${uid}`];
  const anonymizePaths: string[] = [];
  for (const p of posts) {
    if (p.status === "approved") anonymizePaths.push(p.path);
    else deletePaths.push(p.path);
  }
  return { deletePaths, anonymizePaths };
}

export const ANONYMOUS = { authorUid: "deleted", authorName: "Utilizator șters" } as const;
