package org.example.View.GUI;

import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.CabineData;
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

/**
 * Controller class for the Abandoned Ship card GUI in the game.
 * <p>
 * This class manages the user interface and interactions for the Abandoned Ship card event, allowing players to land on the abandoned ship,
 * remove astronauts, and view both their own and opponents' ships. It handles the display of the card image, player and opponent ship grids,
 * and manages the state transitions and user actions (such as landing, readying, choosing cabins, and quitting the event).
 * <p>
 * The controller communicates with the server to send player actions and periodically refreshes the game state to keep the UI updated.
 * It also updates the UI elements (buttons, messages, ship displays) based on the current phase of the Abandoned Ship event.
 * <p>
 * Usage:
 * <ul>
 *   <li>Set the main controller and server/client/player context using the provided setter methods.</li>
 *   <li>Call {@link #setGameContext(Game, Player, GameStateSnapshot)} to initialize the view with the current game state.</li>
 *   <li>User actions are handled via FXML-annotated methods, which communicate with the server and update the UI accordingly.</li>
 * </ul>
 * <p>
 * This class is intended to be used as a JavaFX controller and is linked to the corresponding FXML layout for the Abandoned Ship card view.
 *
 * @author (auto-generated)
 */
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

    
    private int selectedCabinRow = -1;
    private int selectedCabinCol = -1;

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
     * Updates the current phase of the abandoned ship event from the game state snapshot.
     * @param snapshot the current GameStateSnapshot
     */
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
     * Updates the card image display based on the current abandoned ship card.
     */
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

                    
                    if (currentPhase == AbandonedShipPhase.REMOVE_ASTRONAUT
                        && "Cabine".equals(comp.getType())
                        && comp instanceof CabineData cabine
                        && cabine.getNumAstronauts() > 0) {

                        node.setOnMouseClicked(e -> {
                            handleCabinClick(rowFinal, colFinal);
                        });
                        node.setStyle("-fx-cursor: hand;");
                        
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

    /**
     * Updates the message label based on the current phase and game state.
     */
    private void updateMessage() {
        if (currentSnapshot == null) return;

        StringBuilder message = new StringBuilder();
        
        switch (currentPhase) {
            case LAND_SHIP:
                message.append("Abandoned Ship - Choose to land or pass\n");
                if (currentSnapshot.getCurrentPlayer() != null) {
                    if (currentSnapshot.getCurrentPlayer().getNickname().equals(player.getNickname())) {
                        message.append("YOUR TURN: Choose to land on the abandoned ship or pass");
                    } else {
                        message.append("Waiting for " + currentSnapshot.getCurrentPlayer().getNickname() + " to decide");
                    }
                }
                break;
            case REMOVE_ASTRONAUT:
                message.append("Remove Astronauts Phase\n");
                if (currentSnapshot.getPlayerWhoChose() != null) {
                    if (currentSnapshot.getPlayerWhoChose().getNickname().equals(player.getNickname())) {
                        Integer removed = currentSnapshot.getRemovedAstros();
                        int removedCount = removed != null ? removed : 0;
                        int needed = currentSnapshot.getAbandonedShipCard() != null ? 
                                   currentSnapshot.getAbandonedShipCard().getNumNeededAstronaut() : 0;
                        message.append("Progress: " + removedCount + "/" + needed + " astronauts selected");
                    } else {
                        message.append(" " + currentSnapshot.getPlayerWhoChose().getNickname() + " is selecting astronauts");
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
     * Handles the action when the player chooses to land the ship.
     * Sends a ready request to the server.
     */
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
     * Handles the action when the player chooses a cabin.
     * Sends a choose cabin request to the server.
     */
    @FXML
    private void onChooseCabin() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose cabin: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending choose cabin request for player: " + player.getNickname());
            
            
            serverStub.createNewRequest(currentGameName, new ChooseCabineRequest(player.getNickname(), 0, 0));
        } catch (Exception e) {
            System.err.println("Error choosing cabin: " + e.getMessage());
        }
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
        
        selectedCabinRow = -1;
        selectedCabinCol = -1;

        
        updatePlayerShip();
        updateOpponentShips();

        String state = snapshot.getStateName() != null ? snapshot.getStateName().toLowerCase() : "";
        boolean isAbandonedShipPhase = state.contains("abandonedship") || state.contains("land ship") || state.contains("remove astronaut");
        if (!isAbandonedShipPhase) {
            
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
        
        Platform.runLater(() -> {
            if (playerShipGrid != null) playerShipGrid.setDisable(false);
            if (opponentShipsContainer != null) opponentShipsContainer.setDisable(false);
        });
        updateUI();
    }

    /**
     * Handles the event when a cabin is clicked in the ship grid.
     * Sends a choose cabin request to the server for the selected cabin.
     * @param row the row of the selected cabin
     * @param col the column of the selected cabin
     */
    private void handleCabinClick(int row, int col) {
        selectedCabinRow = row;
        selectedCabinCol = col;
        updatePlayerShip(); 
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
            System.err.println("[AbandonedShip] Error refreshing state: " + e.getMessage());
        }
    }
}
