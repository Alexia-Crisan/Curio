import { SYSTEM_PROMPT, userMessage } from "./prompt";
import { VerdictSchema, type ModerationVerdict } from "./verdict";

export const MODEL = "claude-3-5-haiku-20241022";

export interface MessagesClient {
  messages: {
    create(args: {
      model: string;
      max_tokens: number;
      system: string;
      messages: { role: "user"; content: string }[];
    }): Promise<{ content: Array<{ type: string; text?: string }> }>;
  };
}

export type ClassifyInput = { themeId: string; title: string; body: string; pageText: string };

export function parseVerdict(text: string): ModerationVerdict | null {
  const start = text.indexOf("{");
  const end = text.lastIndexOf("}");
  if (start < 0 || end <= start) return null;
  try {
    const r = VerdictSchema.safeParse(JSON.parse(text.slice(start, end + 1)));
    return r.success ? r.data : null;
  } catch {
    return null;
  }
}

export async function classify(client: MessagesClient, input: ClassifyInput): Promise<ModerationVerdict | null> {
  try {
    const msg = await client.messages.create({
      model: MODEL,
      max_tokens: 400,
      system: SYSTEM_PROMPT,
      messages: [{ role: "user", content: userMessage(input.themeId, input.title, input.body, input.pageText) }],
    });
    const text = msg.content.filter((b) => b.type === "text").map((b) => b.text ?? "").join("");
    return parseVerdict(text);
  } catch {
    return null;
  }
}
