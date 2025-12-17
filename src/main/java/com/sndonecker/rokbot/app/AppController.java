package com.sndonecker.rokbot.app;

import com.sndonecker.rokbot.capture.GetImage;
import com.sndonecker.rokbot.search.BingSearchScraper;
import com.sndonecker.rokbot.search.GeminiSearch;
import com.sndonecker.rokbot.testdata.TestQuestions;
import com.sndonecker.rokbot.vision.VisionTextDetector;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.IOException;
import java.util.LinkedList;

public class AppController {

    private boolean running = true;
    private boolean screenshotEnabled = false;
    private boolean textDetectionEnabled = false;

    private JFrame frame;
    private JLabel questionLabel;
    private JLabel resultLabel;
    private JLabel geminiLabel;

    private final BingSearchScraper bingScraper;
    private final GeminiSearch geminiSearch;
    private final VisionTextDetector visionDetector;

    private LinkedList<String> lastDetectedLines = new LinkedList<>();

    public AppController() {
        this.bingScraper = new BingSearchScraper();
        this.geminiSearch = new GeminiSearch();

        String visionApiKey = System.getenv("VISION_API_KEY");
        this.visionDetector = new VisionTextDetector(visionApiKey);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AppController().start());
    }

    public void start() {
        setupUI();
        setupKeyListener();
    }

    private void setupUI() {
        frame = new JFrame("RoK Quiz Assistant");
        frame.setSize(600, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new GridLayout(3, 1, 5, 5));

        questionLabel = createCenteredLabel("Question will be displayed here.");
        resultLabel = createCenteredLabel("Most occurred answer will be displayed here.");
        geminiLabel = createCenteredLabel("Gemini's answer will be displayed here.");

        frame.add(wrapWithPadding(questionLabel));
        frame.add(wrapWithPadding(resultLabel));
        frame.add(wrapWithPadding(geminiLabel));

        frame.setVisible(true);
    }

    private JLabel createCenteredLabel(String text) {
        JLabel label = new JLabel(text);
        label.setHorizontalAlignment(SwingConstants.CENTER);
        return label;
    }

    private JPanel wrapWithPadding(JLabel label) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(15, 20, 15, 20));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private void setupKeyListener() {
        frame.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_F1 -> runMainFlow();
                    case KeyEvent.VK_F5 -> rerunSearch();
                    case KeyEvent.VK_F9 -> shutdown();
                }
            }
        });
    }

    private void shutdown() {
        running = false;
        frame.dispose();
    }

    private void runMainFlow() {
        try {
            if (screenshotEnabled) {
                String screenshotPath = GetImage.captureScreenshot(
                        800, 240, 50, -35
                );

                if (textDetectionEnabled && screenshotPath != null) {
                    lastDetectedLines = visionDetector.detectText(screenshotPath);
                }
            }

            LinkedList<String> questionData = getQuestionSource();
            if (questionData == null || questionData.isEmpty()) {
                System.out.println("No question data available.");
                return;
            }

            runBingAnalysis(questionData);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void rerunSearch() {
        LinkedList<String> questionData = getQuestionSource();
        if (questionData == null || questionData.isEmpty()) {
            System.out.println("No question data available.");
            return;
        }

        runBingAnalysis(questionData);
    }

    private LinkedList<String> getQuestionSource() {
        if (!screenshotEnabled && !textDetectionEnabled) {
            return TestQuestions.getNextTest();
        }
        return new LinkedList<>(lastDetectedLines);
    }

    private void runBingAnalysis(LinkedList<String> test) {
        try {
            String question = test.get(0);
            String html = bingScraper.searchBing(question);
            LinkedList<Integer> occurrences =
                    bingScraper.analyzeResults(html, test);

            int maxIndex = 0;
            for (int i = 1; i < occurrences.size(); i++) {
                if (occurrences.get(i) > occurrences.get(maxIndex)) {
                    maxIndex = i;
                }
            }

            String mostOccurredAnswer = test.get(maxIndex + 1);
            String geminiAnswer = geminiSearch.getCorrectAnswer(test);

            SwingUtilities.invokeLater(() -> {
                questionLabel.setText("Question: " + question);
                resultLabel.setText("Most occurred answer: " + mostOccurredAnswer);
                geminiLabel.setText("Gemini's result: " + geminiAnswer);
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
