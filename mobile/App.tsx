import { useState } from "react";
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  ActivityIndicator,
  ScrollView,
  StyleSheet,
  KeyboardAvoidingView,
  Platform,
} from "react-native";
import { StatusBar } from "expo-status-bar";
import { askGemini } from "./api";

export default function App() {
  const [message, setMessage] = useState("");
  const [reply, setReply] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSend() {
    if (!message.trim()) return;
    setLoading(true);
    setReply("");
    try {
      const resposta = await askGemini(message);
      setReply(resposta);
    } catch (e) {
      setReply(
        "Deu ruim ao falar com o backend. Confere se o backend e o cloudflared estao rodando."
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <KeyboardAvoidingView
      style={styles.flex}
      behavior={Platform.OS === "ios" ? "padding" : undefined}
    >
      <StatusBar style="light" />
      <ScrollView
        contentContainerStyle={styles.container}
        keyboardShouldPersistTaps="handled"
      >
        <Text style={styles.title}>aJEnt</Text>
        <Text style={styles.subtitle}>seu assistente pessoal</Text>

        <TextInput
          style={styles.input}
          placeholder="Fala com o aJEnt..."
          placeholderTextColor="#5f7187"
          value={message}
          onChangeText={setMessage}
          multiline
        />

        <TouchableOpacity
          style={[
            styles.button,
            (loading || !message.trim()) && styles.buttonDisabled,
          ]}
          onPress={handleSend}
          disabled={loading || !message.trim()}
        >
          <Text style={styles.buttonText}>
            {loading ? "Pensando..." : "Enviar"}
          </Text>
        </TouchableOpacity>

        {loading && (
          <ActivityIndicator color="#38bdf8" style={{ marginTop: 20 }} />
        )}

        {reply !== "" && (
          <View style={styles.replyBox}>
            <Text style={styles.replyText}>{reply}</Text>
          </View>
        )}
      </ScrollView>
    </KeyboardAvoidingView>
  );
}

const styles = StyleSheet.create({
  flex: { flex: 1, backgroundColor: "#0a1420" },
  container: { flexGrow: 1, justifyContent: "center", padding: 24, gap: 14 },
  title: {
    fontSize: 44,
    fontWeight: "700",
    color: "#e6edf5",
    textAlign: "center",
  },
  subtitle: {
    fontSize: 15,
    color: "#8aa0b6",
    textAlign: "center",
    marginBottom: 16,
  },
  input: {
    borderWidth: 1,
    borderColor: "#223246",
    backgroundColor: "#111c2b",
    borderRadius: 14,
    padding: 16,
    color: "#e6edf5",
    fontSize: 16,
    minHeight: 56,
  },
  button: {
    backgroundColor: "#3b82f6",
    borderRadius: 14,
    padding: 16,
    alignItems: "center",
  },
  buttonDisabled: { backgroundColor: "#24405f" },
  buttonText: { color: "#fff", fontSize: 17, fontWeight: "600" },
  replyBox: {
    backgroundColor: "#16202e",
    borderRadius: 14,
    padding: 18,
    marginTop: 10,
    borderWidth: 1,
    borderColor: "#1d2d3d",
  },
  replyText: { color: "#d7e2ee", fontSize: 16, lineHeight: 23 },
});
