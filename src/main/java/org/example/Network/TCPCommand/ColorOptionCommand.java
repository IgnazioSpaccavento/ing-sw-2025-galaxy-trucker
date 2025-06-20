package org.example.Network.TCPCommand;

public class ColorOptionCommand extends TCPCommand {
    private final int index;
    private final String colorCode;
    private final String colorName;

    public ColorOptionCommand(int index, String colorCode) {
        super("COLOR_OPTION");
        this.index = index;
        this.colorCode = colorCode;
        this.colorName = getColorName(colorCode);
    }

    @Override
    public String serialize() {
        return "COLOR_OPTION " + index + " " + colorCode + " " + colorName;
    }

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