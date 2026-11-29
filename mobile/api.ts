import axios from "axios";

const BASE_URL = "https://astrology-supplied-pointing-respective.trycloudflare.com/api/gemini";

export const api = axios.create({ baseURL: BASE_URL, timeout: 60000 });

export async function askGemini(message: string): Promise<string> {
  const { data } = await api.post("/ask", { message });
  return data.reply;
}
