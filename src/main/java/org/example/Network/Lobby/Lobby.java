package org.example.Network.Lobby;

import org.example.Main.*;
import org.example.Network.Client.VirtualView;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Lobby {
    private static final Map<String, ServerManager> games = new ConcurrentHashMap<>();

    public static synchronized void createNew(String roomName) {
        games.put(roomName, new ServerManager());
    }

    public static synchronized ServerManager getExisting(String roomName) {
        return games.get(roomName);
    }

    public static synchronized void remove(String roomName) {
        games.remove(roomName);
    }

    public static synchronized Set<String> getActiveGames() {
        return games.keySet();
    }
}
