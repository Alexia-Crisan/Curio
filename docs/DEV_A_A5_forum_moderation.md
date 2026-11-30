Project: Curio. Do NOT run git commands and do NOT change anything under app/.
1. Create backend/functions/ with package.json, tsconfig.json and vitest.config.ts exactly as specified.
2. From backend/functions run:
   npm install firebase-functions firebase-admin @anthropic-ai/sdk zod
   npm install -D typescript vitest @types/node
3. Apply the changes to backend/firebase.json, backend/firestore.indexes.json and the root .gitignore.
