package com.sndonecker.rokbot.search;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedList;

public class BingSearchScraper {

    private OkHttpClient client;
    private String baseUrl = "https://www.bing.com/search?q=";

    public BingSearchScraper() {
        client = new OkHttpClient();
    }

    // Method to perform a Bing search and return the HTML content
    public String searchBing(String query) throws IOException {
        String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8.toString());
        String searchUrl = baseUrl + encodedQuery;

        System.out.println(searchUrl);
        Request request = new Request.Builder()
                .url(searchUrl)
                .get()
                .build();

        try (Response response = client.newCall(request).execute()) {
            return response.body().string();
        }
    }

    // Method to analyze Bing search results and tally occurrences of test answers
    public LinkedList<Integer> analyzeResults(String html, LinkedList<String> test) {
        Document doc = Jsoup.parse(html);
        
        // Select all main result blocks (li.b_algo is the container for a single result)
        Elements resultBlocks = doc.select("li.b_algo");

        LinkedList<String> urls = new LinkedList<>();

        // Tally counter for the test answers
        int[] counts = new int[test.size() - 1]; 

        // Iterate over the full result blocks
        for (Element block : resultBlocks) {
            // Extract the URL from the result block
            Element linkElement = block.selectFirst("h2 a");
            if (linkElement != null) {
                String url = linkElement.attr("href");
                urls.add(url);
            }
            
            // Extract and normalize the text content of the result block
            String resultText = normalizeText(block.text()); 

            for (int i = 1; i < test.size(); i++) {
                String answer = test.get(i);
                
                String normalizedAnswer = normalizeText(answer);
                if (resultText.contains(normalizedAnswer)) {
                    counts[i - 1]++;
                    break; 
                }
            }
        }
        
        System.out.println("URLs from the first page: " + urls.size());
        
        // Create a list to store occurrences and print results
        LinkedList<Integer> occurrences = new LinkedList<>();
        System.out.println("\nOccurrences of each option (counting one match per search result):");
        for (int i = 1; i < test.size(); i++) {
            System.out.println(test.get(i) + ": " + counts[i - 1] + " times");
            occurrences.add(counts[i - 1]);
        }

        return occurrences;
    }
    
    // Method to normalize text
    private String normalizeText(String text) {
        // Convert to lowercase
        text = text.toLowerCase(); 
        
        // Swap "number month" format (e.g., "5 june" -> "june 5")
        text = text.replaceAll("(\\d+)\\s+(\\w+)", "$2 $1"); 
        
        // Remove all non-alphanumeric characters, except spaces and hyphens
        text = text.replaceAll("[^a-z0-9\\s-]", ""); 
        
        // Reduce multiple spaces to a single space
        text = text.replaceAll("\\s+", " ");
        
        // Trim leading and trailing spaces
        return text.trim(); 
    }
    
}