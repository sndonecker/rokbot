package com.sndonecker.rokbot.experimental;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.io.IOException;

public class TestScrape {
    
    // The target URL to scrape
    String url = "https://www.appgamer.com/rise-of-kingdoms/answers/82760-in-rok-which-following-armaments-ca";

    public static void main(String[] args) {
        TestScrape scraper = new TestScrape();
        
        System.out.println("Attempting to scrape URL: " + scraper.url);
        
        String htmlContent = scraper.scrapeHtml();
        
        System.out.println("\n--- Scraping Result ---");
        if (htmlContent != null) {
            System.out.println("Scraping Successful. Showing first 500 characters:");
            // Print only the first 500 characters for a concise output
            System.out.println(htmlContent.substring(0, Math.min(htmlContent.length(), 500)) + "...");
        } else {
            System.out.println("Failed to scrape HTML content.");
            System.out.println("Check the error log above for details (e.g., 403 Forbidden).");
        }
        System.out.println("-----------------------");
    }

    /**
     * Scrapes the HTML content from the URL defined in the class field.
     * Includes a User-Agent header to bypass common 403 Forbidden blocks.
     * @return The HTML content as a single String, or null if an error occurs.
     */
    public String scrapeHtml() {
        StringBuilder content = new StringBuilder();
        BufferedReader reader = null;
        
        try {
            // 1. Create a URL object
            URL website = new URL(this.url);
            
            // 2. Open a connection
            URLConnection connection = website.openConnection();
            
            // 🌟 Crucial Fix for 403 Error 🌟
            // Set a User-Agent header to mimic a standard web browser (Chrome in this case).
            connection.setRequestProperty(
                "User-Agent", 
                "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36"
            );
            connection.setRequestProperty(
                "Accept", 
                "text/html,application/xhtml+xml,application/xml;q=0.9,image/webp,*/*;q=0.8"
            );
            connection.setRequestProperty(
                "Accept-Language", 
                "en-US,en;q=0.5"
            );
            connection.setRequestProperty(
                "Accept-Encoding", 
                "gzip, deflate, br" // Note: Handling gzip requires additional code, see point 3
            );
            connection.setRequestProperty(
                "Connection", 
                "keep-alive"
            );
            
            // 3. Wrap the connection's input stream in a BufferedReader
            reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            
            String line;
            // 4. Read each line from the stream and append it to the StringBuilder
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n"); // Append newline for readability
            }
            
        } catch (IOException e) {
            // Handle network or I/O errors (like the 403 Forbidden)
            System.err.println("An error occurred while scraping the URL: " + e.getMessage());
            // It's often helpful to keep the stack trace for debugging
            e.printStackTrace();
            return null; // Return null on failure
        } finally {
            // 5. Ensure the BufferedReader is closed
            if (reader != null) {
                try {
                    reader.close();
                } catch (IOException e) {
                    // Ignore error on close
                }
            }
        }
        
        return content.toString();
    }
}