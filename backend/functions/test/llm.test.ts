import { describe, it, expect } from "vitest";
import { classify, parseVerdict, MODEL, type MessagesClient } from "../src/llm";

const recordingFake = (reply: string): { client: MessagesClient; lastModel: () => string } => {
  let modelUsed = "";
  return {
    client: {
      messages: {
        create: async (args) => {
          modelUsed = args.model;
          return { content: [{ type: "text", text: reply }] };
        },
      },
    },
    lastModel: () => modelUsed,
  };
};

const fake = (reply: string | Error): MessagesClient => ({
  messages: {
    create: async () => {
      if (reply instanceof Error) throw reply;
      return { content: [{ type: "text", text: reply }] };
    },
  },
});

const input = { themeId: "space", title: "t", body: "b", pageText: "" };
const good = '{"offensive":false,"spam":false,"risky_advice":false,"factual_claim":true,"source_supports":"da","reason":"ok"}';

describe("llm", () => {
  it("uses current model constant claude-haiku-5-5", async () => {
    expect(MODEL).toBe("claude-haiku-5-5");
    const rec = recordingFake(good);
    await classify(rec.client, input);
    expect(rec.lastModel()).toBe("claude-haiku-5-5");
  });

  it("parses valid JSON", async () => expect((await classify(fake(good), input))?.source_supports).toBe("da"));
  it("tolerates text around the JSON", () => expect(parseVerdict(`Iată:\n${good}\nGata.`)).not.toBeNull());
  it("invalid JSON", async () => expect(await classify(fake("nu știu"), input)).toBeNull());
  it("wrong enum", () => expect(parseVerdict(good.replace('"da"', '"yes"'))).toBeNull());
  it("missing key", () => expect(parseVerdict('{"offensive":false}')).toBeNull());
  it("API error", async () => expect(await classify(fake(new Error("529")), input)).toBeNull());
  it("long reason is cut to 200", () =>
    expect(parseVerdict(good.replace('"ok"', `"${"a".repeat(500)}"`))?.reason.length).toBe(200));
});
