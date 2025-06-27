package org.example.View.GUI;

import java.util.List;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Controller for the Star Dust adventure card GUI.
 *
 * This controller manages the user interface for the Star Dust adventure card,
 * which represents a special event in the Galaxy Trucker game. It handles player
 * interactions, displays ship information, and manages the ready state of players.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class StarDustCardController {
    /** The image view displaying the adventure card */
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
    /** Cached selected player color */
    private String selectedColorCache;
    /** Current game instance */
    private Game game;
    /** Current player instance */
    private Player player;
    /** Current game state snapshot */
    private GameStateSnapshot currentSnapshot;

    /**
     * Sets the main GUI controller reference.
     *
     * @param controller the main GUI controller
     */
    public void setMainController(GUIController controller) {
        this.mainController = controller;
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
     * Updates the player context with the selected color.
     *
     * @param selectedColorCache the selected player color
     */
    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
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
            updateStarDustCardView();
        }
    }

    /**
     * Sets a message in the message label.
     *
     * @param msg the message to display
     */
    private void setMessage(String msg) {
        if (messageLabel != null) {
            messageLabel.setText(msg);
        }
    }

    /**
     * Disables all card-related buttons.
     */
    private void disableAllCardButtons() {
        if (readyButton != null) readyButton.setDisable(true);
        if (quitButton != null) quitButton.setDisable(true);
    }

    /**
     * Handles the ready button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onReady(ActionEvent event) {
        sendPlayerActionToServer("ready");
    }

    /**
     * Handles the quit button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onQuit(ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Sends a player action to the server.
     *
     * @param action the action to send
     */
    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send action to server: " + action);
                refreshStarDustState();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    /**
     * Refreshes the Star Dust card state by updating the view.
     */
    private void refreshStarDustState() {
        if (currentSnapshot != null) {
            updateStarDustCardView();
        }
    }

    /**
     * Updates the Star Dust card view based on the current game state.
     */
    private void updateStarDustCardView() {
        if (currentSnapshot == null) return;

        String state = currentSnapshot.getStateName();
        disableAllCardButtons();

        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());

        if (isPlayerReady) {
            readyButton.setDisable(true);
            setMessage("✅ You are ready! Waiting for other players...");
        } else {
            readyButton.setDisable(false);
            setMessage("⏰ YOUR TURN: Get ready to continue the journey!");
        }

        // Update button states
        quitButton.setDisable(false);

        displayPlayerShip();
        displayOpponentShips();
        displayReadyPlayersInfo();
    }

    /**
     * Displays the player's ship in the grid.
     */
    private void displayPlayerShip() {
        if (playerShipGrid == null || currentSnapshot == null || currentSnapshot.getPlayerShip() == null) return;

        playerShipGrid.getChildren().clear();
        ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();

        if (shipGrid != null) {
            for (int row = 0; row < shipGrid.length; row++) {
                for (int col = 0; col < shipGrid[row].length; col++) {
                    ComponentData comp = shipGrid[row][col];
                    
                    if (comp != null && comp.getId() >= 0) {
                        StackPane cell = new StackPane();
                        cell.setPrefSize(36, 36);
                        cell.setMinSize(36, 36);
                        cell.setMaxSize(36, 36);
                        
                        Node componentNode = ComponentImageManager.getImageForComponent(comp, 36, 36);
                        if (componentNode != null) {
                            cell.getChildren().add(componentNode);
                        }

                        if (hasExposedConnectors(comp)) {
                            cell.setStyle("-fx-border-color: #fd1818; -fx-border-width: 2; -fx-background-color: rgba(255,68,68,0.2);");
                        } else {
                            cell.setStyle("-fx-border-color: rgba(255,255,255,0.2); -fx-border-width: 1;");
                        }

                        playerShipGrid.add(cell, col, row);
                    }
                }
            }
        }
    }

    /**
     * Checks if a component has exposed connectors.
     *
     * @param comp the component to check
     * @return true if the component has exposed connectors
     */
    private boolean hasExposedConnectors(ComponentData comp) {
        if (comp == null) return false;
        
        String front = comp.getFrontConnection();
        String back = comp.getBackConnection();
        String left = comp.getLeftConnection();
        String right = comp.getRightConnection();
        
        return ("NONE".equals(front) || "NONE".equals(back) || "NONE".equals(left) || "NONE".equals(right)) &&
               !("UNIVERSAL".equals(front) || "UNIVERSAL".equals(back) || "UNIVERSAL".equals(left) || "UNIVERSAL".equals(right));
    }

    /**
     * Displays opponent ships in the container.
     */
    private void displayOpponentShips() {
        if (opponentShipsContainer == null || currentSnapshot == null || currentSnapshot.getOtherPlayersShips() == null) return;

        opponentShipsContainer.getChildren().clear();
        currentSnapshot.getOtherPlayersShips().forEach((playerName, shipData) -> {
            VBox shipContainer = new VBox(5);
            shipContainer.setAlignment(Pos.CENTER);
            
            Label nameLabel = new Label(playerName);
            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white; -fx-font-weight: bold;");
            
            GridPane grid = new GridPane();
            ComponentData[][] gridData = shipData.getShipGrid();
            
            if (gridData != null) {
                for (int row = 0; row < gridData.length; row++) {
                    for (int col = 0; col < gridData[row].length; col++) {
                        ComponentData comp = gridData[row][col];
                        if (comp != null && comp.getId() >= 0) {
                            Node node = ComponentImageManager.getImageForComponent(comp, 18, 18);
                            if (node != null) {
                                grid.add(node, col, row);
                            }
                        }
                    }
                }
            }
            
            grid.setHgap(1);
            grid.setVgap(1);
            grid.setAlignment(Pos.CENTER);
            shipContainer.getChildren().addAll(nameLabel, grid);
            opponentShipsContainer.getChildren().add(shipContainer);
        });
    }

    private void displayReadyPlayersInfo() {
        if (currentSnapshot == null) return;

        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        int totalPlayers = currentSnapshot.getRanking() != null ? currentSnapshot.getRanking().size() : 0;

        if (readyPlayers != null && totalPlayers > 0) {
            String statusMsg = String.format("Ready: %d/%d players", readyPlayers.size(), totalPlayers);
            
            if (readyPlayers.size() == totalPlayers) {
                setMessage("🎉 All players are ready! Continuing journey...");
            } else {
                setMessage(statusMsg + " - " + getCurrentMessage());
            }
        }
    }

    private String getCurrentMessage() {
        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        boolean isPlayerReady = readyPlayers != null && readyPlayers.contains(player.getNickname());
        
        if (isPlayerReady) {
            return "Waiting for other players...";
        } else {
            return "Click 'Ready' when prepared";
        }
    }
}
