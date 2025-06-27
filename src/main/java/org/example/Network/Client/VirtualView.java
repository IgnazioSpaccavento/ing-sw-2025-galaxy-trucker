package org.example.Network.Client;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface VirtualView extends Remote {
    /**
     * Associates a player with a specific nickname, color, and level.
     *
     * @param nick the nickname of the player to be associated
     * @param color the color chosen by the player
     * @param level the level or rank of the player
     * @throws RemoteException if a communication-related error occurs
     */
    void associatePlayer(String nick, String color, int level) throws RemoteException;
    /**
     * Prompts the user to choose a mode of operation for the game.
     *
     * @return an integer representing the chosen mode.
     * @throws RemoteException if a communication error occurs during the remote method call.
     */
    int chooseMode() throws RemoteException;
    /**
     * Sends a ping signal to verify the connection between the client and the server.
     *
     * @throws RemoteException if a remote communication error occurs during the operation
     */
    void ping() throws RemoteException;
    /**
     * Handles the reception of an error message.
     *
     * @param err the error message to be received
     * @throws RemoteException if a communication-related exception occurs
     */
    void receiveError(String err) throws RemoteException;
    /**
     * Receives a message from a remote source.
     *
     * @param message the message to be received
     * @throws RemoteException if a communication-related exception occurs during the
     *                         remote method call
     */
    void receiveMessage(String message) throws RemoteException;
    /**
     * Initiates the primary execution cycle or main process associated with the implementation.
     * This method is expected to handle and manage the overall interaction flow
     * between the VirtualView and its associated components or users.
     *
     * @throws RemoteException if a remote communication error occurs during execution.
     */
    void run() throws RemoteException;
    /**
     * Allows the selection of a color from a provided list of available colors.
     *
     * @param availableColors the list of colors available for selection
     * @return the selected color as a string
     * @throws RemoteException if a remote communication error occurs
     */
    String selectColor(List<String> availableColors) throws RemoteException;
    /**
     * Prompts the client to select a game from an available list of options.
     *
     * @return the name of the selected game as a String.
     * @throws RemoteException if a communication-related exception occurs during remote method execution.
     */
    String selectGame() throws RemoteException;
    /**
     * Prompts the user to select a name for the game.
     *
     * @return the selected name of the game as a String
     * @throws RemoteException if a remote communication error occurs
     */
    String selectGameName() throws RemoteException;
    /**
     * Prompts the user to select a level and returns the chosen level.
     * The specific implementation of how levels are presented
     * and selected is defined by the implementing class.
     *
     * @return the selected level as an integer
     * @throws RemoteException if a remote communication error occurs
     */
    int selectLevel() throws RemoteException;
    /**
     * Prompts the user to select or input a nickname during the game setup or interaction.
     *
     * @return the nickname chosen or input by the user.
     * @throws RemoteException if a remote invocation error occurs.
     */
    String selectNickname() throws RemoteException;
    /**
     * Prompts the user to select the number of players for the game.
     *
     * @return the selected number of players as an integer.
     * @throws RemoteException if a remote communication error occurs.
     */
    int selectPlayersNumber() throws RemoteException;
    /**
     * Sets the name of the game.
     *
     * @param gameName the name of the game to be set
     * @throws RemoteException if a remote communication error occurs
     */
    void setGameName(String gameName) throws RemoteException;
    /**
     * Notifies the implementing class that the game state has changed to a new state.
     *
     * @param newStateName the name of the new state of the game
     * @throws RemoteException if a remote communication error occurs
     */
    void onGameStateChanged(String newStateName) throws RemoteException;
    /**
     * Handles the action performed by a player during the game.
     *
     * @param playerNick the nickname of the player who performed the action
     * @param action the type of action performed by the player
     * @param details additional details about the player's action
     * @throws RemoteException if a remote communication error occurs
     */
    void onPlayerAction(String playerNick, String action, String details) throws RemoteException;
    /**
     * Notifies that a ship associated with the specified player has been updated.
     *
     * @param playerNick the nickname of the player whose ship has been updated
     * @throws RemoteException if a remote communication error occurs
     */
    void onShipUpdated(String playerNick) throws RemoteException;
    /**
     * Notifies the implementation that the game components have been updated.
     *
     * This method is triggered when there is a change in the underlying game model,
     * requiring the view to refresh or re-fetch component-related information to
     * reflect the updated state accurately.
     *
     * @throws RemoteException if a communication error occurs during the remote method call.
     */
    void onComponentsUpdated() throws RemoteException;
    /**
     * Updates and refreshes the current state of the view to reflect any changes or updates
     * in the associated data or application state. This ensures the displayed information
     * remains accurate and up-to-date.
     *
     * @throws RemoteException if a remote communication error occurs during the operation.
     */
    void refreshView() throws RemoteException;
}
