package org.example.Network.Server;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.RequestHandlers.ClientRequest;

/**
 * VirtualServer defines the remote interface for all server implementations (RMI, TCP, etc.)
 * in the Galaxy Trucker multiplayer system.
 *
 * This interface exposes all the remote methods that clients can invoke to interact with the game server,
 * including game state queries, player actions, and registration for updates. All methods throw RemoteException
 * to support distributed communication.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public interface VirtualServer extends Remote {
    /**
     * Returns a snapshot of the current game state for the specified player.
     *
     * @param gameName the name of the game session
     * @param playerNickname the nickname of the player requesting the snapshot
     * @return a GameStateSnapshot representing the current state for the player
     * @throws RemoteException if there are communication issues
     */
    GameStateSnapshot getGameSnapshot(String gameName, String playerNickname) throws RemoteException;

    /**
     * Creates a new client request to be processed by the server.
     *
     * @param gameName the name of the game session
     * @param request the client request to process
     * @throws RemoteException if there are communication issues
     */
    void createNewRequest(String gameName, ClientRequest request) throws RemoteException;

    /**
     * Connects a new client to the server.
     *
     * @param client the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     * @throws IllegalAccessException if the client cannot be connected
     */
    void connect(VirtualView client) throws RemoteException, IllegalAccessException;

    /**
     * Returns the set of all active game names.
     *
     * @return a set of active game names
     * @throws RemoteException if there are communication issues
     */
    java.util.Set<String> getActiveGames() throws RemoteException;

    /**
     * Returns the set of available colors for a game.
     *
     * @param gameName the name of the game session
     * @return a set of available color codes
     * @throws RemoteException if there are communication issues
     */
    java.util.Set<String> getAvailableColors(String gameName) throws RemoteException;

    // --- Player Actions ---

    /** Activates a battery component at the specified coordinates. */
    void activate(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Chooses a battery component at the specified coordinates. */
    void chooseBattery(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Adds cargo of the specified color to a cargo hold at the given coordinates. */
    void addCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException;
    /** Books a component for the player. */
    void bookComponent(String gameName, String nickname) throws RemoteException;
    /** Chooses a cabin component at the specified coordinates. */
    void chooseCabine(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Chooses a double engine component at the specified coordinates. */
    void chooseDoubleEngine(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Chooses a planet to land on by its index. */
    void choosePlanet(String gameName, String nickname, int indexOfPlanet) throws RemoteException;
    /** Declares a double cannon at the specified coordinates. */
    void declareDoubleCannon(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Draws a card from the adventure deck. */
    void drawCard(String gameName, String nickname) throws RemoteException;
    /** Leaves the current component selection. */
    void leaveComponent(String gameName, String nickname) throws RemoteException;
    /** Passes the current turn or action. */
    void pass(String gameName, String nickname) throws RemoteException;
    /** Picks a deck of cards by its index. */
    void pickDeck(String gameName, String nickname, int deckIndex) throws RemoteException;
    /** Places a component on the ship at the specified coordinates. */
    void putComponent(String gameName, String nickname, int row, int col) throws RemoteException;
    /** Marks the player as ready for the current phase. */
    void ready(String gameName, String nickname) throws RemoteException;
    /** Removes a battery component at the specified coordinates. */
    void removeBattery(String gameName, String nickname, int x, int y) throws RemoteException;
    /** Removes cargo of the specified color from a cargo hold at the given coordinates. */
    void removeCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException;
    /** Rotates the currently selected component clockwise by 90 degrees. */
    void shiftComponent(String gameName, String nickname) throws RemoteException;
    /** Starts the game session. */
    void startGame(String gameName, String nickname) throws RemoteException;
    /** Takes a component from the available component pool. */
    void takeComponent(String gameName, String nickname) throws RemoteException;
    /** Takes a previously booked component by its index. */
    void takeBookedComponent(String gameName, String nickname, int index) throws RemoteException;
    /** Rolls dice to determine an outcome. */
    void throwDices(String gameName, String nickname) throws RemoteException;
    /** Takes an uncovered component by its index. */
    void takeUncoveredComponent(String gameName, String nickname, int index) throws RemoteException;

    // --- Update Registration ---

    /**
     * Registers a client for game state updates.
     *
     * @param gameName the name of the game session
     * @param view the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     */
    void registerForUpdates(String gameName, VirtualView view) throws RemoteException;

    /**
     * Unregisters a client from game state updates.
     *
     * @param gameName the name of the game session
     * @param view the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     */
    void unregisterFromUpdates(String gameName, VirtualView view) throws RemoteException;

    /**
     * Finishes the ship construction for the player at the specified position.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param position the position in the race where the player finishes
     * @throws RemoteException if there are communication issues
     */
    void finishShip(String gameName, String nickname, int position) throws RemoteException;

    /**
     * Returns the list of uncovered components for the specified game.
     *
     * @param gameName the name of the game session
     * @return a list of uncovered ComponentData
     * @throws RemoteException if there are communication issues
     */
    List<ComponentData> getUncoveredComponents(String gameName) throws RemoteException;
}