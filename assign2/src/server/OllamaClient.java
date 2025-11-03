package server;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.stream.Collectors;

public class OllamaClient {

    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";
    private static final String MODEL = "llama3"; // ou outro modelo disponível

    public static String getResponse(String prompt) {
        try {
            URL url = new URL(OLLAMA_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setDoOutput(true);
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");

            String jsonInput = String.format(
                    "{\"model\":\"%s\",\"prompt\":\"%s\",\"stream\":false}",
                    MODEL, prompt.replace("\"", "\\\"")
            );

            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonInput.getBytes());
            }

            try (BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()))) {
                StringBuilder responseBuilder = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.contains("\"response\":")) {
                        int start = line.indexOf("\"response\":") + 11;
                        int end = line.lastIndexOf("\"");
                        String response = line.substring(start, end).trim();
                        return response;
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("❌ Failed to connect to Ollama: " + e.getMessage());
        }
        return "Bot: Sorry, I'm currently unavailable.";
    }

    public static String sendPrompt(String model, String prompt) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL("http://localhost:11434/api/generate").openConnection();
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setDoOutput(true);

        String json = String.format("{\"model\": \"%s\", \"prompt\": \"%s\", \"stream\": false}", model, prompt);
        try (OutputStream os = conn.getOutputStream()) {
            os.write(json.getBytes());
        }

        InputStream responseStream = conn.getInputStream();
        String responseJson = new BufferedReader(new InputStreamReader(responseStream))
                .lines()
                .collect(Collectors.joining("\n"));

        JsonObject jsonObject = JsonParser.parseString(responseJson).getAsJsonObject();
        return jsonObject.get("response").getAsString();
    }
}
