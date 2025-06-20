package org.example.Network.TCPCommand;

public class ErrorMessage extends TCPCommand{
    private final String errorMessage;

    public ErrorMessage(String errorMessage) {
        super("ERROR");
        this.errorMessage = errorMessage;
    }

    @Override
    public String serialize() {
        return "ERROR" + errorMessage;
    }
}
