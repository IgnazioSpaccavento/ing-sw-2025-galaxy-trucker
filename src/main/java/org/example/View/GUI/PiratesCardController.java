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
    
    // Additional buttons for different Pirates states
    @FXML private Button throwDicesButton;
    @FXML private Button choosePartShipButton;
    @FXML private Button declareCannonPowerButton;
    @FXML private Button activateButton;

    // Game context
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

    // Pirates-specific state management
    private enum PiratesPhase {
        NONE, DECLARE_CANNON, CHOOSE_ATTACK, BIG_CANNON_FIRE, SMALL_CANNON_FIRE
    }
    private PiratesPhase piratesPhase = PiratesPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final Map<Point, Point> doubleCannonToBattery = new HashMap<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    // Auto-refresh timer
    private Timer autoRefreshTimer;

    // Main controller reference
    private GUIController mainController;

    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
    }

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

    @FXML
    public void initialize() {
        disableAllCardButtons();
        setMessage("Initializing Pirates card view...");
    }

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

    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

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
                        
                        // Handle cannon selection for DeclareCannonPower state
                        if (piratesPhase == PiratesPhase.DECLARE_CANNON && 
                            ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType()))) {
                            
                            Point p = new Point(rowFinal, colFinal);
                            if (selectedCannons.contains(p)) {
                                cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3; -fx-background-color: rgba(255,255,0,0.2);");
                            }
                            
                            cell.setOnMouseClicked(e -> handleCannonClick(rowFinal, colFinal, comp));
                        }
                        
                        // Handle battery selection for double cannons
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

    private void handleBatteryClick(int row, int col, ComponentData battery) {
        if (piratesPhase != PiratesPhase.DECLARE_CANNON || !batterySelectionMode || pendingDoubleCannon == null) return;
        
        Point batteryPoint = new Point(row, col);
        doubleCannonToBattery.put(pendingDoubleCannon, batteryPoint);
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        setMessage("Battery selected for double cannon. You can select more cannons or click Ready.");
        
        displayPlayerShip();
    }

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

    @FXML
    public void onDeclareCannon(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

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

    @FXML
    public void onChooseBattery(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
        }
    }

    @FXML
    public void onPass(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        } else if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            sendPlayerActionToServer("pass");
        }
    }

    @FXML
    public void onThrowDices(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            sendPlayerActionToServer("throwDices");
        }
    }

    @FXML
    public void onChoosePartShip(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            // This would need to open a dialog to choose ship part
            setMessage("Choose ship part functionality - implement dialog selection");
        }
    }

    @FXML
    public void onDeclareCannonPower(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    @FXML
    public void onActivate(javafx.event.ActionEvent event) {
        if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
            // This would need to open a dialog to choose which shield to activate
            setMessage("Activate shield functionality - implement shield selection");
        }
    }

    @FXML
    public void onAddCargo(javafx.event.ActionEvent event) {
        // Not used in Pirates card
        setMessage("Add cargo not available in Pirates card.");
    }

    @FXML
    public void onRemoveCargo(javafx.event.ActionEvent event) {
        // Not used in Pirates card
        setMessage("Remove cargo not available in Pirates card.");
    }

    @FXML
    public void onAddBattery(javafx.event.ActionEvent event) {
        // Not used in Pirates card
        setMessage("Add battery not available in Pirates card.");
    }

    @FXML
    public void onRemoveBattery(javafx.event.ActionEvent event) {
        // Not used in Pirates card
        setMessage("Remove battery not available in Pirates card.");
    }

    @FXML
    public void onQuit(javafx.event.ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Sending Pirates action to server: " + action);
                
                switch (action) {
                    case "ready":
                        if (piratesPhase == PiratesPhase.DECLARE_CANNON) {
                            // This will be handled by sendCannonSelectionToServer
                            sendCannonSelectionToServer();
                        } else if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
                            serverStub.createNewRequest(currentGameName, 
                                new org.example.Network.RequestHandlers.ReadyRequest(currentNickname));
                        } else if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new org.example.Network.RequestHandlers.ReadyRequest(currentNickname));
                        }
                        break;
                        
                    case "pass":
                        if (piratesPhase == PiratesPhase.CHOOSE_ATTACK) {
                            serverStub.createNewRequest(currentGameName, 
                                new org.example.Network.RequestHandlers.PassRequest(currentNickname));
                        } else if (piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new org.example.Network.RequestHandlers.PassRequest(currentNickname));
                        }
                        break;
                        
                    case "throwDices":
                        if (piratesPhase == PiratesPhase.BIG_CANNON_FIRE || piratesPhase == PiratesPhase.SMALL_CANNON_FIRE) {
                            serverStub.createNewRequest(currentGameName, 
                                new org.example.Network.RequestHandlers.ThrowDicesRequest(currentNickname));
                        }
                        break;
                }
                
                refreshStateFromServer();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    private void sendCannonSelectionToServer() {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Sending cannon selection to server: " + selectedCannons + ", batteries: " + doubleCannonToBattery);
                
                // Send cannon selections
                for (Point cannonPoint : selectedCannons) {
                    serverStub.createNewRequest(currentGameName, 
                        new org.example.Network.RequestHandlers.DeclareDoubleCannonRequest(
                            currentNickname, cannonPoint.x, cannonPoint.y));
                }
                
                // Send battery selections for double cannons
                for (Map.Entry<Point, Point> entry : doubleCannonToBattery.entrySet()) {
                    Point cannonPoint = entry.getKey();
                    Point batteryPoint = entry.getValue();
                    serverStub.createNewRequest(currentGameName, 
                        new org.example.Network.RequestHandlers.ChooseBatteryRequest(
                            currentNickname, batteryPoint.x, batteryPoint.y));
                }
                
                // Send ready to confirm
                serverStub.createNewRequest(currentGameName, 
                    new org.example.Network.RequestHandlers.ReadyRequest(currentNickname));
                
                refreshStateFromServer();
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection: " + e.getMessage());
        }
    }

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

    private boolean isUserInteracting() {
        // Check if user is currently interacting with the interface
        return cannonSelectionMode || batterySelectionMode || pendingDoubleCannon != null;
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
        }
    }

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

    public void cleanup() {
        stopAutoRefresh();
        if (mainController != null) {
            mainController.cleanup();
        }
    }

    // Context update methods
    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;
    }

    public void updateClientContext(Object rmiClient, Object tcpClient, Object virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
    }

    // Getter methods for state information
    public PiratesPhase getCurrentPhase() {
        return piratesPhase;
    }

    public boolean isCannonSelectionActive() {
        return cannonSelectionMode;
    }

    public boolean isBatterySelectionActive() {
        return batterySelectionMode;
    }

    public List<Point> getSelectedCannons() {
        return new ArrayList<>(selectedCannons);
    }

    public Map<Point, Point> getDoubleCannonToBattery() {
        return new HashMap<>(doubleCannonToBattery);
    }

    public String getCurrentStateName() {
        return (game != null && game.getCurrState() != null) ? game.getCurrState().stateToString() : "Unknown";
    }
}
