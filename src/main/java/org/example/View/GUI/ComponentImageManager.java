package org.example.View.GUI;

import org.example.Network.DTO.Component.ComponentData;

import javafx.scene.image.ImageView;

public class ComponentImageManager {

    public static ImageView getImageForComponent(ComponentData componentData, double width, double height) {
        if (componentData == null) {
            return null;
        }

        // Gestione componenti "vuoti" o non posizionabili
        String type = componentData.getType();
        int id = componentData.getId();
        if (id <= 0 || "Empty".equals(type) || "NotPlaceble".equals(type)) {
            // Non mostrare nulla e non loggare errori
            return null;
        }

        try {
            String imagePath = getImagePath(componentData);
            if (imagePath != null) {
                ImageView imageView = ImageLoader.createImageView(imagePath, width, height);
                if (imageView != null) {
                    return imageView;
                } else {
                    System.err.println("Failed to load image for component ID: " + componentData.getId() + ", path: " + imagePath);
                }
            }
            // Non loggare errori per id non valido

        } catch (Exception e) {
            System.err.println("Error loading image for component " + componentData.getId() + ": " + e.getMessage());
            e.printStackTrace();
        }

        return null;
    }

    public static String getImagePath(ComponentData componentData) {
        if (componentData == null) {
            return null;
        }

        // Costruisce il path direttamente dall'ID
        // Le immagini sono in /images/ e si chiamano 1.jpg, 2.jpg, etc.
        int id = componentData.getId();
        if (id > 0 && id <= 156) { // Assumendo che hai immagini da 1 a 156
            return "/images/" + id + ".jpg";
        } else {
            System.err.println("Component ID out of range: " + id + " (expected 1-156)");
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