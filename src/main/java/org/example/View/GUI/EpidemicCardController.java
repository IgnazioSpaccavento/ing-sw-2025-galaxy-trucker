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
 * Controller for the Epidemic adventure card GUI.
 *
 * This controller manages the user interface for the Epidemic adventure card,
 * which represents a disease outbreak event in the Galaxy Trucker game. It handles
 * player interactions, displays ship damage information, and manages the ready
 * state of players during the epidemic phase.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class EpidemicCardController {
    /** The image view displaying the epidemic card */
    @FXML private ImageView cardImageView;
    /** Grid pane displaying the player's ship */
    @FXML private GridPane playerShipGrid;
    /** Container for displaying opponent ships */
    @FXML private HBox opponentShipsContainer;
    
    /** Button for marking the player as ready */
    @FXML private Button readyButton;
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
     * Updates the epidemic card display with the appropriate image.
     */
    private void updateCardDisplay() {
        if (currentSnapshot.getEpidemicCard() != null) {
            AdventureCardData cardData = currentSnapshot.getEpidemicCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading Epidemic card image: " + e.getMessage());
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
        readyButton.setDisable(false);
        quitButton.setDisable(false);
    }

    /**
     * Updates the message display with epidemic-specific information.
     */
    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        message.append("🦠 EPIDEMIC OUTBREAK 🦠\n");
        
        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());
        
        if (isPlayerReady) {
            message.append("✅ You are ready! Waiting for other players...");
        } else {
            message.append("⚠️ EPIDEMIC ACTIVE: Assess damage!\n");
            message.append("Use 'ready' when finished reviewing");

            if (readyPlayers != null && currentSnapshot.getRanking() != null) {
                int totalPlayers = currentSnapshot.getRanking().size();
                message.append(String.format("\n\n👥 Ready: %d/%d players", readyPlayers.size(), totalPlayers));
                
                if (readyPlayers.size() == totalPlayers) {
                    message.append("\n✅ All players ready - continuing journey");
                } else {
                    message.append("\n⏳ Waiting for players to assess damage:");
                    for (int i = 0; i < currentSnapshot.getRanking().size(); i++) {
                        String playerName = currentSnapshot.getRanking().get(i).getKey().getNickname();
                        if (!readyPlayers.contains(playerName)) {
                            message.append("\n• " + playerName);
                        }
                    }
                }
            }
        }
        
        if (messageLabel != null) {
            messageLabel.setText(message.toString());
        }
    }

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

    @FXML
    private void onQuit() {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        updateUI();
    }
}
