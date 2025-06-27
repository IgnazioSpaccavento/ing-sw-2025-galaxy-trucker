package org.example.Network.TCPCommand;


public class ColorSelectionStart extends TCPCommand {
    public ColorSelectionStart() {
        super("COLOR_SELECTION_START");
    }

    @Override
    public String serialize() {
        return "COLOR_SELECTION_START";
    }
}
