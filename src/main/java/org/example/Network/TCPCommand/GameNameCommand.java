package org.example.Network.TCPCommand;

public class GameNameCommand extends TCPCommand{
    public GameNameCommand() {
        super("GAME_NAME");
    }

    @Override
    public String serialize() {
        return "GAME_NAME";
    }
}
