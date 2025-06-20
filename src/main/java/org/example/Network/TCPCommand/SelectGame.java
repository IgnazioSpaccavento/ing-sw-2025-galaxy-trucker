package org.example.Network.TCPCommand;

public class SelectGame extends TCPCommand{
    public SelectGame(){
        super("SELECT_GAME");
    }

    @Override
    public String serialize() {
        return "SELECT_GAME";
    }
}
