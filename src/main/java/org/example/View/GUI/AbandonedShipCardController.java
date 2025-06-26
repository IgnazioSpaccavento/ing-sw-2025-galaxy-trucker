package org.example.View.GUI;

import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.ChooseCabineRequest;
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

public class AbandonedShipCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button landButton;
    @FXML private Button readyButton;
    @FXML private Button chooseCabinButton;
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

    private enum AbandonedShipPhase {
        NONE, LAND_SHIP, REMOVE_ASTRONAUT
    }
    private AbandonedShipPhase currentPhase = AbandonedShipPhase.NONE;

    // Variabile per feedback visivo sulla cabina selezionata
    private int selectedCabinRow = -1;
    private int selectedCabinCol = -1;

    private Timer autoRefreshTimer;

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
        startAutoRefresh();
    }

    private void updatePhaseFromSnapshot(GameStateSnapshot snapshot) {
        String stateName = snapshot.getStateName();
        if (stateName != null) {
            if (stateName.toLowerCase().contains("land ship")) {
                currentPhase = AbandonedShipPhase.LAND_SHIP;
            } else if (stateName.toLowerCase().contains("remove astronaut")) {
                currentPhase = AbandonedShipPhase.REMOVE_ASTRONAUT;
            } else {
                currentPhase = AbandonedShipPhase.NONE;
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
        if (currentSnapshot.getAbandonedShipCard() != null) {
            AdventureCardData cardData = currentSnapshot.getAbandonedShipCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading AbandonedShip card image: " + e.getMessage());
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
                final int rowFinal = row;
                final int colFinal = col;
                ComponentData comp = shipGrid[row][col];
                if (comp != null && comp.getId() >= 0) {
                    javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 30, 30);

                    // SOLO in fase REMOVE_ASTRONAUT, rendi cliccabili le cabine con astronauti
                    if (currentPhase == AbandonedShipPhase.REMOVE_ASTRONAUT
                        && "Cabine".equals(comp.getType())
                        && comp instanceof org.example.Network.DTO.Component.CabineData cabine
                        && cabine.getNumAstronauts() > 0) {

                        node.setOnMouseClicked(e -> {
                            handleCabinClick(rowFinal, colFinal);
                        });
                        node.setStyle("-fx-cursor: hand;");
                        // Feedback visivo: bordo evidenziato se selezionata
                        if (rowFinal == selectedCabinRow && colFinal == selectedCabinCol) {
                            node.setStyle(node.getStyle() + ";-fx-border-color: #ffe81f; -fx-border-width: 3px;");
                        }
                    }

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
            case LAND_SHIP:
                landButton.setDisable(false);
                readyButton.setDisable(false);
                chooseCabinButton.setDisable(true);
                break;
            case REMOVE_ASTRONAUT:
                landButton.setDisable(true);
                readyButton.setDisable(false);
                chooseCabinButton.setDisable(true);
                break;
            default:
                landButton.setDisable(true);
                readyButton.setDisable(true);
                chooseCabinButton.setDisable(true);
                break;
        }
    }

    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        switch (currentPhase) {
            case LAND_SHIP:
                message.append("🚀 Abandoned Ship - Choose to land or pass\n");
                if (currentSnapshot.getCurrentPlayer() != null) {
                    if (currentSnapshot.getCurrentPlayer().getNickname().equals(player.getNickname())) {
                        message.append("🎯 YOUR TURN: Choose to land on the abandoned ship or pass");
                    } else {
                        message.append("⏳ Waiting for " + currentSnapshot.getCurrentPlayer().getNickname() + " to decide");
                    }
                }
                break;
            case REMOVE_ASTRONAUT:
                message.append("👨‍🚀 Remove Astronauts Phase\n");
                if (currentSnapshot.getPlayerWhoChose() != null) {
                    if (currentSnapshot.getPlayerWhoChose().getNickname().equals(player.getNickname())) {
                        Integer removed = currentSnapshot.getRemovedAstros();
                        int removedCount = removed != null ? removed : 0;
                        int needed = currentSnapshot.getAbandonedShipCard() != null ? 
                                   currentSnapshot.getAbandonedShipCard().getNumNeededAstronaut() : 0;
                        message.append("📊 Progress: " + removedCount + "/" + needed + " astronauts selected");
                    } else {
                        message.append("⏳ " + currentSnapshot.getPlayerWhoChose().getNickname() + " is selecting astronauts");
                    }
                }
                break;
            default:
                message.append("Waiting for game state...");
                break;
        }
        
        if (messageLabel != null) {
            messageLabel.setText(message.toString());
        }
    }

    @FXML
    private void onLandShip() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot land ship: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending ready request for landing ship for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ReadyRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error landing ship: " + e.getMessage());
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
    private void onChooseCabin() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose cabin: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending choose cabin request for player: " + player.getNickname());
            // For now, we'll use a default cabin selection. In a full implementation,
            // you'd want to show a dialog or UI for the player to select which cabin
            serverStub.createNewRequest(currentGameName, new ChooseCabineRequest(player.getNickname(), 0, 0));
        } catch (Exception e) {
            System.err.println("Error choosing cabin: " + e.getMessage());
        }
    }

    @FXML
    private void onQuit() {
        stopAutoRefresh();
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        if (mainController != null) {
            mainController.updateBoardPawns();
        }
        updatePhaseFromSnapshot(snapshot);
        // Reset feedback visivo alla selezione ogni volta che arriva uno snapshot nuovo
        selectedCabinRow = -1;
        selectedCabinCol = -1;

        // Aggiorna sempre le ship con lo snapshot più recente
        updatePlayerShip();
        updateOpponentShips();

        String state = snapshot.getStateName() != null ? snapshot.getStateName().toLowerCase() : "";
        boolean isAbandonedShipPhase = state.contains("abandonedship") || state.contains("land ship") || state.contains("remove astronaut");
        if (!isAbandonedShipPhase) {
            // DISABILITA TUTTI I BOTTONI E L'INTERAZIONE
            Platform.runLater(() -> {
                if (landButton != null) landButton.setDisable(true);
                if (readyButton != null) readyButton.setDisable(true);
                if (chooseCabinButton != null) chooseCabinButton.setDisable(true);
                if (quitButton != null) quitButton.setDisable(true);
                if (playerShipGrid != null) playerShipGrid.setDisable(true);
                if (opponentShipsContainer != null) opponentShipsContainer.setDisable(true);
            });
            stopAutoRefresh();
            if (mainController != null) {
                javafx.application.Platform.runLater(() -> mainController.showDrawCard());
            }
            return;
        }
        // Se ancora in fase valida, riabilita la view
        Platform.runLater(() -> {
            if (playerShipGrid != null) playerShipGrid.setDisable(false);
            if (opponentShipsContainer != null) opponentShipsContainer.setDisable(false);
        });
        updateUI();
    }

    private void handleCabinClick(int row, int col) {
        selectedCabinRow = row;
        selectedCabinCol = col;
        updatePlayerShip(); // forza refresh per feedback visivo
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose cabin: missing server connection or player info");
            return;
        }
        try {
            System.out.println("[SERVER] Sending choose cabin request for player: " + player.getNickname() + " at (" + row + "," + col + ")");
            serverStub.createNewRequest(currentGameName, new ChooseCabineRequest(player.getNickname(), row, col));
        } catch (Exception e) {
            System.err.println("Error choosing cabin: " + e.getMessage());
        }
    }

    private void startAutoRefresh() {
        stopAutoRefresh();
        autoRefreshTimer = new Timer(true);
        autoRefreshTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                refreshStateFromServer();
            }
        }, 1000, 1000);
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
        }
    }

    private void refreshStateFromServer() {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            GameStateSnapshot freshSnapshot = serverStub.getGameSnapshot(currentGameName, player.getNickname());
            if (freshSnapshot != null) {
                Platform.runLater(() -> refreshFromSnapshot(freshSnapshot));
            }
        } catch (Exception e) {
            System.err.println("[AbandonedShip] Error refreshing state: " + e.getMessage());
        }
    }
}
