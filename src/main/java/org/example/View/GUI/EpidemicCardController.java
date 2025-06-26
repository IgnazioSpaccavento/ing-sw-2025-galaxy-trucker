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

public class EpidemicCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button readyButton;
    @FXML private Button quitButton;
    @FXML private Label messageLabel;

    private GUIController mainController;
    private VirtualServer serverStub;
    private String currentGameName;
    private String serverIp;
    private RMIClient rmiClient;
    private TCPClient tcpClient;
    private VirtualView virtualView;
    private String playerColor;
    private Game game;
    private Player player;
    private GameStateSnapshot currentSnapshot;

    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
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

    public void updatePlayerContext(String playerColor) {
        this.playerColor = playerColor;
    }

    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.currentSnapshot = snapshot;
        
        if (snapshot != null) {
            updateUI();
        }
    }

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

    private void updatePlayerShip() {
        if (currentSnapshot.getPlayerShip() != null) {
            ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();
            if (shipGrid != null) {
                displayShipGrid(playerShipGrid, shipGrid, playerColor);
            }
        }
    }

    private void updateOpponentShips() {
        if (currentSnapshot.getOtherPlayersShips() != null) {
            displayOpponentShips(currentSnapshot.getOtherPlayersShips());
        }
    }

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

    private void updateButtonStates() {
        // For Epidemic, only the ready button is available
        readyButton.setDisable(false);
        quitButton.setDisable(false);
    }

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
            
            // Show player status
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
