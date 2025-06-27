package org.example.Network.TCPCommand;


public class ColorSelectionEnd extends TCPCommand{
    public ColorSelectionEnd(){
        super("COLOR_SELECTION_END");
    }

    @Override
    public String serialize() {
        return "COLOR_SELECTION_END";
    }
}
