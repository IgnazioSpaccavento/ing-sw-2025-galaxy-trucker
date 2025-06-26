package org.example.View.GUI;

import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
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
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class OpenSpaceCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button chooseDoubleEngineButton;
    @FXML private Button deselectDoubleEngineButton;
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
        if (currentSnapshot.getOpenSpaceCard() != null) {
            // Card image is already set in FXML
            messageLabel.setText("Open Space Card - Activate your engines!");
        }
    }

    private void updatePlayerShip() {
        if (playerShipGrid == null || player == null) return;
        
        playerShipGrid.getChildren().clear();
        
        ComponentData[][] shipGrid = currentSnapshot.getPlayerShipData().getShipGrid();
        if (shipGrid != null) {
            displayShipGrid(playerShipGrid, shipGrid, playerColor);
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
        if (currentSnapshot == null) return;
        
        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        List<String> eliminatedPlayers = currentSnapshot.getEliminatedPlayers();
        
        if (player != null && readyPlayers != null) {
            boolean isReady = readyPlayers.contains(player.getNickname());
            boolean isEliminated = eliminatedPlayers != null && eliminatedPlayers.contains(player.getNickname());
            
            chooseDoubleEngineButton.setDisable(isReady || isEliminated);
            deselectDoubleEngineButton.setDisable(isReady || isEliminated);
            readyButton.setDisable(isReady || isEliminated);
            
            if (isReady) {
                readyButton.setText("Ready ✓");
            } else {
                readyButton.setText("Ready");
            }
        }
    }

    private void updateMessage() {
        if (currentSnapshot == null) return;
        
        Map<String, Integer> enginePowerByName = currentSnapshot.getEnginePowerByName();
        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
        List<String> eliminatedPlayers = currentSnapshot.getEliminatedPlayers();
        
        if (player != null && enginePowerByName != null) {
            Integer power = enginePowerByName.get(player.getNickname());
            if (power != null) {
                String status = "";
                if (eliminatedPlayers != null && eliminatedPlayers.contains(player.getNickname())) {
                    status = " [ELIMINATED]";
                } else if (readyPlayers != null && readyPlayers.contains(player.getNickname())) {
                    status = " [READY]";
                } else {
                    status = " [CHOOSING]";
                }
                
                messageLabel.setText(String.format("Engine Power: %d%s", power, status));
            }
        }
    }

    @FXML
    private void onChooseDoubleEngine() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose double engine: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending choose double engine request for player: " + player.getNickname());
            // For now, we'll use a default selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which double engine
            serverStub.chooseDoubleEngine(currentGameName, player.getNickname(), 0, 0);
        } catch (Exception e) {
            System.err.println("Error choosing double engine: " + e.getMessage());
        }
    }

    @FXML
    private void onDeselectDoubleEngine() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot deselect double engine: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending deselect double engine request for player: " + player.getNickname());
            // For now, we'll use a default selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which double engine
            serverStub.chooseDoubleEngine(currentGameName, player.getNickname(), 0, 0);
        } catch (Exception e) {
            System.err.println("Error deselecting double engine: " + e.getMessage());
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

    public void cleanup() {
        // Cleanup resources if needed
    }
}
