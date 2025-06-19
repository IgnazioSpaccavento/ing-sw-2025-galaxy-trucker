package org.example.Network.TCPCommand;

public class ModeSelection extends TCPCommand{
    public ModeSelection() {
        super("MODE_SELECTION");
    }

    @Override
    public String serialize() {
        return "MODE_SELECTION";
    }
}
