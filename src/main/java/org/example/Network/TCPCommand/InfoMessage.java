package org.example.Network.TCPCommand;

public class InfoMessage extends TCPCommand {
    private final String infoMessage;

    public InfoMessage(String infoMessage) {
        super("NOTIFICATION");
        this.infoMessage = infoMessage;
    }

    @Override
    public String serialize() {
        return "NOTIFICATION " + infoMessage;
    }
}