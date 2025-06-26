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

public class MeteorSwarmCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button readyButton;
    @FXML private Button passButton;
    @FXML private Button activateButton;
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
        if (currentSnapshot == null) return;

        // Determine current phase based on game state
        String stateName = currentSnapshot.getStateName();
        boolean isSmallMeteor = stateName != null && stateName.contains("Small");
        boolean isBigMeteor = stateName != null && stateName.contains("Big");
        
        // Check if dice needs to be thrown
        boolean needsDiceThrow = currentSnapshot.getNeedsDiceThrow();
        
        // Check if player can use shield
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

        // Check if player needs to choose ship part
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

        // Update button states
        if (needsDiceThrow) {
            // First player needs to throw dice
            boolean isFirstPlayer = currentSnapshot.getRanking() != null && 
                                  !currentSnapshot.getRanking().isEmpty() && 
                                  currentSnapshot.getRanking().get(0).getKey().getNickname().equals(player.getNickname());
            readyButton.setDisable(!isFirstPlayer);
            passButton.setDisable(true);
            activateButton.setDisable(true);
        } else if (playerNeedsToChoosePart) {
            // Player needs to choose ship part
            readyButton.setDisable(true);
            passButton.setDisable(true);
            activateButton.setDisable(true);
        } else if (playerCanUseShield) {
            // Player can use shield
            readyButton.setDisable(true);
            passButton.setDisable(false);
            activateButton.setDisable(false);
        } else {
            // Player is done or waiting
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
        
        // Show meteor direction
        int direction = currentSnapshot.getCurrentCannonFireDirection();
        String directionText = getDirectionText(direction);
        message.append("Approaching: ").append(directionText).append("\n");
        
        // Check if dice needs to be thrown
        if (currentSnapshot.getNeedsDiceThrow()) {
            String firstPlayerNickname = currentSnapshot.getRanking().get(0).getKey().getNickname();
            message.append("🎲 ").append(firstPlayerNickname).append(" needs to throw the dice...");
        } else {
            int diceResult = currentSnapshot.getDices();
            message.append("Dice result: ").append(diceResult).append("\n\n");
            
            // Show player status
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

    private String getDirectionText(int direction) {
        return switch (direction) {
            case 0 -> "☄️ ↓";
            case 1 -> "☄️ ←";
            case 2 -> "☄️ ↑";
            case 3 -> "☄️ →";
            default -> "☄️ ?";
        };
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

    @FXML
    private void onActivate() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send activate: missing server connection or player info");
            return;
        }

        try {
            // For now, we'll activate at position (7,7) - the central cabin
            // In a full implementation, you'd want to let the user select the position
            System.out.println("[SERVER] Sending activate request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ActivateRequest(player.getNickname(), 7, 7));
        } catch (Exception e) {
            System.err.println("Error sending activate: " + e.getMessage());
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
