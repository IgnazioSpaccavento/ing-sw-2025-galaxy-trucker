package org.example.Network.Lobby;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.example.Main.ServerManager;

/**
 * Central lobby system for managing multiple game rooms in the Galaxy Trucker server.
 * 
 * This class provides a centralized registry for all active game sessions, allowing
 * clients to create new games, join existing ones, and view available rooms. The lobby
 * maintains a thread-safe collection of ServerManager instances, each representing
 * an active game session.
 * 
 * The lobby uses a ConcurrentHashMap to ensure thread safety when multiple clients
 * are simultaneously creating, joining, or viewing games. All public methods are
 * synchronized to prevent race conditions during lobby operations.
 * 
 * <p>Key features:</p>
 * <ul>
 *   <li>Game room creation and management</li>
 *   <li>Thread-safe access to active games</li>
 *   <li>Room cleanup and removal</li>
 *   <li>Active game listing</li>
 * </ul>
 * 
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class Lobby {
    /** Thread-safe map storing active game rooms with their associated ServerManager instances */
    private static final Map<String, ServerManager> games = new ConcurrentHashMap<>();

    /**
     * Creates a new game room with the specified name.
     * 
     * This method creates a new ServerManager instance for the game room and adds it
     * to the lobby's registry. The room becomes immediately available for players to join.
     * If a room with the same name already exists, it will be replaced with the new one.
     * 
     * @param roomName the unique name for the new game room
     * @throws IllegalArgumentException if roomName is null or empty
     */
    public static synchronized void createNew(String roomName) {
        if (roomName == null || roomName.trim().isEmpty()) {
            throw new IllegalArgumentException("Room name cannot be null or empty");
        }
        games.put(roomName, new ServerManager());
    }

    /**
     * Retrieves an existing game room by its name.
     * 
     * Returns the ServerManager instance associated with the specified room name.
     * If no room exists with the given name, this method returns null.
     * 
     * @param roomName the name of the game room to retrieve
     * @return the ServerManager instance for the room, or null if the room doesn't exist
     * @throws IllegalArgumentException if roomName is null
     */
    public static synchronized ServerManager getExisting(String roomName) {
        if (roomName == null) {
            throw new IllegalArgumentException("Room name cannot be null");
        }
        return games.get(roomName);
    }

    /**
     * Removes a game room from the lobby registry.
     * 
     * This method removes the specified game room and its associated ServerManager
     * from the lobby. The game session will be terminated and all connected players
     * will be disconnected. If the room doesn't exist, this method does nothing.
     * 
     * @param roomName the name of the game room to remove
     * @throws IllegalArgumentException if roomName is null
     */
    public static synchronized void remove(String roomName) {
        if (roomName == null) {
            throw new IllegalArgumentException("Room name cannot be null");
        }
        games.remove(roomName);
    }

    /**
     * Returns a set of all currently active game room names.
     * 
     * This method provides a snapshot of all active games in the lobby. The returned
     * set is a copy of the current room names, so modifications to the set will not
     * affect the lobby's internal state.
     * 
     * @return a Set containing the names of all active game rooms
     */
    public static synchronized Set<String> getActiveGames() {
        Set<String> activeGames = new HashSet<>(games.keySet());
        return activeGames;
    }
}
