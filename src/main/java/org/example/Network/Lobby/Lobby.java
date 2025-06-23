package org.example.Network.Lobby;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.example.Main.ServerManager;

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
        Set<String> activeGames = new HashSet<>(games.keySet());
        return activeGames;
    }
}
