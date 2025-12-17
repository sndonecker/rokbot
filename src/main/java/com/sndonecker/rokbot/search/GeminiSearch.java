package com.sndonecker.rokbot.search;

import com.google.genai.Client;
import com.google.genai.types.Content;
import com.google.genai.types.GenerateContentConfig;
import com.google.genai.types.GenerateContentResponse;
import com.google.genai.types.Part;
import com.google.genai.types.Tool;
import com.google.genai.types.GoogleSearch; 

import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;

public class GeminiSearch {

    private final Client client;
    private static final String MODEL_NAME = "gemini-2.5-flash";

    public GeminiSearch() {
        // Client automatically finds GEMINI_API_KEY environment variable.
        this.client = new Client(); 
    }

    // Method to get the correct answer using Gemini with Google Search tool
    public String getCorrectAnswer(LinkedList<String> testInfo) {
        if (testInfo == null || testInfo.size() < 2) {
            return "Error: Invalid test format (needs question and at least one option).";
        }

        // Question is first line, options follow
        String question = testInfo.get(0);
        List<String> options = testInfo.subList(1, testInfo.size());
        
        // Specific prompt formatting for RoK quiz
        String enhancedQuestion = "Rise of Kingdoms Quiz: " + question;
        
        String optionsString = String.join(", ", options);
        String prompt = String.format(
            "QUESTION: %s\n\nOPTIONS: %s",
            enhancedQuestion, optionsString
        );

        // Set config for Google Search tool
        GenerateContentConfig config = GenerateContentConfig.builder()
                .tools(Arrays.asList(Tool.builder()
                    .googleSearch(GoogleSearch.builder().build()).build()))
                        
                // Specify system instructions to focus on RoK quiz answers
                .systemInstruction(Content.builder().parts(Arrays.asList(Part.builder().text(
                                    "You are an expert for the 'Rise of Kingdoms' (RoK) quiz game. " +
                                    "Use Google Search to find the correct, factual answer to the question, " + 
                                    "focusing specifically on RoK quiz answers, technology trees, or game mechanics. " +
                                    "Your response MUST contain **only** the text of the single correct option " +
                                    "from the provided list. Do not include any other commentary, formatting, or prefixes.")
                                    .build())).build()).build();

        // Call the API and handle response
        try {
            Content content = Content.builder()
                .parts(Arrays.asList(Part.builder().text(prompt).build()))
                .build();

            GenerateContentResponse response = client.models.generateContent(
                MODEL_NAME, 
                content, 
                config
            );
            
            // Return the model's response text directly
            return response.text().trim();

        } catch (Exception e) {
            // Provide a clear error if the API call fails
            return "API Error: " + e.getMessage();
        }
    }
}
