package org.example.View.GUI;

import java.awt.Point;
import java.util.ArrayList;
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

/**
 * Controller for the Slavers adventure card GUI.
 *
 * This controller manages the user interface for the Slavers adventure card,
 * which represents slaver encounters in the Galaxy Trucker game. It handles
 * combat mechanics, cannon selection, battery assignment, and astronaut management
 * during slaver encounters.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class SlaversCardController {
    /** The image view displaying the slavers card */
    @FXML private ImageView cardImageView;
    /** Grid pane displaying the player's ship */
    @FXML private GridPane playerShipGrid;
    /** Container for displaying opponent ships */
    @FXML private HBox opponentShipsContainer;
    
    /** Button for passing the turn */
    @FXML private Button passButton;
    /** Button for marking the player as ready */
    @FXML private Button readyButton;
    /** Button for choosing batteries */
    @FXML private Button chooseBatteryButton;
    /** Button for declaring cannon power */
    @FXML private Button declareCannonButton;
    /** Button for removing astronauts */
    @FXML private Button removeAstronautButton;
    /** Button for adding astronauts */
    @FXML private Button addAstronautButton;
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
    /** Cached selected player color */
    private String selectedColorCache;
    /** Current game instance */
    private Game game;
    /** Current player instance */
    private Player player;
    /** Current game state snapshot */
    private GameStateSnapshot currentSnapshot;

    /** Enumeration of different slaver phases */
    private enum SlaversPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    /** Current phase of the slavers card */
    private SlaversPhase slaversPhase = SlaversPhase.NONE;
    /** List of selected cannon positions */
    private final List<Point> selectedCannons = new ArrayList<>();
    /** List of selected battery positions */
    private final List<Point> selectedBatteries = new ArrayList<>();
    /** Flag indicating if cannon selection mode is active */
    private boolean cannonSelectionMode = false;
    /** Flag indicating if battery selection mode is active */
    private boolean batterySelectionMode = false;
    /** Pending double cannon position */
    private Point pendingDoubleCannon = null;

    /** Map of component rotations */
    private final java.util.Map<Integer, Integer> componentRotations = new java.util.HashMap<>();

    /**
     * Sets the main GUI controller reference.
     *
     * @param controller the main GUI controller
     */
    public void setMainController(GUIController controller) {
        this.mainController = controller;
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
     * Updates the player context with the selected color.
     *
     * @param selectedColorCache the selected player color
     */
    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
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
            updateSlaversCardView();
        }
    }

    /**
     * Sets a message in the message label.
     *
     * @param msg the message to display
     */
    private void setMessage(String msg) {
        if (messageLabel != null) {
            messageLabel.setText(msg);
        }
    }

    /**
     * Disables all card-related buttons.
     */
    private void disableAllCardButtons() {
        if (declareCannonButton != null) declareCannonButton.setDisable(true);
        if (chooseBatteryButton != null) chooseBatteryButton.setDisable(true);
        if (readyButton != null) readyButton.setDisable(true);
        if (passButton != null) passButton.setDisable(true);
        if (removeAstronautButton != null) removeAstronautButton.setDisable(true);
        if (addAstronautButton != null) addAstronautButton.setDisable(true);
        if (quitButton != null) quitButton.setDisable(true);
    }

    /**
     * Handles the declare cannon button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onDeclareCannon(ActionEvent event) {
        if (slaversPhase == SlaversPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("declareCannon");
        } else if (slaversPhase == SlaversPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    /**
     * Handles the choose battery button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onChooseBattery(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
        }
    }

    /**
     * Handles the ready button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onReady(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT || slaversPhase == SlaversPhase.VICTORY) {
            sendPlayerActionToServer("ready");
        }
    }

    /**
     * Handles the pass button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onPass(ActionEvent event) {
        if (slaversPhase == SlaversPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        }
    }

    /**
     * Handles the remove astronaut button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onRemoveAstronaut(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT) {
            sendPlayerActionToServer("removeAstronaut");
        }
    }

    /**
     * Handles the add astronaut button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onAddAstronaut(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT) {
            sendPlayerActionToServer("addAstronaut");
        }
    }

    /**
     * Handles the quit button click event.
     *
     * @param event the action event
     */
    @FXML
    public void onQuit(ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Sends a player action to the server.
     *
     * @param action the action to send
     */
    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send action to server: " + action);
                refreshSlaversState();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    /**
     * Sends cannon selection to the server.
     */
    private void sendCannonSelectionToServer() {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send cannon selection to server: " + selectedCannons + ", batteries: " + selectedBatteries);
                refreshSlaversState();
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection: " + e.getMessage());
        }
    }

    /**
     * Refreshes the slavers card state by updating the view.
     */
    private void refreshSlaversState() {
        if (currentSnapshot != null) {
            updateSlaversCardView();
        }
    }

    /**
     * Updates the slavers card view based on the current game state.
     */
    private void updateSlaversCardView() {
        if (currentSnapshot == null) return;

        String state = currentSnapshot.getStateName();
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;

        String stateLower = state.toLowerCase();
        if (stateLower.contains("choose") && stateLower.contains("attack")) {
            slaversPhase = SlaversPhase.CHOOSE_ATTACK;
            declareCannonButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to fight the Slavers or pass.");
        } else if (stateLower.contains("declare") && stateLower.contains("cannon")) {
            slaversPhase = SlaversPhase.DECLARE_CANNON;
            declareCannonButton.setDisable(false);
            chooseBatteryButton.setDisable(false);
            quitButton.setDisable(false);
            cannonSelectionMode = true;
            setMessage("Select cannons to use. For double cannons, select a battery.");
        } else if (stateLower.contains("defeat")) {
            slaversPhase = SlaversPhase.DEFEAT;
            removeAstronautButton.setDisable(false);
            addAstronautButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Remove astronauts as penalty for losing to Slavers.");
        } else if (stateLower.contains("victory")) {
            slaversPhase = SlaversPhase.VICTORY;
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Victory over Slavers! You can proceed.");
        } else {
            slaversPhase = SlaversPhase.NONE;
            setMessage("");
        }

        displayPlayerShip();
        displayOpponentShips();
    }

    private void displayPlayerShip() {
        if (playerShipGrid == null || currentSnapshot == null || currentSnapshot.getPlayerShip() == null) return;

        playerShipGrid.getChildren().clear();
        ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();

        if (shipGrid != null) {
            for (int row = 0; row < shipGrid.length; row++) {
                for (int col = 0; col < shipGrid[row].length; col++) {
                    final int rowFinal = row;
                    final int colFinal = col;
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

                        if ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType())) {
                            Point p = new Point(rowFinal, colFinal);
                            if (selectedCannons.contains(p)) {
                                cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3;");
                            } else if (cannonSelectionMode) {
                                cell.setOnMouseClicked(e -> handleCannonSelection(rowFinal, colFinal, comp));
                                cell.setStyle("-fx-border-color: orange; -fx-border-width: 2;");
                            }
                        }

                        if ("BatteryComponent".equals(comp.getType()) && batterySelectionMode) {
                            cell.setOnMouseClicked(e -> handleBatterySelection(rowFinal, colFinal));
                            cell.setStyle("-fx-border-color: #00ffff; -fx-border-width: 2;");
                        }

                        playerShipGrid.add(cell, col, row);
                    }
                }
            }
        }
    }

    /**
     * Handles the selection of a cannon in the ship grid during cannon declaration.
     * @param row the row of the selected cannon
     * @param col the column of the selected cannon
     * @param cannon the ComponentData of the selected cannon
     */
    private void handleCannonSelection(int row, int col, ComponentData cannon) {
        Point p = new Point(row, col);
        if (selectedCannons.contains(p)) {
            selectedCannons.remove(p);
        } else {
            selectedCannons.add(p);
            if ("DoubleCannon".equals(cannon.getType())) {
                pendingDoubleCannon = p;
                batterySelectionMode = true;
                setMessage("Select a battery for the double cannon at (" + row + "," + col + ")");
            }
        }
        displayPlayerShip();
    }

    /**
     * Handles the selection of a battery in the ship grid during battery assignment for double cannons.
     * @param row the row of the selected battery
     * @param col the column of the selected battery
     */
    private void handleBatterySelection(int row, int col) {
        if (pendingDoubleCannon != null) {
            Point batteryPoint = new Point(row, col);
            selectedBatteries.add(batteryPoint);
            setMessage("Battery selected for double cannon at (" + pendingDoubleCannon.x + "," + pendingDoubleCannon.y + ")");
            batterySelectionMode = false;
            pendingDoubleCannon = null;
            displayPlayerShip();
        }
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
}
