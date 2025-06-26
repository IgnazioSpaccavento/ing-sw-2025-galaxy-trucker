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

public class StarDustCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button readyButton;
    @FXML private Button quitButton;
    
    @FXML private Label messageLabel;

    // Context variables
    private GUIController mainController;
    private VirtualServer serverStub;
    private String currentGameName;
    private String serverIp;
    private RMIClient rmiClient;
    private TCPClient tcpClient;
    private VirtualView virtualView;
    private String selectedColorCache;
    private Game game;
    private Player player;
    private GameStateSnapshot currentSnapshot;

    // Component rotation tracking
    private final java.util.Map<Integer, Integer> componentRotations = new java.util.HashMap<>();

    public void setMainController(GUIController controller) {
        this.mainController = controller;
    }

    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;
    }

    public void updateClientContext(RMIClient rmiClient, TCPClient tcpClient, VirtualView virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
    }

    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.currentSnapshot = snapshot;
        
        if (snapshot != null) {
            updateStarDustCardView();
        }
    }

    private void setMessage(String msg) {
        if (messageLabel != null) {
            messageLabel.setText(msg);
        }
    }

    private void disableAllCardButtons() {
        if (readyButton != null) readyButton.setDisable(true);
        if (quitButton != null) quitButton.setDisable(true);
    }

    @FXML
    public void onReady(ActionEvent event) {
        sendPlayerActionToServer("ready");
    }

    @FXML
    public void onQuit(ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send action to server: " + action);
                // Here you would implement the actual server communication
                // For now, just refresh the state
                refreshStarDustState();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    private void refreshStarDustState() {
        // This would typically fetch the latest state from the server
        if (currentSnapshot != null) {
            updateStarDustCardView();
        }
    }

    private void updateStarDustCardView() {
        if (currentSnapshot == null) return;

        String state = currentSnapshot.getStateName();
        disableAllCardButtons();

        // Check if player is already ready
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

                        // Highlight exposed connectors (if any)
                        if (hasExposedConnectors(comp)) {
                            cell.setStyle("-fx-border-color: #ff4444; -fx-border-width: 2; -fx-background-color: rgba(255,68,68,0.2);");
                        } else {
                            cell.setStyle("-fx-border-color: rgba(255,255,255,0.2); -fx-border-width: 1;");
                        }

                        playerShipGrid.add(cell, col, row);
                    }
                }
            }
        }
    }

    private boolean hasExposedConnectors(ComponentData comp) {
        if (comp == null) return false;
        
        // Check if any connection is exposed (not connected to another component)
        String front = comp.getFrontConnection();
        String back = comp.getBackConnection();
        String left = comp.getLeftConnection();
        String right = comp.getRightConnection();
        
        // A connection is exposed if it's not "NONE" and not "UNIVERSAL"
        return ("NONE".equals(front) || "NONE".equals(back) || "NONE".equals(left) || "NONE".equals(right)) &&
               !("UNIVERSAL".equals(front) || "UNIVERSAL".equals(back) || "UNIVERSAL".equals(left) || "UNIVERSAL".equals(right));
    }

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
