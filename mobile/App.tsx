import { useEffect, useState } from "react";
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
  Alert,
} from "react-native";
import { StatusBar } from "expo-status-bar";
import {
  useAudioRecorder,
  useAudioRecorderState,
  RecordingPresets,
  setAudioModeAsync,
  requestRecordingPermissionsAsync,
} from "expo-audio";
import * as Speech from "expo-speech";
import { askGemini, sendVoice } from "./api";

export default function App() {
  const [message, setMessage] = useState("");
  const [reply, setReply] = useState("");
  const [loading, setLoading] = useState(false);

  const recorder = useAudioRecorder(RecordingPresets.HIGH_QUALITY);
  const recorderState = useAudioRecorderState(recorder);
  const gravando = recorderState.isRecording;

  useEffect(() => {
    (async () => {
      const perm = await requestRecordingPermissionsAsync();
      if (!perm.granted) {
        Alert.alert("Microfone", "Preciso da permissao do microfone pra te ouvir.");
      }
      await setAudioModeAsync({ allowsRecording: true, playsInSilentMode: true });
    })();
  }, []);

  function falar(texto: string) {
    Speech.stop();
    Speech.speak(texto, { language: "pt-BR" });
  }

  async function handleSend() {
    if (!message.trim()) return;
    setLoading(true);
    setReply("");
    try {
      const resposta = await askGemini(message);
      setReply(resposta);
      falar(resposta);
    } catch (e) {
      setReply("Deu ruim ao falar com o backend. Confere o backend e o cloudflared.");
    } finally {
      setLoading(false);
    }
  }

  async function toggleGravacao() {
    if (gravando) {
      await recorder.stop();
      const uri = recorder.uri;
      if (!uri) return;
      setLoading(true);
      setReply("");
      try {
        const resposta = await sendVoice(uri);
        setReply(resposta);
        falar(resposta);
      } catch (e) {
        setReply("Deu ruim ao enviar o audio. Confere o backend e o cloudflared.");
      } finally {
        setLoading(false);
      }
    } else {
      setReply("");
      await recorder.prepareToRecordAsync();
      recorder.record();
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

        <TouchableOpacity
          style={[styles.mic, gravando && styles.micOn]}
          onPress={toggleGravacao}
          disabled={loading}
        >
          <Text style={styles.micText}>{gravando ? "Parar" : "Falar"}</Text>
        </TouchableOpacity>
        <Text style={styles.hint}>
          {gravando
            ? "Ouvindo... toque pra parar e enviar"
            : "Toque pra falar com o aJEnt"}
        </Text>

        <View style={styles.divider} />

        <TextInput
          style={styles.input}
          placeholder="ou digite aqui..."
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
          <Text style={styles.buttonText}>Enviar</Text>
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
  container: {
    flexGrow: 1,
    justifyContent: "center",
    alignItems: "center",
    padding: 24,
  },
  title: { fontSize: 44, fontWeight: "700", color: "#e6edf5" },
  subtitle: { fontSize: 15, color: "#8aa0b6", marginBottom: 24 },
  mic: {
    width: 140,
    height: 140,
    borderRadius: 70,
    backgroundColor: "#3b82f6",
    alignItems: "center",
    justifyContent: "center",
  },
  micOn: { backgroundColor: "#ef4444" },
  micText: { color: "#fff", fontSize: 22, fontWeight: "700" },
  hint: { color: "#8aa0b6", fontSize: 14, marginTop: 14, textAlign: "center" },
  divider: {
    height: 1,
    backgroundColor: "#1d2d3d",
    alignSelf: "stretch",
    marginVertical: 24,
  },
  input: {
    alignSelf: "stretch",
    borderWidth: 1,
    borderColor: "#223246",
    backgroundColor: "#111c2b",
    borderRadius: 14,
    padding: 16,
    color: "#e6edf5",
    fontSize: 16,
    minHeight: 52,
  },
  button: {
    alignSelf: "stretch",
    backgroundColor: "#24405f",
    borderRadius: 14,
    padding: 14,
    alignItems: "center",
    marginTop: 10,
  },
  buttonDisabled: { opacity: 0.5 },
  buttonText: { color: "#dbe6f2", fontSize: 16, fontWeight: "600" },
  replyBox: {
    alignSelf: "stretch",
    backgroundColor: "#16202e",
    borderRadius: 14,
    padding: 18,
    marginTop: 18,
    borderWidth: 1,
    borderColor: "#1d2d3d",
  },
  replyText: { color: "#d7e2ee", fontSize: 16, lineHeight: 23 },
});
