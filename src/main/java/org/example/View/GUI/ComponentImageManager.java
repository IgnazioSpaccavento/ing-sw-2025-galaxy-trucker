package org.example.View.GUI;

import org.example.Network.DTO.Component.ComponentData;

import javafx.scene.image.ImageView;

public class ComponentImageManager {

    public static ImageView getImageForComponent(ComponentData componentData, double width, double height) {
        return getImageForComponent(componentData, width, height, 0, null);
    }

    public static ImageView getImageForComponent(ComponentData componentData, double width, double height, int rotationDegrees) {
        return getImageForComponent(componentData, width, height, rotationDegrees, null);
    }

    public static ImageView getImageForComponent(ComponentData componentData, double width, double height, int rotationDegrees, String playerColor) {
        if (componentData == null) {
            return null;
        }

        String type = componentData.getType();

        if (componentData.getId() < 0 || ("Empty".equals(type) || "NotPlaceble".equals(type))) {
            return null;
        }

        try {
            String imagePath = getImagePath(componentData, playerColor);
            if (imagePath != null) {
                ImageView imageView = ImageLoader.createImageView(imagePath, width, height);
                if (imageView != null) {
                    if (rotationDegrees != 0) {
                        imageView.setRotate(rotationDegrees);
                    }
                    return imageView;
                } else {
                    System.err.println("Failed to load image for component ID: " + componentData.getId() + ", path: " + imagePath);
                }
            }

        } catch (Exception e) {
            System.err.println("Error loading image for component " + componentData.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public static String getImagePath(ComponentData componentData, String playerColor) {
        if (componentData == null) {
            return null;
        }

        if (componentData.getId() == 0 && "Cabine".equals(componentData.getType())) {
            String color = (playerColor != null && !playerColor.isBlank()) ? playerColor.toLowerCase() : "blue";
            
            String cabinImageName = switch (color) {
                case "blue" -> "33.jpg";
                case "green" -> "34.jpg";
                case "red" -> "52.jpg";
                case "yellow" -> "61.jpg";
                default -> "c_0.jpg";
            };
            
            return "/images/" + cabinImageName;
        }

        int id = componentData.getId();
        if (id > 0 && id <= 156) {
            return "/images/" + id + ".jpg";
        } else {
            if (id != 0) {
                System.err.println("Component ID out of range: " + id + " (expected 1-156)");
            }
            return null;
        }
    }

    public static String getComponentSymbol(ComponentData componentData) {
        if (componentData == null) {
            return "?";
        }

        String type = componentData.getType();
        if (type == null) {
            return "?";
        }

        return switch (type) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡️";
            case "StructuralModules" -> "⚙️";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            default -> "⚙️";
        };
    }
}