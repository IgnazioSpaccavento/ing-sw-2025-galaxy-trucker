package org.example.Network.TCPCommand;

import org.example.Network.Client.TCPClient;

public abstract class TCPCommand {
    protected final String command;

    protected TCPCommand(String command) {
        this.command = command;
    }

    public String getCommand() {return command;}
    public abstract String serialize();
}
