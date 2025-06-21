package org.example.Network.Lobby;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.example.Main.ServerManager;

public class Lobby {
    private static final Map<String, ServerManager> games = new ConcurrentHashMap<>();

    public static synchronized void createNew(String roomName) {
        System.out.println("DEBUG: Creating new game: " + roomName);
        games.put(roomName, new ServerManager());
        System.out.println("DEBUG: Games after creation: " + games.keySet());
    }

    public static synchronized ServerManager getExisting(String roomName) {
        System.out.println("DEBUG: Getting existing game: " + roomName + ", available: " + games.keySet());
        return games.get(roomName);
    }

    public static synchronized void remove(String roomName) {
        System.out.println("DEBUG: Removing game: " + roomName);
        games.remove(roomName);
    }

    public static synchronized Set<String> getActiveGames() {
        System.out.println("DEBUG: getActiveGames called, returning: " + games.keySet());
        // IMPORTANTE: Crea una copia indipendente del Set invece di restituire keySet()
        // Questo evita problemi di serializzazione RMI
        Set<String> activeGames = new HashSet<>(games.keySet());
        System.out.println("DEBUG: Created independent copy: " + activeGames);
        return activeGames;
    }
}
