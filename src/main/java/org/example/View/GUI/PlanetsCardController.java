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

/**
 * Controller for the Planets adventure card GUI.
 *
 * This controller manages the user interface for the Planets adventure card,
 * which represents planet exploration events in the Galaxy Trucker game. It handles
 * planet landing, cargo management, and displays ship information during planet phases.
 * The controller implements PropertyChangeListener to respond to game state changes.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class PlanetsCardController implements PropertyChangeListener {
    /** The image view displaying the planets card */
    @FXML private ImageView cardImageView;
    /** Grid pane displaying the player's ship */
    @FXML private GridPane playerShipGrid;
    /** Container for displaying opponent ships */
    @FXML private HBox opponentShipsContainer;

    /** Button for choosing a planet to land on */
    @FXML private Button choosePlanetButton;
    /** Button for adding cargo to the ship */
    @FXML private Button addCargoButton;
    /** Button for removing cargo from the ship */
    @FXML private Button removeCargoButton;
    /** Button for marking the player as ready */
    @FXML private Button readyButton;
    /** Button for passing the turn */
    @FXML private Button passButton;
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

    /** Enumeration of different planet phases */
    private enum PlanetsPhase {
        NONE, LAND_PLANET, PLANET_CARGO
    }
    /** Current phase of the planets card */
    private PlanetsPhase currentPhase = PlanetsPhase.NONE;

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
            updatePhaseFromSnapshot(snapshot);
            updateUI();
        }
    }

    /**
     * Updates the current phase based on the game state snapshot.
     *
     * @param snapshot the game state snapshot
     */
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
     * Updates the planets card display with the appropriate image.
     */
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

    /**
     * Updates the player's ship display.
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
     * Updates the button states based on the current phase.
     */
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

    /**
     * Handles the action when the player chooses a planet to land on.
     * Sends a choose planet request to the server.
     */
    @FXML
    private void onChoosePlanet() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot choose planet: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending choose planet request for player: " + player.getNickname());
            serverStub.choosePlanet(currentGameName, player.getNickname(), 0);
        } catch (Exception e) {
            System.err.println("Error choosing planet: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player adds cargo to the ship.
     * Sends an add cargo request to the server.
     */
    @FXML
    private void onAddCargo() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot add cargo: missing server connection or player info");
            return;
        }

        try {
            serverStub.addCargo(currentGameName, player.getNickname(), "RED", 0, 0);
        } catch (Exception e) {
            System.err.println("Error adding cargo: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player removes cargo from the ship.
     * Sends a remove cargo request to the server.
     */
    @FXML
    private void onRemoveCargo() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot remove cargo: missing server connection or player info");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName, new RemoveCargoRequest(player.getNickname(), "RED", 0, 0));
        } catch (Exception e) {
            System.err.println("Error removing cargo: " + e.getMessage());
        }
    }

    /**
     * Handles the action when the player clicks the Ready button.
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
     * Handles the action when the player clicks the Pass button.
     * Sends a pass request to the server.
     */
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

    /**
     * Handles the action when the player clicks the Quit button.
     * Returns to the main menu.
     */
    @FXML
    private void onQuit() {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Refreshes the controller state from a new game state snapshot and updates the UI.
     * @param snapshot the new GameStateSnapshot
     */
    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        this.currentSnapshot = snapshot;
        updatePhaseFromSnapshot(snapshot);
        updateUI();
    }

    /**
     * Handles property change events for game state updates.
     * If the property is "gameState" and the new value is a GameStateSnapshot, refreshes the view.
     * @param evt the PropertyChangeEvent
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if ("gameState".equals(evt.getPropertyName()) && evt.getNewValue() instanceof GameStateSnapshot) {
            refreshFromSnapshot((GameStateSnapshot) evt.getNewValue());
        }
    }
}
