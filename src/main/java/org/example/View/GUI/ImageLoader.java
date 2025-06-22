//package org.example.View.GUI;
//
//import java.io.InputStream;
//
//import javafx.scene.image.Image;
//import javafx.scene.image.ImageView;
//
//public class ImageLoader {
//
//    public static Image loadImage(String imagePath) {
//        if (imagePath == null || imagePath.trim().isEmpty()) {
//            return null;
//        }
//
//        try {
//            String resourcePath = imagePath.startsWith("/") ? imagePath.substring(1) : imagePath;
//
//            InputStream inputStream = ImageLoader.class.getClassLoader().getResourceAsStream(resourcePath);
//            if (inputStream != null) {
//                return new Image(inputStream);
//            } else {
//                System.err.println("Could not find image resource: " + resourcePath);
//                return null;
//            }
//        } catch (Exception e) {
//            System.err.println("Error loading image " + imagePath + ": " + e.getMessage());
//            return null;
//        }
//    }
//
//    public static ImageView createImageView(String imagePath, double fitWidth, double fitHeight) {
//        Image image = loadImage(imagePath);
//        if (image == null) {
//            return null;
//        }
//
//        ImageView imageView = new ImageView(image);
//        imageView.setFitWidth(fitWidth);
//        imageView.setFitHeight(fitHeight);
//        imageView.setPreserveRatio(true);
//        imageView.setSmooth(true);
//
//        return imageView;
//    }
//
//    public static ImageView createImageView(String imagePath, double fitWidth, double fitHeight, boolean preserveRatio) {
//        Image image = loadImage(imagePath);
//        if (image == null) {
//            return null;
//        }
//
//        ImageView imageView = new ImageView(image);
//        imageView.setFitWidth(fitWidth);
//        imageView.setFitHeight(fitHeight);
//        imageView.setPreserveRatio(preserveRatio);
//        imageView.setSmooth(true);
//
//        return imageView;
//    }
//
//    public static ImageView createPlaceholderImageView(double fitWidth, double fitHeight) {
//        ImageView placeholder = new ImageView();
//        placeholder.setFitWidth(fitWidth);
//        placeholder.setFitHeight(fitHeight);
//        placeholder.setStyle("-fx-background-color: lightgray; -fx-border-color: darkgray; -fx-border-width: 1;");
//
//        return placeholder;
//    }
//}