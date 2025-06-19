package org.example.Network.TCPCommand;

import org.example.Network.Client.TCPClient;

public class ColorSelectionStart extends TCPCommand {
    public ColorSelectionStart() {
        super("COLOR_SELECTION_START");
    }

    @Override
    public String serialize() {
        return "COLOR_SELECTION_START";
    }
}
