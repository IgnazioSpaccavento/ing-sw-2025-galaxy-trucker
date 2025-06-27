package org.example.View.GUI;

import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.List;

import org.example.Network.Client.RMIClient;
import org.example.Network.Client.VirtualView;
import org.example.View.ViewController;

/**
 * GUI implementation of the VirtualView interface for client-server communication.
 *
 * This class implements the VirtualView interface to handle client-server communication
 * through RMI. It delegates user interface operations to the GUIController and manages
 * player selections, game state updates, and error handling for the GUI client.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class GUIVirtualView implements VirtualView, Serializable {

    /** Serialization version ID */
    private static final long serialVersionUID = 1L;

    /** Reference to the main GUI controller */
    private transient GUIController guiController;
    /** Reference to the view controller */
    private transient ViewController viewController;
    /** RMI client for network communication */
    private final RMIClient rmiClient;

    /**
     * Constructs a new GUIVirtualView with the specified controller and RMI client.
     *
     * @param guiController the main GUI controller
     * @param rmiClient the RMI client for network communication
     */
    public GUIVirtualView(GUIController guiController, RMIClient rmiClient) {
        this.guiController = guiController;
        this.viewController = guiController;
        this.rmiClient = rmiClient;
    }

    /**
     * Associates a player with the specified nickname, color, and level.
     *
     * @param nick the player's nickname
     * @param color the player's color
     * @param level the player's level
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        guiController.displayMessage("Player associated: " + nick + " with color " + color + " and level " + level);
    }

    /**
     * Chooses the game mode (create new game or join existing game).
     *
     * @return the selected mode (1 for create, 2 for join)
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public int chooseMode() throws RemoteException {
        guiController.displayMessage("Server requested mode selection");

        int mode = guiController.selectedMode + 1;
        guiController.displayMessage("Using mode: " + (mode == 1 ? "Create new game" : "Join existing game"));
        return mode;
    }

    /**
     * Handles ping requests from the server.
     *
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void ping() throws RemoteException {
    }

    /**
     * Receives and displays error messages from the server.
     *
     * @param err the error message
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void receiveError(String err) throws RemoteException {
        guiController.displayError(err);
    }

    /**
     * Receives and displays messages from the server.
     *
     * @param message the message to display
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void receiveMessage(String message) throws RemoteException {
        guiController.displayMessage(message);
    }

    /**
     * Runs the virtual view (not used in GUI implementation).
     *
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void run() throws RemoteException {
    }

    /**
     * Selects a color from the available colors.
     *
     * This method tries to use cached color preferences, controller selections,
     * or falls back to a default color if none are available.
     *
     * @param availableColors list of available colors
     * @return the selected color code
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        guiController.displayMessage("Server requested color selection");

        if (availableColors != null && !availableColors.isEmpty()) {

            String savedColor = null;
            try {
                savedColor = GUIController.SELECTED_COLOR_CACHE;
            } catch (Exception e) {
                System.err.println("Could not access SELECTED_COLOR_CACHE: " + e.getMessage());
            }

            if (savedColor != null) {
                String colorCode = mapColorNameToCode(savedColor);
                if (colorCode != null && availableColors.contains(colorCode)) {
                    guiController.displayMessage("Server requested color selection (using static cache: " + savedColor + ")");
                    return colorCode;
                }
            }

            String controllerColor = guiController.getSelectedColor();

            if (controllerColor != null) {
                String colorCode = mapColorNameToCode(controllerColor);
                if (colorCode != null && availableColors.contains(colorCode)) {
                    guiController.displayMessage("Server requested color selection (using controller: " + controllerColor + ")");
                    return colorCode;
                }
            }

            String fallbackColor;
            if (availableColors.size() > 1 && availableColors.contains("r")) {
                fallbackColor = availableColors.stream()
                        .filter(color -> !"r".equals(color))
                        .findFirst()
                        .orElse(availableColors.get(0));
            } else {
                fallbackColor = availableColors.get(0);
            }

            String fallbackColorName = mapColorCodeToName(fallbackColor);
            guiController.displayMessage("Server requested color selection (using fallback: " + fallbackColorName + ")");
            return fallbackColor;
        }

        return "r";
    }

    /**
     * Maps a color name to its corresponding code.
     *
     * @param colorName the color name to map
     * @return the color code, or null if not found
     */
    private String mapColorNameToCode(String colorName) {
        if (colorName == null) return null;
        return switch (colorName) {
            case "red" -> "r";
            case "blue" -> "b";
            case "green" -> "g";
            case "yellow" -> "y";
            default -> null;
        };
    }

    /**
     * Maps a color code to its corresponding name.
     *
     * @param colorCode the color code to map
     * @return the color name, or "unknown" if not found
     */
    private String mapColorCodeToName(String colorCode) {
        if (colorCode == null) return "unknown";
        return switch (colorCode) {
            case "r" -> "red";
            case "b" -> "blue";
            case "g" -> "green";
            case "y" -> "yellow";
            default -> colorCode;
        };
    }

    /**
     * Selects a game to join.
     *
     * This method tries to use the RMI client's initial game name or the controller's
     * current game name, falling back to an error if none are available.
     *
     * @return the selected game name
     * @throws RemoteException if there's a network communication error or no game name is available
     */
    @Override
    public String selectGame() throws RemoteException {
        if (rmiClient != null && rmiClient.getInitialGameName() != null) {
            String gameName = rmiClient.getInitialGameName();
            guiController.displayMessage("Server requested game selection (using RMI client: " + gameName + ")");
            return gameName;
        }

        if (guiController.getCurrentGameName() != null) {
            String gameName = guiController.getCurrentGameName();
            guiController.displayMessage("Server requested game selection (using currentGameName: " + gameName + ")");
            return gameName;
        }

        guiController.displayError("No game name available for selection");
        throw new RemoteException("No game name available");
    }

    /**
     * Updates the controller reference.
     *
     * @param newController the new GUI controller
     */
    public void updateController(GUIController newController) {
        this.guiController = newController;
        this.viewController = newController;
    }

    /**
     * Selects a game name for creating a new game.
     *
     * This method tries to use the RMI client's initial game name or prompts the user
     * for input, falling back to a generated name if none are provided.
     *
     * @return the selected game name
     * @throws RemoteException if there's a network communication error
     */
    public String selectGameName() throws RemoteException {
        guiController.displayMessage("Server requested game name");
        if (rmiClient != null && rmiClient.getInitialGameName() != null && !rmiClient.getInitialGameName().isEmpty()) {
            guiController.displayMessage("Server requested game name (using RMIClient: " + rmiClient.getInitialGameName() + ")");
            return rmiClient.getInitialGameName();
        }
        String gameName = guiController.getUserInput("game name");
        if (gameName != null && !gameName.trim().isEmpty()) {
            guiController.displayMessage("Server requested game name (using input: " + gameName + ")");
            return gameName.trim();
        }
        guiController.displayError("No game name provided");
        return "Game" + System.currentTimeMillis() % 1000;
    }

    /**
     * Selects the game level.
     *
     * This method checks the controller's level button selections or prompts the user
     * for input, falling back to level 1 if an invalid level is provided.
     *
     * @return the selected level (1 or 2)
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public int selectLevel() throws RemoteException {
        guiController.displayMessage("Server requested level selection");

        if (guiController.level1Button != null && guiController.level1Button.isSelected()) {
            guiController.displayMessage("Server requested level selection (using: 1)");
            return 1;
        }
        if (guiController.level2Button != null && guiController.level2Button.isSelected()) {
            guiController.displayMessage("Server requested level selection (using: 2)");
            return 2;
        }

        int level = guiController.getIntInput("level");
        if (level == 1 || level == 2) {
            guiController.displayMessage("Server requested level selection (using: " + level + ")");
            return level;
        }
        guiController.displayError("Invalid level, using default: 1");
        return 1;
    }

    /**
     * Selects a nickname for the player.
     *
     * This method tries to use the RMI client's initial nickname or prompts the user
     * for input, ensuring a non-empty nickname is provided.
     *
     * @return the selected nickname
     * @throws RemoteException if there's a network communication error
     */
    public String selectNickname() throws RemoteException {
        guiController.displayMessage("Server requested nickname");
        if (rmiClient != null && rmiClient.getInitialNickname() != null && !rmiClient.getInitialNickname().isEmpty()) {
            guiController.displayMessage("Server requested nickname (using RMIClient: " + rmiClient.getInitialNickname() + ")");
            return rmiClient.getInitialNickname();
        }
        String nickname;
        do {
            guiController.displayMessage("Enter your nickname: ");
            nickname = guiController.getUserInput("");
            if (nickname != null && !nickname.trim().isEmpty()) {
                guiController.displayMessage("Server requested nickname (using input: " + nickname + ")");
                return nickname.trim();
            }
            guiController.displayError("Nickname cannot be empty");
        } while (true);
    }

    /**
     * Selects the number of players for the game.
     * This method checks the controller's player number button selections or prompts the user
     * for input, falling back to 2 if an invalid number is provided.
     *
     * @return the selected number of players (2, 3, or 4)
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public int selectPlayersNumber() throws RemoteException {
        guiController.displayMessage("Server requested players number");
        if (guiController.players2Button != null && guiController.players2Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 2)");
            return 2;
        }
        if (guiController.players3Button != null && guiController.players3Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 3)");
            return 3;
        }
        if (guiController.players4Button != null && guiController.players4Button.isSelected()) {
            guiController.displayMessage("Server requested players number (using: 4)");
            return 4;
        }

        int players = guiController.getIntInput("players");
        if (players >= 2 && players <= 4) {
            guiController.displayMessage("Server requested players number (using: " + players + ")");
            return players;
        }
        guiController.displayError("Invalid players number, using default: 2");
        return 2;
    }

    /**
     * Sets the game name in the GUI controller.
     *
     * @param gameName the name of the game to set
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void setGameName(String gameName) throws RemoteException {
        guiController.displayMessage("Game name set to: " + gameName);
    }

    /**
     * Handles changes in the game state and updates the GUI accordingly.
     *
     * @param newStateName the name of the new game state
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        guiController.displayMessage("Game state changed to: " + newStateName);
        if (newStateName != null) {
            String lower = newStateName.toLowerCase();
            if (lower.contains("ship") && lower.contains("building")) {
                javafx.application.Platform.runLater(() -> guiController.showShipBuilding());
            }
        }
    }

    /**
     * Handles player actions and displays them in the GUI.
     *
     * @param playerNick the nickname of the player
     * @param action the action performed by the player
     * @param details additional details about the action
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        if (details != null && !details.isEmpty()) {
            guiController.displayMessage(playerNick + " " + action + " - " + details);
        } else {
            guiController.displayMessage(playerNick + " " + action);
        }
    }

    /**
     * Handles updates to a player's ship and displays them in the GUI.
     *
     * @param playerNick the nickname of the player whose ship was updated
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        guiController.displayMessage(playerNick + "'s ship has been updated");
    }

    /**
     * Handles updates to available components and displays them in the GUI.
     *
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void onComponentsUpdated() throws RemoteException {
        guiController.displayMessage("Available components updated");
    }

    /**
     * Refreshes the GUI view.
     *
     * @throws RemoteException if there's a network communication error
     */
    @Override
    public void refreshView() throws RemoteException {
        guiController.displayMessage("View refreshed");
    }
} 