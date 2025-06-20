package org.example.Network.TCPCommand;

public class ActiveGamesStart extends TCPCommand{
    public ActiveGamesStart(){
        super("ACTIVE_GAMES_START");
    }

    @Override
    public String serialize(){
        return "ACTIVE_GAMES_START";
    }
}
