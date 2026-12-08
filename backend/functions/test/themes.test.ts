import { readFileSync } from "node:fs";
import { join } from "node:path";
import { describe, it, expect } from "vitest";
import { THEMES, themeInfo } from "../src/themes";

const CONTENT = join(__dirname, "..", "..", "..", "app", "src", "main", "assets", "content");

describe("themes", () => {
  it.each(Object.keys(THEMES))("%s matches the app's content file", (id) => {
    const json = JSON.parse(readFileSync(join(CONTENT, `${id}.json`), "utf8"));
    expect(THEMES[id].name).toBe(json.theme.name);
    expect(THEMES[id].topics).toEqual(json.subcategories.map((s: { name: string }) => s.name));
  });

  it("unknown ids, including object built-ins, are not themes", () => {
    expect(themeInfo("football")).toBeNull();
    expect(themeInfo("toString")).toBeNull();
    expect(themeInfo("space")?.name).toBe("Spațiu");
  });
});
