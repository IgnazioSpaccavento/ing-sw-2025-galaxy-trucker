package org.example.View.GUI;

import org.example.GameStartHelpers.CardLoader;

import javafx.scene.image.ImageView;

public class CardImageManager {

    public static ImageView getImageForCard(String cardName, double width, double height) {
        if (cardName == null || cardName.isEmpty()) {
            return null;
        }

        try {
            Integer cardId = CardLoader.getCardIdByName(cardName);
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                ImageView imageView = ImageLoader.createImageView(imagePath, width, height);
                if (imageView != null) {
                    return imageView;
                } else {
                    System.err.println("Failed to load image for card: " + cardName + ", path: " + imagePath);
                }
            } else {
                System.err.println("Could not find ID for card name: " + cardName);
            }
        } catch (Exception e) {
            System.err.println("Error loading image for card " + cardName + ": " + e.getMessage());
            e.printStackTrace();
        }

        // Return null if image cannot be loaded
        return null;
    }
} 