package org.example.Network.TCPCommand;

/**
 * TCP command representing a color option available for selection.
 *
 * This command contains information about a specific color option including its index,
 * color code, and human-readable color name. It is used during the color selection phase
 * to present available colors to players.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class ColorOptionCommand extends TCPCommand {
    /** The index of the color option */
    private final int index;
    /** The color code (e.g., "r", "g", "b", "y") */
    private final String colorCode;
    /** The human-readable color name (e.g., "red", "green", "blue", "yellow") */
    private final String colorName;

    /**
     * Constructs a new ColorOptionCommand with the specified index and color code.
     *
     * @param index the index of the color option
     * @param colorCode the color code (e.g., "r", "g", "b", "y")
     */
    public ColorOptionCommand(int index, String colorCode) {
        super("COLOR_OPTION");
        this.index = index;
        this.colorCode = colorCode;
        this.colorName = getColorName(colorCode);
    }

    /**
     * Serializes the command to a string representation.
     *
     * @return the serialized command string in format "COLOR_OPTION index colorCode colorName"
     */
    @Override
    public String serialize() {
        return "COLOR_OPTION " + index + " " + colorCode + " " + colorName;
    }

    /**
     * Converts a color code to its human-readable name.
     *
     * @param colorCode the color code to convert
     * @return the human-readable color name, or the original colorCode if not recognized
     */
    private String getColorName(String colorCode) {
        return switch (colorCode) {
            case "r" -> "red";
            case "g" -> "green";
            case "b" -> "blue";
            case "y" -> "yellow";
            default -> colorCode;
        };
    }
}