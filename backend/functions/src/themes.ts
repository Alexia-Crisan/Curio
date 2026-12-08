// Theme names and topic names, copied from app/src/main/assets/content/*.json.
// test/themes.test.ts fails if this list and the app's content drift apart.
export type ThemeInfo = { id: string; name: string; topics: string[] };

export const THEMES: Record<string, ThemeInfo> = {
  space: {
    id: "space",
    name: "Spațiu",
    topics: ["Marte", "Luna", "Soarele", "Jupiter", "Saturn", "Venus", "Comete"],
  },
  art: {
    id: "art",
    name: "Artă",
    topics: [
      "Studiu pentru Bărbați la Asnières",
      "O duminică pe insula La Grande Jatte",
      "Dormitorul",
      "Secerișul",
      "Lan de grâu cu chiparoși",
      "Studiu de tânără femeie",
      "Cina cea de Taină",
    ],
  },
};

export function themeInfo(themeId: string): ThemeInfo | null {
  return Object.prototype.hasOwnProperty.call(THEMES, themeId) ? THEMES[themeId] : null;
}
