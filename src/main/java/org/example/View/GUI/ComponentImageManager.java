package org.example.View.GUI;

import org.example.Network.DTO.Component.ComponentData;

import javafx.scene.image.ImageView;

/**
 * Manager class for handling component images in the GUI.
 *
 * This class provides static methods to create ImageView objects for different
 * component types, handle component rotations, and manage image paths based on
 * component data. It also provides symbol representations for components.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ComponentImageManager {

    /**
     * Creates an ImageView for a component with default settings.
     *
     * @param componentData the component data containing type and ID information
     * @param width the desired width of the ImageView
     * @param height the desired height of the ImageView
     * @return the created ImageView, or null if the component cannot be displayed
     */
    public static ImageView getImageForComponent(ComponentData componentData, double width, double height) {
        return getImageForComponent(componentData, width, height, 0, null);
    }

    /**
     * Creates an ImageView for a component with rotation.
     *
     * @param componentData the component data containing type and ID information
     * @param width the desired width of the ImageView
     * @param height the desired height of the ImageView
     * @param rotationDegrees the rotation angle in degrees
     * @return the created ImageView, or null if the component cannot be displayed
     */
    public static ImageView getImageForComponent(ComponentData componentData, double width, double height, int rotationDegrees) {
        return getImageForComponent(componentData, width, height, rotationDegrees, null);
    }

    /**
     * Creates an ImageView for a component with rotation and player color.
     *
     * This method creates an ImageView for the specified component, applying rotation
     * and player color if applicable. For cabins, the player color determines the
     * specific image used.
     *
     * @param componentData the component data containing type and ID information
     * @param width the desired width of the ImageView
     * @param height the desired height of the ImageView
     * @param rotationDegrees the rotation angle in degrees
     * @param playerColor the player color for cabin components (e.g., "red", "blue")
     * @return the created ImageView, or null if the component cannot be displayed
     */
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

    /**
     * Determines the image path for a component based on its type and player color.
     *
     * For cabins (ID 0), the image path depends on the player color. For other components,
     * the path is based on the component ID. Only components with IDs 1-156 are supported.
     *
     * @param componentData the component data containing type and ID information
     * @param playerColor the player color for cabin components
     * @return the image path for the component, or null if not supported
     */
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

    /**
     * Returns a Unicode symbol representing the component type.
     *
     * This method provides a visual symbol for each component type that can be used
     * in text-based displays or as fallback when images are not available.
     *
     * @param componentData the component data containing type information
     * @return a Unicode symbol representing the component type, or "?" if unknown
     */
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