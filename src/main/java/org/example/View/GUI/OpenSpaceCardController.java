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

/**
 * Controller for the Open Space adventure card GUI.
 *
 * This controller manages the user interface for the Open Space adventure card,
 * which represents a space travel event in the Galaxy Trucker game. It handles
 * engine activation, double engine selection, and displays ship information
 * during the open space phase.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class OpenSpaceCardController {
    /** The image view displaying the open space card */
    @FXML private ImageView cardImageView;
    /** Grid pane displaying the player's ship */
    @FXML private GridPane playerShipGrid;
    /** Container for displaying opponent ships */
    @FXML private HBox opponentShipsContainer;
    
    /** Button for choosing double engine activation */
    @FXML private Button chooseDoubleEngineButton;
    /** Button for deselecting double engine activation */
    @FXML private Button deselectDoubleEngineButton;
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

    private int selectedDoubleEngineRow = -1;
    private int selectedDoubleEngineCol = -1;
    private int selectedBatteryRow = -1;
    private int selectedBatteryCol = -1;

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
     * Updates the open space card display.
     */
    private void updateCardDisplay() {
        if (currentSnapshot.getOpenSpaceCard() != null) {
            messageLabel.setText("Open Space Card - Activate your engines!");
        }
    }

    /**
     * Updates the player's ship display.
     */
    private void updatePlayerShip() {
        if (playerShipGrid == null || player == null) return;
        playerShipGrid.getChildren().clear();
        ComponentData[][] shipGrid = currentSnapshot.getPlayerShipData().getShipGrid();
        if (shipGrid != null) {
            for (int row = 0; row < shipGrid.length; row++) {
                for (int col = 0; col < shipGrid[row].length; col++) {
                    ComponentData comp = shipGrid[row][col];
                    if (comp != null && comp.getId() >= 0) {
                        javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 30, 30);
                        if (node != null) {
                            if ("DoubleEngine".equals(comp.getType())) {
                                node.setStyle("-fx-border-color: #00ff00; -fx-border-width: 2;");
                                final int r = row, c = col;
                                node.setOnMouseClicked(e -> {
                                    selectedDoubleEngineRow = r;
                                    selectedDoubleEngineCol = c;
                                    sendChooseDoubleEngineToServer(r, c);
                                });
                            } else if ("BatteryComponent".equals(comp.getType())) {
                                node.setStyle("-fx-border-color: #00bfff; -fx-border-width: 2;");
                                final int r = row, c = col;
                                node.setOnMouseClicked(e -> {
                                    selectedBatteryRow = r;
                                    selectedBatteryCol = c;
                                    sendChooseBatteryToServer(r, c);
                                });
                            }
                            playerShipGrid.add(node, col, row);
                        }
                    }
                }
            }
        }
    }

    private void sendChooseDoubleEngineToServer(int row, int col) {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            serverStub.chooseDoubleEngine(currentGameName, player.getNickname(), row, col);
        } catch (Exception e) {
            System.err.println("Error choosing double engine: " + e.getMessage());
        }
    }

    private void sendChooseBatteryToServer(int row, int col) {
        if (serverStub == null || currentGameName == null || player == null) return;
        try {
            serverStub.chooseBattery(currentGameName, player.getNickname(), row, col);
        } catch (Exception e) {
            System.err.println("Error choosing battery: " + e.getMessage());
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

    /**
     * Updates the message display with engine power information.
     */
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
    }
}
