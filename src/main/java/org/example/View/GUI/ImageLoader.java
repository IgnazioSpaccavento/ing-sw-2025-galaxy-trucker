package org.example.View.GUI;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

/**
 * Utility class for loading and creating ImageView objects from image resources.
 *
 * This class provides static methods to load images from the application's resources
 * and create properly configured ImageView objects with specified dimensions.
 * It includes error handling for missing or corrupted image files.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ImageLoader {

    /**
     * Creates an ImageView from an image resource with specified dimensions.
     *
     * This method loads an image from the specified path, creates an ImageView with
     * the given width and height, and configures it to preserve aspect ratio.
     * If the image cannot be loaded, an error message is printed and null is returned.
     *
     * @param imagePath the path to the image resource (relative to the classpath)
     * @param width the desired width of the ImageView
     * @param height the desired height of the ImageView
     * @return the created ImageView, or null if the image could not be loaded
     */
    public static ImageView createImageView(String imagePath, double width, double height) {
        try {
            java.net.URL imageUrl = ImageLoader.class.getResource(imagePath);

            if (imageUrl == null) {
                System.err.println("Image resource not found: " + imagePath);
                return null;
            }

            Image image = new Image(imageUrl.toExternalForm(), width, height, true, true);

            if (image.isError()) {
                System.err.println("Error loading image: " + imagePath);
                return null;
            }

            ImageView imageView = new ImageView(image);
            imageView.setFitWidth(width);
            imageView.setFitHeight(height);
            imageView.setPreserveRatio(true);

            return imageView;

        } catch (Exception e) {
            System.err.println("Exception loading image " + imagePath + ": " + e.getMessage());
            return null;
        }
    }
}