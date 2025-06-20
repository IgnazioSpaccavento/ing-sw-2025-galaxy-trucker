package org.example.Network.TCPCommand;

import org.example.Network.Client.TCPClient;

public class ColorSelectionEnd extends TCPCommand{
    public ColorSelectionEnd(){
        super("COLOR_SELECTION_END");
    }

    @Override
    public String serialize() {
        return "COLOR_SELECTION_END";
    }
}
