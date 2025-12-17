package com.sndonecker.rokbot.vision;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.protobuf.ByteString;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.LinkedList;
import java.util.Scanner;

public class VisionTextDetector {

    private final String apiKey;

    public VisionTextDetector(String apiKey) {
        this.apiKey = apiKey;
    }

    public LinkedList<String> detectText(String imagePath) throws IOException {
        String base64Image = encodeImage(imagePath);
        String response = sendRequest(base64Image);
        return parseResponse(response);
    }

    private String encodeImage(String filePath) throws IOException {
        ByteString imgBytes = ByteString.readFrom(new FileInputStream(filePath));
        return Base64.getEncoder().encodeToString(imgBytes.toByteArray());
    }

    private String sendRequest(String base64Image) throws IOException {
        JsonObject requestBody = buildRequestBody(base64Image);

        URL url = new URL(
            "https://vision.googleapis.com/v1/images:annotate?key=" + apiKey
        );
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("POST");
        connection.setRequestProperty(
            "Content-Type", "application/json; charset=UTF-8"
        );
        connection.setDoOutput(true);

        try (OutputStream os = connection.getOutputStream()) {
            os.write(requestBody.toString().getBytes(StandardCharsets.UTF_8));
        }

        try (Scanner scanner = new Scanner(connection.getInputStream())) {
            return scanner.useDelimiter("\\A").next();
        }
    }

    private JsonObject buildRequestBody(String base64Image) {
        JsonObject image = new JsonObject();
        image.addProperty("content", base64Image);

        JsonObject feature = new JsonObject();
        feature.addProperty("type", "TEXT_DETECTION");

        JsonArray features = new JsonArray();
        features.add(feature);

        JsonObject imageRequest = new JsonObject();
        imageRequest.add("image", image);
        imageRequest.add("features", features);

        JsonArray requests = new JsonArray();
        requests.add(imageRequest);

        JsonObject requestBody = new JsonObject();
        requestBody.add("requests", requests);

        return requestBody;
    }

    private LinkedList<String> parseResponse(String response) {
        LinkedList<String> lines = new LinkedList<>();

        JsonObject jsonResponse =
            JsonParser.parseString(response).getAsJsonObject();

        JsonArray textAnnotations = jsonResponse
            .getAsJsonArray("responses")
            .get(0).getAsJsonObject()
            .getAsJsonArray("textAnnotations");

        if (textAnnotations == null || textAnnotations.isEmpty()) {
            return lines;
        }

        String fullText = textAnnotations
            .get(0).getAsJsonObject()
            .get("description")
            .getAsString();

        for (String line : fullText.split("\n")) {
            lines.add(cleanText(line));
        }

        return lines;
    }

    private String cleanText(String line) {
        if (line.matches("^Q\\d+\\s+.*")) {
            line = line.replaceFirst("^Q\\d+\\s+", "");
        }
        if (line.matches("^[A-D]\\s+.*")) {
            line = line.replaceFirst("^[A-D]\\s+", "");
        }
        return line.trim();
    }
}
