package org.example.View.GUI;

import java.awt.Color;
import java.util.List;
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
import org.example.Network.RequestHandlers.AddCargoRequest;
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
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class AbandonedStationCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button landStationButton;
    @FXML private Button readyButton;
    @FXML private Button passButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeCargoButton;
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

    private enum AbandonedStationPhase {
        NONE, LAND_STATION, CARGO_STATION
    }
    private AbandonedStationPhase currentPhase = AbandonedStationPhase.NONE;

    private int selectedCargoRow = -1;
    private int selectedCargoCol = -1;
    private boolean isAddingCargo = false;
    private boolean isRemovingCargo = false;

    private Timer autoRefreshTimer;

    /**
     * Sets the main GUI controller reference for this card controller.
     * @param mainController the main GUIController instance
     */
    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
    }

    /**
     * Updates the server context for this controller.
     * @param serverStub the VirtualServer stub
     * @param currentGameName the name of the current game
     * @param serverIp the server IP address
     */
    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;
    }

    /**
     * Updates the client context for this controller.
     * @param rmiClient the RMI client instance
     * @param tcpClient the TCP client instance
     * @param virtualView the VirtualView instance
     */
    public void updateClientContext(RMIClient rmiClient, TCPClient tcpClient, VirtualView virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    /**
     * Updates the player context for this controller.
     * @param playerColor the color of the player
     */
    public void updatePlayerContext(String playerColor) {
        this.playerColor = playerColor;
    }

    /**
     * Sets the game, player, and snapshot context for this controller and initializes the UI.
     * @param game the Game instance
     * @param player the Player instance
     * @param snapshot the current GameStateSnapshot
     */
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

    /**
     * Updates the current phase of the abandoned station event from the game state snapshot.
     * @param snapshot the current GameStateSnapshot
     */
    private void updatePhaseFromSnapshot(GameStateSnapshot snapshot) {
        String stateName = snapshot.getStateName();
        if (stateName != null) {
            if (stateName.toLowerCase().contains("land station")) {
                currentPhase = AbandonedStationPhase.LAND_STATION;
            } else if (stateName.toLowerCase().contains("cargo station")) {
                currentPhase = AbandonedStationPhase.CARGO_STATION;
            } else {
                currentPhase = AbandonedStationPhase.NONE;
            }
        }
    }

    /**
     * Updates the entire UI based on the current game state snapshot.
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
     * Updates the card image display based on the current abandoned station card.
     */
    private void updateCardDisplay() {
        if (currentSnapshot.getAbandonedStationCard() != null) {
            AdventureCardData cardData = currentSnapshot.getAbandonedStationCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                } catch (Exception e) {
                    System.err.println("Error loading AbandonedStation card image: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Updates the player's ship grid display based on the current snapshot.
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
     * Updates the display of opponent ships based on the current snapshot.
     */
    private void updateOpponentShips() {
        if (currentSnapshot.getOtherPlayersShips() != null) {
            displayOpponentShips(currentSnapshot.getOtherPlayersShips());
        }
    }

    /**
     * Displays a ship grid in the specified GridPane.
     * @param grid the GridPane to display the ship in
     * @param shipGrid the 2D array of ComponentData representing the ship
     * @param playerColor the color of the player owning the ship
     */
    private void displayShipGrid(GridPane grid, ComponentData[][] shipGrid, String playerColor) {
        grid.getChildren().clear();
        
        for (int row = 0; row < shipGrid.length; row++) {
            for (int col = 0; col < shipGrid[row].length; col++) {
                final int rowFinal = row;
                final int colFinal = col;
                ComponentData comp = shipGrid[row][col];
                if (comp != null && comp.getId() >= 0) {
                    javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 30, 30);
                    StackPane cell = new StackPane();
                    if (node != null) cell.getChildren().add(node);

                    if (currentPhase == AbandonedStationPhase.CARGO_STATION
                        && "CargoHold".equals(comp.getType())) {
                        cell.setOnMouseClicked(e -> {
                            handleCargoHoldClick(rowFinal, colFinal);
                        });
                        cell.setStyle("-fx-cursor: hand;");
                        if (rowFinal == selectedCargoRow && colFinal == selectedCargoCol) {
                            cell.setStyle(cell.getStyle() + ";-fx-border-color: #ffe81f; -fx-border-width: 3px;");
                        }
                    }

                    if ("CargoHold".equals(comp.getType())) {
                        int numCargo = 0;
                        try {
                            java.lang.reflect.Method getNumCargo = comp.getClass().getMethod("getNumCargo");
                            Object result = getNumCargo.invoke(comp);
                            if (result instanceof Integer) numCargo = (Integer) result;
                        } catch (Exception ignored) {}
                        if (numCargo > 0) {
                            javafx.scene.image.Image cargoImg = new javafx.scene.image.Image(getClass().getResourceAsStream("/images/cargo.png"));
                            HBox cargoBox = new HBox(2);
                            for (int i = 0; i < numCargo; i++) {
                                javafx.scene.image.ImageView cargoView = new javafx.scene.image.ImageView(cargoImg);
                                cargoView.setFitWidth(16);
                                cargoView.setFitHeight(16);
                                cargoBox.getChildren().add(cargoView);
                            }
                            cargoBox.setAlignment(javafx.geometry.Pos.CENTER);
                            cell.getChildren().add(cargoBox);
                        }
                    }

                    grid.add(cell, col, row);
                }
            }
        }
    }

    /**
     * Displays all opponent ships in the opponentShipsContainer.
     * @param opponentShips a map of player names to their PlayerShipData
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
     * Updates the enabled/disabled state of all action buttons based on the current phase.
     */
    private void updateButtonStates() {
        switch (currentPhase) {
            case LAND_STATION:
                landStationButton.setDisable(false);
                readyButton.setDisable(false);
                passButton.setDisable(false);
                addCargoButton.setDisable(true);
                removeCargoButton.setDisable(true);
                break;
            case CARGO_STATION:
                landStationButton.setDisable(true);
                readyButton.setDisable(false);
                passButton.setDisable(true);
                addCargoButton.setDisable(false);
                removeCargoButton.setDisable(false);
                break;
            default:
                landStationButton.setDisable(true);
                readyButton.setDisable(true);
                passButton.setDisable(true);
                addCargoButton.setDisable(true);
                removeCargoButton.setDisable(true);
                break;
        }
    }

    /**
     * Updates the message label based on the current phase and game state.
     */
    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        switch (currentPhase) {
            case LAND_STATION:
                message.append("🏭 Abandoned Station - Choose to land or pass\n");
                if (currentSnapshot.getCurrentPlayer() != null) {
                    if (currentSnapshot.getCurrentPlayer().getNickname().equals(player.getNickname())) {
                        message.append("🎯 YOUR TURN: Choose to land on the abandoned station or pass");
                    } else {
                        message.append("⏳ Waiting for " + currentSnapshot.getCurrentPlayer().getNickname() + " to decide");
                    }
                }
                break;
            case CARGO_STATION:
                message.append("📦 Cargo Management Phase\n");
                int landingPlayerIndex = currentSnapshot.getLandingPlayer();
                if (landingPlayerIndex >= 0 && landingPlayerIndex < currentSnapshot.getRanking().size()) {
                    String landingPlayerName = currentSnapshot.getRanking().get(landingPlayerIndex).getKey().getNickname();
                    if (landingPlayerName.equals(player.getNickname())) {
                        List<Color> availableCargos = currentSnapshot.getAvailableCargos();
                        if (availableCargos != null && !availableCargos.isEmpty()) {
                            message.append("📦 Available cargos: ");
                            for (Color cargo : availableCargos) {
                                message.append(getColorEmoji(cargo)).append(" ");
                            }
                        } else {
                            message.append("😭 No more cargos available");
                        }
                    } else {
                        message.append("⏳ " + landingPlayerName + " is managing cargos");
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

    /**
     * Returns an emoji representation of the given color.
     * @param color the Color object
     * @return a String emoji representing the color
     */
    private String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⬜";
    }

    /**
     * Returns a string representation of the given color.
     * @param color the Color object
     * @return a String representing the color name
     */
    private String getColorString(Color color) {
        if (color.equals(Color.RED)) return "RED";
        if (color.equals(Color.BLUE)) return "BLUE";
        if (color.equals(Color.GREEN)) return "GREEN";
        if (color.equals(Color.YELLOW)) return "YELLOW";
        return "UNKNOWN";
    }

    /**
     * Handles the event when a CargoHold is clicked in the ship grid.
     * Initiates add or remove cargo actions as appropriate.
     * @param row the row of the selected CargoHold
     * @param col the column of the selected CargoHold
     */
    private void handleCargoHoldClick(int row, int col) {
        selectedCargoRow = row;
        selectedCargoCol = col;
        updatePlayerShip();
        if (currentPhase == AbandonedStationPhase.CARGO_STATION) {
            if (isAddingCargo) {
                sendAddCargoRequest(row, col);
                isAddingCargo = false;
            } else if (isRemovingCargo) {
                sendRemoveCargoRequest(row, col);
                isRemovingCargo = false;
            }
        }
    }

    /**
     * Sends a request to the server to add cargo to the specified CargoHold.
     * @param row the row of the CargoHold
     * @param col the column of the CargoHold
     */
    private void sendAddCargoRequest(int row, int col) {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            serverStub.createNewRequest(currentGameName, new AddCargoRequest(player.getNickname(), "RED", row, col));
        } catch (Exception e) {
            System.err.println("Error adding cargo: " + e.getMessage());
        }
    }

    /**
     * Sends a request to the server to remove cargo from the specified CargoHold.
     * @param row the row of the CargoHold
     * @param col the column of the CargoHold
     */
    private void sendRemoveCargoRequest(int row, int col) {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            serverStub.createNewRequest(currentGameName, new RemoveCargoRequest(player.getNickname(), "RED", row, col));
        } catch (Exception e) {
            System.err.println("Error removing cargo: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player chooses to land on the station.
     * Sends a ready request to the server.
     */
    @FXML
    private void onLandStation() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot land on station: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending ready request for landing on station for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ReadyRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error landing on station: " + e.getMessage());
        }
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
     * Handles the action when the player chooses to pass their turn.
     * Sends a pass request to the server.
     */
    @FXML
    private void onPass() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot pass: missing server connection or player info");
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
     * Handles the action when the player chooses to add cargo.
     * Sets the controller to add cargo mode and updates the message.
     */
    @FXML
    private void onAddCargo() {
        isAddingCargo = true;
        isRemovingCargo = false;
        setMessage("Seleziona un CargoHold dove aggiungere il cargo");
    }

    /**
     * Handles the action when the player chooses to remove cargo.
     * Sets the controller to remove cargo mode and updates the message.
     */
    @FXML
    private void onRemoveCargo() {
        isAddingCargo = false;
        isRemovingCargo = true;
        setMessage("Seleziona un CargoHold da cui rimuovere il cargo");
    }

    /**
     * Handles the action when the player clicks the quit button.
     * Stops auto-refresh and returns to the main menu.
     */
    @FXML
    private void onQuit() {
        stopAutoRefresh();
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Refreshes the controller state from a new game state snapshot.
     * @param snapshot the new GameStateSnapshot
     */
    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        if (mainController != null) {
            mainController.updateBoardPawns();
        }
        updatePhaseFromSnapshot(snapshot);
        selectedCargoRow = -1;
        selectedCargoCol = -1;

        updatePlayerShip();
        updateOpponentShips();

        String state = snapshot.getStateName() != null ? snapshot.getStateName().toLowerCase() : "";
        boolean isAbandonedStationPhase = state.contains("abandonedstation") || state.contains("land station") || state.contains("cargo station");
        if (!isAbandonedStationPhase) {
            Platform.runLater(() -> {
                if (landStationButton != null) landStationButton.setDisable(true);
                if (readyButton != null) readyButton.setDisable(true);
                if (passButton != null) passButton.setDisable(true);
                if (addCargoButton != null) addCargoButton.setDisable(true);
                if (removeCargoButton != null) removeCargoButton.setDisable(true);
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
        Platform.runLater(() -> {
            if (playerShipGrid != null) playerShipGrid.setDisable(false);
            if (opponentShipsContainer != null) opponentShipsContainer.setDisable(false);
        });
        updateUI();
    }

    /**
     * Sets the message label to the specified message.
     * @param msg the message to display
     */
    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

    /**
     * Starts the auto-refresh timer to periodically update the game state from the server.
     */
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

    /**
     * Stops the auto-refresh timer if it is running.
     */
    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
        }
    }

    /**
     * Requests the latest game state snapshot from the server and updates the UI.
     */
    private void refreshStateFromServer() {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            GameStateSnapshot freshSnapshot = serverStub.getGameSnapshot(currentGameName, player.getNickname());
            if (freshSnapshot != null) {
                Platform.runLater(() -> refreshFromSnapshot(freshSnapshot));
            }
        } catch (Exception e) {
            System.err.println("[AbandonedStation] Error refreshing state: " + e.getMessage());
        }
    }
}

