package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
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

public class PlanetsCardController implements PropertyChangeListener {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button choosePlanetButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeCargoButton;
    @FXML private Button readyButton;
    @FXML private Button passButton;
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

    private enum PlanetsPhase {
        NONE, LAND_PLANET, PLANET_CARGO
    }
    private PlanetsPhase currentPhase = PlanetsPhase.NONE;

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
            updatePhaseFromSnapshot(snapshot);
            updateUI();
        }
    }

    private void updatePhaseFromSnapshot(GameStateSnapshot snapshot) {
        String stateName = snapshot.getStateName();
        if (stateName != null) {
            if (stateName.toLowerCase().contains("land planet")) {
                currentPhase = PlanetsPhase.LAND_PLANET;
            } else if (stateName.toLowerCase().contains("planet cargo")) {
                currentPhase = PlanetsPhase.PLANET_CARGO;
            } else {
                currentPhase = PlanetsPhase.NONE;
            }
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
        if (currentSnapshot.getPlanetsCard() != null) {
            var cardData = currentSnapshot.getPlanetsCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading Planets card image: " + e.getMessage());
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
        switch (currentPhase) {
            case LAND_PLANET:
                choosePlanetButton.setDisable(false);
                addCargoButton.setDisable(true);
                removeCargoButton.setDisable(true);
                readyButton.setDisable(false);
                passButton.setDisable(false);
                break;
            case PLANET_CARGO:
                choosePlanetButton.setDisable(true);
                addCargoButton.setDisable(false);
                removeCargoButton.setDisable(false);
                readyButton.setDisable(false);
                passButton.setDisable(true);
                break;
            default:
                choosePlanetButton.setDisable(true);
                addCargoButton.setDisable(true);
                removeCargoButton.setDisable(true);
                readyButton.setDisable(true);
                passButton.setDisable(true);
                break;
        }
        quitButton.setDisable(false);
    }

    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        switch (currentPhase) {
            case LAND_PLANET:
                message.append("🌍 LAND ON A PLANET 🌍\n");
                String currentPlayer = currentSnapshot.getCurrentPlayer().getNickname();
                if (currentPlayer != null && currentPlayer.equals(player.getNickname())) {
                    Map<Player, Integer> choices = currentSnapshot.getChoices();
                    if (choices.containsKey(player)) {
                        int chosenPlanet = choices.get(player);
                        message.append("Chosen planet ").append(chosenPlanet).append(" - Click 'Ready' to confirm");
                    } else {
                        message.append("YOUR TURN: Choose a planet to land on, or click 'Pass'");
                    }
                } else {
                    message.append("Waiting for ").append(currentPlayer).append(" to choose a planet...");
                }
                break;
            case PLANET_CARGO:
                message.append("🌍 LOOT THE PLANET 🌍\n");
                List<String> readyPlayers = currentSnapshot.getReadyPlayers();
                if (readyPlayers.contains(player.getNickname())) {
                    message.append("You are ready! Waiting for other players...");
                } else {
                    int readyCount = readyPlayers.size();
                    int totalPlayers = currentSnapshot.getChoices().size();
                    message.append("Manage your cargo! Ready players: ").append(readyCount).append("/").append(totalPlayers);
                }
                break;
            default:
                message.append("🌍 PLANETS CARD 🌍\n");
                message.append("Waiting for game state...");
                break;
        }
        
        if (messageLabel != null) {
            messageLabel.setText(message.toString());
        }
    }

    @FXML
    private void onChoosePlanet() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose planet: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending choose planet request for player: " + player.getNickname());
            // For now, we'll use a default selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which planet
            serverStub.choosePlanet(currentGameName, player.getNickname(), 0);
        } catch (Exception e) {
            System.err.println("Error choosing planet: " + e.getMessage());
        }
    }

    @FXML
    private void onAddCargo() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot add cargo: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending add cargo request for player: " + player.getNickname());
            // For now, we'll use a default selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which cargo and cargo hold
            serverStub.addCargo(currentGameName, player.getNickname(), "RED", 0, 0);
        } catch (Exception e) {
            System.err.println("Error adding cargo: " + e.getMessage());
        }
    }

    @FXML
    private void onRemoveCargo() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot remove cargo: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending remove cargo request for player: " + player.getNickname());
            // For now, we'll use a default selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which cargo and cargo hold
            serverStub.createNewRequest(currentGameName, new RemoveCargoRequest(player.getNickname(), "RED", 0, 0));
        } catch (Exception e) {
            System.err.println("Error removing cargo: " + e.getMessage());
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
    private void onQuit() {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        updatePhaseFromSnapshot(snapshot);
        updateUI();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("gameState".equals(evt.getPropertyName()) && evt.getNewValue() instanceof GameStateSnapshot) {
            refreshFromSnapshot((GameStateSnapshot) evt.getNewValue());
        }
    }
}
