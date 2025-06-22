package org.example.View.GUI;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

public class ImageLoader {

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