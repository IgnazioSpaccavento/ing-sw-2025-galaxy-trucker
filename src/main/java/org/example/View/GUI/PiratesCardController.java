package org.example.View.GUI;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;

import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.RequestHandlers.ChooseBatteryRequest;
import org.example.Network.RequestHandlers.DeclareDoubleCannonRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.ThrowDicesRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PiratesCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    @FXML private Button passButton;
    @FXML private Button readyButton;
    @FXML private Button chooseBatteryButton;
    @FXML private Button declareCannonButton;
    @FXML private Button removeCargoButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeBatteryButton;
    @FXML private Button addBatteryButton;
    @FXML private Button quitButton;
    @FXML private Label messageLabel;

    @FXML private Button throwDicesButton;
    @FXML private Button choosePartShipButton;
    @FXML private Button declareCannonPowerButton;
    @FXML private Button activateButton;

    public Game game;
    public Player player;
    public GameStateSnapshot snapshot;
    public ComponentData[][] currentShipGrid;
    public String currentNickname;
    public VirtualServer serverStub;
    public String currentGameName;
    public String serverIp;
    public Object rmiClient;
    public Object tcpClient;
    public Object virtualView;
    public String selectedColorCache;

    private enum PiratesPhase {
        NONE, DECLARE_CANNON, CHOOSE_ATTACK, BIG_CANNON_FIRE, SMALL_CANNON_FIRE
    }
    private PiratesPhase piratesPhase = PiratesPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final Map<Point, Point> doubleCannonToBattery = new HashMap<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    private Timer autoRefreshTimer;

    private GUIController mainController;

    /**
     * Sets the main GUI controller reference for this card controller.
     * @param mainController the main GUIController instance
     */
    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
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
        this.snapshot = snapshot;
        
        if (snapshot != null) {
            this.currentShipGrid = snapshot.getPlayerShip() != null ? 
                snapshot.getPlayerShip().getShipGrid() : null;
        }
        
        Platform.runLater(() -> {
            updatePiratesCardView();
            startAutoRefresh();
        });
    }

    /**
     * Initializes the Pirates card view and disables all buttons.
     */
    @FXML
    public void initialize() {
        disableAllCardButtons();
        setMessage("Initializing Pirates card view...");
    }

    /**
     * Updates the Pirates card view based on the current game state and phase.
     */
    private void updatePiratesCardView() {
        String state = (game != null && game.getCurrState() != null) ? game.getCurrState().stateToString() : "";
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        
        String stateLower = state.toLowerCase();
        
        if (stateLower.contains("declare") && stateLower.contains("cannon") && stateLower.contains("pirates")) {
            piratesPhase = PiratesPhase.DECLARE_CANNON;
            declareCannonButton.setDisable(false);
            chooseBatteryButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            cannonSelectionMode = true;
            setMessage("Select cannons and batteries to declare your cannon power against the pirates.");
        } else if (stateLower.contains("choose") && stateLower.contains("attack") && stateLower.contains("pirates")) {
            piratesPhase = PiratesPhase.CHOOSE_ATTACK;
            passButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to attack the pirates or flee from the battle.");
        } else if (stateLower.contains("big") && stateLower.contains("cannon") && stateLower.contains("fire")) {
            piratesPhase = PiratesPhase.BIG_CANNON_FIRE;
            throwDicesButton.setDisable(false);
            choosePartShipButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Defend against big cannon fire! Throw dice to determine the attack.");
        } else if (stateLower.contains("small") && stateLower.contains("cannon") && stateLower.contains("fire")) {
            piratesPhase = PiratesPhase.SMALL_CANNON_FIRE;
            throwDicesButton.setDisable(false);
            activateButton.setDisable(false);
            choosePartShipButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Defend against small cannon fire! Use shields or accept the hit.");
        } else {
            piratesPhase = PiratesPhase.NONE;
            setMessage("Waiting for pirates encounter...");
        }
        
        displayPlayerShip();
        displayOpponentShips();
    }

    /**
     * Updates the enabled/disabled state of all action buttons based on the current phase.
     */
    private void updateButtonStates() {
        Platform.runLater(() -> {
            switch (piratesPhase) {
                case DECLARE_CANNON:
                    declareCannonButton.setDisable(false);
                    chooseBatteryButton.setDisable(false);
                    readyButton.setDisable(false);
                    quitButton.setDisable(false);
                    passButton.setDisable(true);
                    removeCargoButton.setDisable(true);
                    addCargoButton.setDisable(true);
                    removeBatteryButton.setDisable(true);
                    addBatteryButton.setDisable(true);
                    throwDicesButton.setDisable(true);
                    choosePartShipButton.setDisable(true);
                    declareCannonPowerButton.setDisable(true);
                    activateButton.setDisable(true);
                    break;
                    
                case CHOOSE_ATTACK:
                    passButton.setDisable(false);
                    readyButton.setDisable(false);
                    quitButton.setDisable(false);
                    declareCannonButton.setDisable(true);
                    chooseBatteryButton.setDisable(true);
                    removeCargoButton.setDisable(true);
                    addCargoButton.setDisable(true);
                    removeBatteryButton.setDisable(true);
                    addBatteryButton.setDisable(true);
                    throwDicesButton.setDisable(true);
                    choosePartShipButton.setDisable(true);
                    declareCannonPowerButton.setDisable(true);
                    activateButton.setDisable(true);
                    break;
                    
                case BIG_CANNON_FIRE:
                    throwDicesButton.setDisable(false);
                    choosePartShipButton.setDisable(false);
                    readyButton.setDisable(false);
                    quitButton.setDisable(false);
                    declareCannonButton.setDisable(true);
                    chooseBatteryButton.setDisable(true);
                    passButton.setDisable(true);
                    removeCargoButton.setDisable(true);
                    addCargoButton.setDisable(true);
                    removeBatteryButton.setDisable(true);
                    addBatteryButton.setDisable(true);
                    declareCannonPowerButton.setDisable(true);
                    activateButton.setDisable(true);
                    break;
                    
                case SMALL_CANNON_FIRE:
                    throwDicesButton.setDisable(false);
                    activateButton.setDisable(false);
                    choosePartShipButton.setDisable(false);
                    passButton.setDisable(false);
                    quitButton.setDisable(false);
                    declareCannonButton.setDisable(true);
                    chooseBatteryButton.setDisable(true);
                    readyButton.setDisable(true);
                    removeCargoButton.setDisable(true);
                    addCargoButton.setDisable(true);
                    removeBatteryButton.setDisable(true);
                    addBatteryButton.setDisable(true);
                    declareCannonPowerButton.setDisable(true);
                    break;
                    
                default:
                    disableAllCardButtons();
                    break;
            }
        });
    }

    /**
     * Disables all card action buttons.
     */
    private void disableAllCardButtons() {
        if (declareCannonButton != null) declareCannonButton.setDisable(true);
        if (chooseBatteryButton != null) chooseBatteryButton.setDisable(true);
        if (readyButton != null) readyButton.setDisable(true);
        if (passButton != null) passButton.setDisable(true);
        if (addCargoButton != null) addCargoButton.setDisable(true);
        if (removeCargoButton != null) removeCargoButton.setDisable(true);
        if (addBatteryButton != null) addBatteryButton.setDisable(true);
        if (removeBatteryButton != null) removeBatteryButton.setDisable(true);
        if (quitButton != null) quitButton.setDisable(true);
        if (throwDicesButton != null) throwDicesButton.setDisable(true);
        if (choosePartShipButton != null) choosePartShipButton.setDisable(true);
        if (declareCannonPowerButton != null) declareCannonPowerButton.setDisable(true);
        if (activateButton != null) activateButton.setDisable(true);
    }

    /**
     * Sets the message label to the specified message.
     * @param msg the message to display
     */
    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

    /**
     * Displays the player's ship grid in the UI.
     */
    private void displayPlayerShip() {
        if (playerShipGrid == null || currentShipGrid == null) return;
        
        Platform.runLater(() -> {
            playerShipGrid.getChildren().clear();
            
            for (int row = 0; row < currentShipGrid.length; row++) {
                for (int col = 0; col < currentShipGrid[row].length; col++) {
                    final int rowFinal = row;
                    final int colFinal = col;
                    ComponentData comp = currentShipGrid[row][col];
                    
                    StackPane cell = new StackPane();
                    cell.setPrefSize(36, 36);
                    cell.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-border-color: rgba(255,255,255,0.2); -fx-border-width: 1;");
                    
                    if (comp != null) {
                        javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 36, 36);
                        if (node != null) {
                            cell.getChildren().add(node);
                        }

                        if (piratesPhase == PiratesPhase.DECLARE_CANNON && 
                            ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType()))) {
                            
                            Point p = new Point(rowFinal, colFinal);
                            if (selectedCannons.contains(p)) {
                                cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3; -fx-background-color: rgba(255,255,0,0.2);");
                            }
                            
                            cell.setOnMouseClicked(e -> handleCannonClick(rowFinal, colFinal, comp));
                        }

                        if (piratesPhase == PiratesPhase.DECLARE_CANNON && 
                            "BatteryComponent".equals(comp.getType()) && batterySelectionMode) {
                            
                            Point p = new Point(rowFinal, colFinal);
                            if (doubleCannonToBattery.containsValue(p)) {
                                cell.setStyle("-fx-border-color: #00ffff; -fx-border-width: 3; -fx-background-color: rgba(0,255,255,0.2);");
                            }
                            
                            cell.setOnMouseClicked(e -> handleBatteryClick(rowFinal, colFinal, comp));
                        }
                    }
                    
                    playerShipGrid.add(cell, col, row);
                }
            }
        });
    }

    /**
     * Handles the event when a cannon is clicked in the ship grid during cannon declaration.
     * @param row the row of the selected cannon
     * @param col the column of the selected cannon
     * @param cannon the ComponentData of the selected cannon
     */
    private void handleCannonClick(int row, int col, ComponentData cannon) {
        if (piratesPhase != PiratesPhase.DECLARE_CANNON) return;
        
        Point p = new Point(row, col);
        if (selectedCannons.contains(p)) {
            selectedCannons.remove(p);
            doubleCannonToBattery.remove(p);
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
     * Handles the event when a battery is clicked in the ship grid during battery selection for double cannons.
     * @param row the row of the selected battery
     * @param col the column of the selected battery
     * @param battery the ComponentData of the selected battery
     */
    private void handleBatteryClick(int row, int col, ComponentData battery) {
        if (piratesPhase != PiratesPhase.DECLARE_CANNON || !batterySelectionMode || pendingDoubleCannon == null) return;
        
        Point batteryPoint = new Point(row, col);
        doubleCannonToBattery.put(pendingDoubleCannon, batteryPoint);
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        setMessage("Battery selected for double cannon. You can select more cannons or click Ready.");
        
        displayPlayerShip();
    }

    /**
     * Displays all opponent ships in the opponentShipsContainer.
     */
    private void displayOpponentShips() {
        if (opponentShipsContainer == null || snapshot == null || snapshot.getOtherPlayersShips() == null) return;
        
        Platform.runLater(() -> {
            opponentShipsContainer.getChildren().clear();
            
            snapshot.getOtherPlayersShips().forEach((playerName, shipData) -> {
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
                            if (comp != null) {
                                javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 18, 18);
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
        });
    }

    /**
     * Handles the action when the player clicks the Declare Cannon button.
     * Sends the cannon selection to the server.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onDeclareCannon(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    /**
     * Handles the action when the player clicks the Ready button.
     * Sends the appropriate action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onReady(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            sendPlayerActionToServer("ready");
        } else if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("ready");
        } else if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            sendPlayerActionToServer("ready");
        }
    }

    /**
     * Handles the action when the player clicks the Choose Battery button.
     * Enables battery selection mode.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onChooseBattery(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
        }
    }

    /**
     * Handles the action when the player clicks the Pass button.
     * Sends the pass action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onPass(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        } else if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            sendPlayerActionToServer("pass");
        }
    }

    /**
     * Handles the action when the player clicks the Throw Dices button.
     * Sends the throw dices action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onThrowDices(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            sendPlayerActionToServer("throwDices");
        }
    }

    /**
     * Handles the action when the player clicks the Choose Part Ship button.
     * Displays a message for choosing a ship part (to be implemented).
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onChoosePartShip(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            setMessage("Choose ship part functionality - implement dialog selection");
        }
    }

    /**
     * Handles the action when the player clicks the Declare Cannon Power button.
     * Sends the cannon selection to the server.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onDeclareCannonPower(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    /**
     * Handles the action when the player clicks the Activate button.
     * Displays a message for activating shield (to be implemented).
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onActivate(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            setMessage("Activate shield functionality - implement shield selection");
        }
    }

    /**
     * Handles the action when the player clicks the Add Cargo button.
     * Displays a message that adding cargo is not available in Pirates card.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onAddCargo(javafx.event.ActionEvent event) {
        setMessage("Add cargo not available in Pirates card.");
    }

    /**
     * Handles the action when the player clicks the Remove Cargo button.
     * Displays a message that removing cargo is not available in Pirates card.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onRemoveCargo(javafx.event.ActionEvent event) {
        setMessage("Remove cargo not available in Pirates card.");
    }

    /**
     * Handles the action when the player clicks the Add Battery button.
     * Displays a message that adding battery is not available in Pirates card.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onAddBattery(javafx.event.ActionEvent event) {
        setMessage("Add battery not available in Pirates card.");
    }

    /**
     * Handles the action when the player clicks the Remove Battery button.
     * Displays a message that removing battery is not available in Pirates card.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onRemoveBattery(javafx.event.ActionEvent event) {
        setMessage("Remove battery not available in Pirates card.");
    }

    /**
     * Handles the action when the player clicks the Quit button.
     * Returns to the main menu.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onQuit(javafx.event.ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    /**
     * Sends a player action to the server based on the specified action string and current phase.
     * @param action the action to send ("ready", "pass", "throwDices")
     */
    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Sending Pirates action to server: " + action);
                
                switch (action) {
                    case "ready":
                        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
                            sendCannonSelectionToServer();
                        } else if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
                            serverStub.createNewRequest(currentGameName, 
                                new ReadyRequest(currentNickname));
                        } else if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new ReadyRequest(currentNickname));
                        }
                        break;
                        
                    case "pass":
                        if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
                            serverStub.createNewRequest(currentGameName, 
                                new PassRequest(currentNickname));
                        } else if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new PassRequest(currentNickname));
                        }
                        break;
                        
                    case "throwDices":
                        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new ThrowDicesRequest(currentNickname));
                        }
                        break;
                }
                
                refreshStateFromServer();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    /**
     * Sends the selected cannons and batteries to the server for cannon declaration.
     */
    private void sendCannonSelectionToServer() {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Sending cannon selection to server: " + selectedCannons + ", batteries: " + doubleCannonToBattery);

                for (Point cannonPoint : selectedCannons) {
                    serverStub.createNewRequest(currentGameName, 
                        new DeclareDoubleCannonRequest(
                            currentNickname, cannonPoint.x, cannonPoint.y));
                }

                for (Map.Entry<Point, Point> entry : doubleCannonToBattery.entrySet()) {
                    Point cannonPoint = entry.getKey();
                    Point batteryPoint = entry.getValue();
                    serverStub.createNewRequest(currentGameName, 
                        new ChooseBatteryRequest(
                            currentNickname, batteryPoint.x, batteryPoint.y));
                }

                serverStub.createNewRequest(currentGameName, 
                    new ReadyRequest(currentNickname));
                
                refreshStateFromServer();
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection: " + e.getMessage());
        }
    }

    /**
     * Starts the auto-refresh timer to periodically update the game state from the server.
     */
    private void startAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
        }
        
        autoRefreshTimer = new Timer(true);
        autoRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                if (!isUserInteracting()) {
                    refreshStateFromServer();
                }
            }
        }, 3000, 5000);
    }

    /**
     * Checks if the user is currently interacting with the UI (e.g., selecting cannons or batteries).
     * @return true if the user is interacting, false otherwise
     */
    private boolean isUserInteracting() {
        return cannonSelectionMode || batterySelectionMode || pendingDoubleCannon != null;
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
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            GameStateSnapshot newSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            if (newSnapshot != null) {
                Platform.runLater(() -> {
                    snapshot = newSnapshot;
                    if (snapshot.getPlayerShip() != null) {
                        currentShipGrid = snapshot.getPlayerShip().getShipGrid();
                    }
                    updatePiratesCardView();
                });
            }
        } catch (Exception e) {
            System.err.println("Error refreshing Pirates state: " + e.getMessage());
        }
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
    public void updateClientContext(Object rmiClient, Object tcpClient, Object virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    /**
     * Updates the player context for this controller.
     * @param selectedColorCache the selected color cache for the player
     */
    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
    }

}
