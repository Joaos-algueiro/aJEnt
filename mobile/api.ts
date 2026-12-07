import axios from "axios";

const BASE_URL = "https://tail-greatest-bids-duck.trycloudflare.com/api/gemini";

export const api = axios.create({ baseURL: BASE_URL, timeout: 120000 });

export async function askGemini(message: string): Promise<string> {
  const { data } = await api.post("/ask", { message });
  return data.reply;
}

export async function sendVoice(uri: string): Promise<string> {
  const form = new FormData();
  form.append("audio", { uri, name: "fala.m4a", type: "audio/mp4" } as any);
  const { data } = await api.post("/voice", form);
  return data.reply;
}
