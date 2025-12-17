package com.sndonecker.rokbot.capture;

import java.awt.AWTException;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GetImage {

    public static String captureScreenshot(int width, int height, int xOffset, int yOffset) {
        try {
            // Get the local graphics environment
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();

            // Get the screen devices
            var screenDevices = ge.getScreenDevices();
            if (screenDevices.length < 2) {
                System.out.println("There is no second monitor connected.");
                return null;
            }

            // Get the bounds of the second monitor
            Rectangle secondMonitorBounds = screenDevices[1].getDefaultConfiguration().getBounds();
            System.out.println(secondMonitorBounds);

            // Calculate the center of the second monitor and apply the offset
            int centerX = secondMonitorBounds.x + (secondMonitorBounds.width / 2) - (width / 2) + xOffset;
            int centerY = secondMonitorBounds.y + (secondMonitorBounds.height / 2) - (height / 2) + yOffset;

            // Ensure the screenshot fits within the bounds of the second monitor
            if (centerX < secondMonitorBounds.x || centerY < secondMonitorBounds.y ||
                centerX + width > secondMonitorBounds.x + secondMonitorBounds.width ||
                centerY + height > secondMonitorBounds.y + secondMonitorBounds.height) {
                return null;
            }

            // Create a filename based on the current date and time
            DateTimeFormatter dtf = DateTimeFormatter.ofPattern("MM-dd_HH-mm");
            String timestamp = LocalDateTime.now().format(dtf);
            String fileName = timestamp + ".png";
            String directoryPath = "rokbot\\src\\main\\resources\\Screenshots";
            File directory = new File(directoryPath);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            File screenshotFile = new File(directory, fileName);

            // Create a Robot instance
            Robot robot = new Robot();

            // Define the area for the screenshot based on the calculated center and offset
            Rectangle captureArea = new Rectangle(centerX, centerY, width, height);

            // Capture the screenshot
            BufferedImage screenFullImage = robot.createScreenCapture(captureArea);

            // Save the screenshot to a file
            ImageIO.write(screenFullImage, "png", screenshotFile);

            // Return the full path of the screenshot
            return screenshotFile.getAbsolutePath(); 
            
        } catch (AWTException | IOException ex) {
            System.out.println("Error capturing screen: " + ex.getMessage());
            return null;
        }
    }
}
