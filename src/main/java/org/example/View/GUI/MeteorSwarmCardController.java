package org.example.View.GUI;

import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.ActivateRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

/**
 * Controller for the Meteor Swarm adventure card GUI.
 *
 * This controller manages the user interface for the Meteor Swarm adventure card,
 * which represents meteor shower events in the Galaxy Trucker game. It handles
 * meteor defense, shield activation, and displays ship information during meteor
 * swarm phases.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class MeteorSwarmCardController {
    /** The image view displaying the meteor swarm card */
    @FXML private ImageView cardImageView;
    /** Grid pane displaying the player's ship */
    @FXML private GridPane playerShipGrid;
    /** Container for displaying opponent ships */
    @FXML private HBox opponentShipsContainer;
    
    /** Button for marking the player as ready */
    @FXML private Button readyButton;
    /** Button for passing the turn */
    @FXML private Button passButton;
    /** Button for activating shields or other defenses */
    @FXML private Button activateButton;
    /** Button for quitting the current game */
    @FXML private Button quitButton;
    /** Label for displaying messages to the player */
    @FXML private Label messageLabel;

    /** Reference to the main GUI controller */
    private GUIController mainController;
    /** Server stub for RMI communication */
    private VirtualServer serverStub;
    /** Name of the current game session */
    private String currentGameName;
    /** IP address of the server */
    private String serverIp;
    /** RMI client for network communication */
    private RMIClient rmiClient;
    /** TCP client for network communication */
    private TCPClient tcpClient;
    /** Virtual view for client-server communication */
    private VirtualView virtualView;
    /** Player's color */
    private String playerColor;
    /** Current game instance */
    private Game game;
    /** Current player instance */
    private Player player;
    /** Current game state snapshot */
    private GameStateSnapshot currentSnapshot;

    /**
     * Sets the main GUI controller reference.
     *
     * @param mainController the main GUI controller
     */
    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
    }

    /**
     * Updates the server context information.
     *
     * @param serverStub the server stub for RMI communication
     * @param currentGameName the name of the current game
     * @param serverIp the IP address of the server
     */
    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;
    }

    /**
     * Updates the client context information.
     *
     * @param rmiClient the RMI client
     * @param tcpClient the TCP client
     * @param virtualView the virtual view for communication
     */
    public void updateClientContext(RMIClient rmiClient, TCPClient tcpClient, VirtualView virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    /**
     * Updates the player context with the player's color.
     *
     * @param playerColor the player's color
     */
    public void updatePlayerContext(String playerColor) {
        this.playerColor = playerColor;
    }

    /**
     * Sets the game context with current game state.
     *
     * @param game the current game instance
     * @param player the current player instance
     * @param snapshot the current game state snapshot
     */
    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.currentSnapshot = snapshot;
        
        if (snapshot != null) {
            updateUI();
        }
    }

    /**
     * Updates the user interface on the JavaFX application thread.
     */
    private void updateUI() {
        if (currentSnapshot == null) return;

        Platform.runLater(() -> {
            updateCardDisplay();
            updatePlayerShip();
            updateOpponentShips();
            updateButtonStates();
            updateMessage();
        });
    }

    /**
     * Updates the meteor swarm card display with the appropriate image.
     */
    private void updateCardDisplay() {
        if (currentSnapshot.getMeteorSwarmCard() != null) {
            AdventureCardData cardData = currentSnapshot.getMeteorSwarmCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading MeteorSwarm card image: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Updates the player's ship display.
     */
    private void updatePlayerShip() {
        if (currentSnapshot.getPlayerShip() != null) {
            ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();
            if (shipGrid != null) {
                displayShipGrid(playerShipGrid, shipGrid, playerColor);
            }
        }
    }

    /**
     * Updates the opponent ships display.
     */
    private void updateOpponentShips() {
        if (currentSnapshot.getOtherPlayersShips() != null) {
            displayOpponentShips(currentSnapshot.getOtherPlayersShips());
        }
    }

    /**
     * Displays a ship grid in the specified GridPane.
     *
     * @param grid the GridPane to display the ship in
     * @param shipGrid the ship's component grid
     * @param playerColor the player's color for component styling
     */
    private void displayShipGrid(GridPane grid, ComponentData[][] shipGrid, String playerColor) {
        grid.getChildren().clear();
        
        for (int row = 0; row < shipGrid.length; row++) {
            for (int col = 0; col < shipGrid[row].length; col++) {
                ComponentData comp = shipGrid[row][col];
                if (comp != null && comp.getId() >= 0) {
                    javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 30, 30);
                    if (node != null) {
                        grid.add(node, col, row);
                    }
                }
            }
        }
    }

    /**
     * Displays opponent ships in the container.
     *
     * @param opponentShips map of opponent player names to their ship data
     */
    private void displayOpponentShips(Map<String, PlayerShipData> opponentShips) {
        if (opponentShipsContainer == null) return;
        
        opponentShipsContainer.getChildren().clear();
        
        for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
            String playerName = entry.getKey();
            PlayerShipData shipData = entry.getValue();
            
            VBox shipContainer = new VBox(5);
            shipContainer.setAlignment(javafx.geometry.Pos.CENTER);
            
            Label nameLabel = new Label(playerName);
            nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");
            
            GridPane grid = new GridPane();
            if (shipData != null && shipData.getShipGrid() != null) {
                displayShipGrid(grid, shipData.getShipGrid(), shipData.getPlayerColor());
            }
            
            shipContainer.getChildren().addAll(nameLabel, grid);
            opponentShipsContainer.getChildren().add(shipContainer);
        }
    }

    /**
     * Updates the button states based on the current game state.
     */
    private void updateButtonStates() {
        if (currentSnapshot == null) return;

        String stateName = currentSnapshot.getStateName();
        boolean isSmallMeteor = stateName != null && stateName.contains("Small");
        boolean isBigMeteor = stateName != null && stateName.contains("Big");

        boolean needsDiceThrow = currentSnapshot.getNeedsDiceThrow();

        List<Integer> canUseShield = currentSnapshot.getCanUseShield();
        boolean playerCanUseShield = false;
        if (canUseShield != null && currentSnapshot.getRanking() != null) {
            for (int i = 0; i < currentSnapshot.getRanking().size(); i++) {
                if (currentSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    playerCanUseShield = canUseShield.get(i) == 2;
                    break;
                }
            }
        }

        List<Boolean> chooseShipPart = currentSnapshot.getListChooseShipPart();
        boolean playerNeedsToChoosePart = false;
        if (chooseShipPart != null && currentSnapshot.getRanking() != null) {
            for (int i = 0; i < currentSnapshot.getRanking().size(); i++) {
                if (currentSnapshot.getRanking().get(i).getKey().getNickname().equals(player.getNickname())) {
                    playerNeedsToChoosePart = chooseShipPart.get(i);
                    break;
                }
            }
        }

        if (needsDiceThrow) {
            boolean isFirstPlayer = currentSnapshot.getRanking() != null && 
                                  !currentSnapshot.getRanking().isEmpty() && 
                                  currentSnapshot.getRanking().get(0).getKey().getNickname().equals(player.getNickname());
            readyButton.setDisable(!isFirstPlayer);
            passButton.setDisable(true);
            activateButton.setDisable(true);
        } else if (playerNeedsToChoosePart) {
            readyButton.setDisable(true);
            passButton.setDisable(true);
            activateButton.setDisable(true);
        } else if (playerCanUseShield) {
            readyButton.setDisable(true);
            passButton.setDisable(false);
            activateButton.setDisable(false);
        } else {
            readyButton.setDisable(false);
            passButton.setDisable(true);
            activateButton.setDisable(true);
        }
        
        quitButton.setDisable(false);
    }

    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        String stateName = currentSnapshot.getStateName();
        boolean isSmallMeteor = stateName != null && stateName.contains("Small");
        boolean isBigMeteor = stateName != null && stateName.contains("Big");
        
        if (isSmallMeteor) {
            message.append("☄️ DEFEND SMALL METEOR ☄️\n");
        } else if (isBigMeteor) {
            message.append("☄️ DEFEND BIG METEOR ☄️\n");
        } else {
            message.append("☄️ METEOR SWARM ☄️\n");
        }

        int direction = currentSnapshot.getCurrentCannonFireDirection();
        String directionText = getDirectionText(direction);
        message.append("Approaching: ").append(directionText).append("\n");

        if (currentSnapshot.getNeedsDiceThrow()) {
            String firstPlayerNickname = currentSnapshot.getRanking().get(0).getKey().getNickname();
            message.append("🎲 ").append(firstPlayerNickname).append(" needs to throw the dice...");
        } else {
            int diceResult = currentSnapshot.getDices();
            message.append("Dice result: ").append(diceResult).append("\n\n");

            List<Integer> canUseShield = currentSnapshot.getCanUseShield();
            List<Boolean> chooseShipPart = currentSnapshot.getListChooseShipPart();
            
            if (canUseShield != null && currentSnapshot.getRanking() != null) {
                for (int i = 0; i < currentSnapshot.getRanking().size(); i++) {
                    String playerName = currentSnapshot.getRanking().get(i).getKey().getNickname();
                    boolean isCurrentPlayer = playerName.equals(player.getNickname());
                    
                    if (chooseShipPart != null && i < chooseShipPart.size() && chooseShipPart.get(i)) {
                        if (isCurrentPlayer) {
                            message.append("🔥 You need to choose which ship part to keep!\n");
                        } else {
                            message.append("🔥 ").append(playerName).append(" needs to choose ship part\n");
                        }
                    } else if (i < canUseShield.size()) {
                        int shieldStatus = canUseShield.get(i);
                        if (isCurrentPlayer) {
                            switch (shieldStatus) {
                                case 0:
                                    message.append("💀 You will take the damage!\n");
                                    break;
                                case 1:
                                    message.append("✅ You defended yourself!\n");
                                    break;
                                case 2:
                                    message.append("🛡️ You can activate a shield to defend!\n");
                                    break;
                            }
                        } else {
                            switch (shieldStatus) {
                                case 0:
                                    message.append("💀 ").append(playerName).append(" will take the damage!\n");
                                    break;
                                case 1:
                                    message.append("✅ ").append(playerName).append(" defended himself!\n");
                                    break;
                                case 2:
                                    message.append("🛡️ ").append(playerName).append(" can activate a shield to defend!\n");
                                    break;
                            }
                        }
                    }
                }
            }
        }
        
        if (messageLabel != null) {
            messageLabel.setText(message.toString());
        }
    }

    /**
     * Returns a human-readable string representing the meteor direction.
     *
     * @param direction the direction code (0=down, 1=left, 2=up, 3=right)
     * @return a string with an arrow and meteor emoji
     */
    private String getDirectionText(int direction) {
        return switch (direction) {
            case 0 -> "☄️ ↓";
            case 1 -> "☄️ ←";
            case 2 -> "☄️ ↑";
            case 3 -> "☄️ →";
            default -> "☄️ ?";
        };
    }

    /**
     * Handles the action when the player clicks the ready button.
     * Sends a ready request to the server.
     */
    @FXML
    private void onReady() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send ready: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending ready request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ReadyRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error sending ready: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player clicks the pass button.
     * Sends a pass request to the server.
     */
    @FXML
    private void onPass() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send pass: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending pass request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new PassRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error sending pass: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player clicks the activate button.
     * Sends an activate request to the server.
     */
    @FXML
    private void onActivate() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send activate: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending activate request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ActivateRequest(player.getNickname(), 7, 7));
        } catch (Exception e) {
            System.err.println("Error sending activate: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player clicks the quit button.
     * Returns to the main menu.
     */
    @FXML
    private void onQuit() {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Refreshes the controller state from a new game state snapshot and updates the UI.
     * @param snapshot the new GameStateSnapshot
     */
    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        updateUI();
    }
}
