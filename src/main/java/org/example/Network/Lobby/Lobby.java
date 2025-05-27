package org.example.Network.Lobby;

import org.example.Main.*;
import org.example.Network.Client.VirtualView;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class Lobby {
    private static final Map<String, ServerManager> games = new ConcurrentHashMap<>();

    public static ServerManager getOrCreate(String roomName, VirtualView client) {
        synchronized (games){
            return games.computeIfAbsent(roomName, name -> new ServerManager());
        }
    }

    public static ServerManager get(String roomName) {
        synchronized (games){
            return games.get(roomName);
        }
    }

    public static void remove(String roomName) {
        synchronized (games){
            games.remove(roomName);
        }
    }

    public static Set<String> getActiveGames() {
        synchronized (games){
            return games.keySet();
        }
    }
}
