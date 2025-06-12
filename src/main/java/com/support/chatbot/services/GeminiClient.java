package com.support.chatbot.services;

import okhttp3.*;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

public class GeminiClient {
    private static final String API_KEY = "AIzaSyCYFg_-FIinufDsRc6acZJe4dzl9oAjqRc";
    private static final String API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent";
    private final OkHttpClient client;

    public GeminiClient() {
        this.client = new OkHttpClient.Builder()
                .connectTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .build();
    }

    public String askGemini(String prompt) throws IOException {
        // Create the request body
        JSONObject textPart = new JSONObject().put("text", prompt);
        JSONArray parts = new JSONArray().put(textPart);
        JSONObject content = new JSONObject().put("parts", parts);
        JSONArray contents = new JSONArray().put(content);
        JSONObject requestBody = new JSONObject().put("contents", contents);

        // Create the HTTP request
        MediaType JSON = MediaType.parse("application/json; charset=utf-8");
        RequestBody body = RequestBody.create(JSON, requestBody.toString());

        Request request = new Request.Builder()
                .url(API_URL + "?key=" + API_KEY)
                .post(body)
                .build();

        // Execute the request
        try (Response response = client.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorMessage;
                switch (response.code()) {
                    case 503:
                        errorMessage = "Le service Gemini est temporairement indisponible. Veuillez réessayer dans quelques instants.";
                        break;
                    case 429:
                        errorMessage = "Limite de requêtes atteinte. Veuillez patienter quelques instants avant de réessayer.";
                        break;
                    case 401:
                        errorMessage = "Erreur d'authentification. Veuillez vérifier la configuration de l'API.";
                        break;
                    default:
                        errorMessage = "Erreur lors de la communication avec Gemini (Code: " + response.code() + ").";
                }
                throw new IOException(errorMessage);
            }

            ResponseBody responseBody = response.body();
            if (responseBody == null) {
                throw new IOException("Réponse vide du serveur");
            }

            // Parse the response
            String jsonData = responseBody.string();
            JSONObject json = new JSONObject(jsonData);

            String rawGeminiResponse = json.getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")
                    .trim();

            // Clean Markdown from the response before returning it
            return cleanMarkdown(rawGeminiResponse);
        }
    }

    /**
     * Simple utility to clean basic Markdown formatting for display.
     * This removes common Markdown symbols like **, *, -, #, and excess spaces.
     * For full Markdown rendering, consider a dedicated library.
     * @param markdownText The text containing Markdown.
     * @return Cleaned plain text.
     */
    private String cleanMarkdown(String markdownText) {
        if (markdownText == null || markdownText.isEmpty()) {
            return markdownText;
        }
        // Remove bold/italic markers (**text**, *text*)
        String cleanedText = markdownText.replaceAll("\\*\\*|\\*", "");
        // Remove list item markers (- ) or (* ) at the beginning of a line
        cleanedText = cleanedText.replaceAll("^[\\-\\*]\\s", "");
        // Remove header markers (#, ##, etc.) at the beginning of a line
        cleanedText = cleanedText.replaceAll("^#+\\s", "");
        // Remove extra spaces that might result from stripping Markdown
        cleanedText = cleanedText.replaceAll("\\s{2,}", " ");
        return cleanedText.trim();
    }

    public static void main(String[] args) throws IOException {
        String input = "Je ne peux pas me connecter au Wifi, que faire ?";
        GeminiClient client = new GeminiClient();
        String response = client.askGemini(input);
        System.out.println("Gemini (cleaned): " + response);
    }
}