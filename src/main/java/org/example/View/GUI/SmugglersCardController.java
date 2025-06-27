package org.example.View.GUI;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Timer;

import org.example.Game;
import org.example.Network.DTO.Component.CargoHoldData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.ChooseBatteryRequest;
import org.example.Network.RequestHandlers.DeclareDoubleCannonRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Controller for the Smugglers adventure card GUI.
 *
 * This controller manages the user interface for the Smugglers adventure card,
 * which represents smuggler encounters in the Galaxy Trucker game. It handles
 * combat mechanics, cannon and battery selection, cargo and battery management,
 * and displays ship information during smuggler encounters.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class SmugglersCardController {
    /** The image view displaying the smugglers card */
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
    /** Button for removing cargo */
    @FXML private Button removeCargoButton;
    /** Button for adding cargo */
    @FXML private Button addCargoButton;
    /** Button for removing batteries */
    @FXML private Button removeBatteryButton;
    /** Button for adding batteries */
    @FXML private Button addBatteryButton;
    /** Button for quitting the current game */
    @FXML private Button quitButton;
    /** Label for displaying messages to the player */
    @FXML private Label messageLabel;

    /** Current game instance */
    public Game game;
    /** Current player instance */
    public Player player;
    /** Current game state snapshot */
    public GameStateSnapshot snapshot;
    /** Current ship grid */
    public ComponentData[][] currentShipGrid;
    /** Current player's nickname */
    public String currentNickname;
    /** Server stub for RMI communication */
    public VirtualServer serverStub;
    /** Name of the current game session */
    public String currentGameName;
    /** IP address of the server */
    public String serverIp;
    /** RMI client for network communication */
    public Object rmiClient;
    /** TCP client for network communication */
    public Object tcpClient;
    /** Virtual view for client-server communication */
    public Object virtualView;
    /** Cached selected player color */
    public String selectedColorCache;

    /** Enumeration of different smugglers phases */
    private enum SmugglersPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    /** Current phase of the smugglers card */
    private SmugglersPhase smugglersPhase = SmugglersPhase.NONE;
    /** List of selected cannon positions */
    private final List<Point> selectedCannons = new ArrayList<>();
    /** Map of double cannon positions to battery positions */
    private final Map<Point, Point> doubleCannonToBattery = new HashMap<>();
    /** Flag indicating if cannon selection mode is active */
    private boolean cannonSelectionMode = false;
    /** Flag indicating if battery selection mode is active */
    private boolean batterySelectionMode = false;
    /** Pending double cannon position */
    private Point pendingDoubleCannon = null;

    /** Timer for auto-refreshing the view */
    private Timer autoRefreshTimer;

    /** Reference to the main GUI controller */
    private GUIController mainController;

    /**
     * Sets the main GUI controller reference.
     *
     * @param mainController the main GUI controller
     */
    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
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
        this.snapshot = snapshot;

        if (player != null) {
            this.currentNickname = player.getNickname();
        }
        if (snapshot != null) {
            if (snapshot.getPlayerShip() != null) {
                this.currentShipGrid = snapshot.getPlayerShip().getShipGrid();
            }
            if (this.currentNickname == null && snapshot.getPlayerNickname() != null) {
                this.currentNickname = snapshot.getPlayerNickname();
            }
        }

        updateSmugglersCardView();

        startAutoRefresh();
    }

    /**
     * Initializes the controller and updates the view.
     */
    @FXML
    public void initialize() {
        Platform.runLater(this::updateSmugglersCardView);
    }

    /**
     * Updates the smugglers card view based on the current game state.
     */
    private void updateSmugglersCardView() {
        String state = (snapshot != null) ? snapshot.getStateName() : "";
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;

        SmugglersPhase previousPhase = smugglersPhase;

        if (state.contains("Choose To Attack Smugglers")) {
            if (smugglersPhase != SmugglersPhase.CHOOSE_ATTACK) {
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.CHOOSE_ATTACK;
            declareCannonButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to fight the Smugglers or pass.");

        } else if (state.contains("Declare Cannon Power Smugglers")) {
            if (smugglersPhase != SmugglersPhase.DECLARE_CANNON) {
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.DECLARE_CANNON;
            declareCannonButton.setDisable(false);
            chooseBatteryButton.setDisable(false);
            quitButton.setDisable(false);
            cannonSelectionMode = true;
            setMessage("Select cannons to use. For double cannons, select a battery.");

        } else if (state.contains("Defeat Smugglers")) {
            if (smugglersPhase != SmugglersPhase.DEFEAT) {
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.DEFEAT;
            removeCargoButton.setDisable(false);
            removeBatteryButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Remove cargo or batteries as penalty.");

        } else if (state.contains("Victory Smugglers")) {
            if (smugglersPhase != SmugglersPhase.VICTORY) {
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.VICTORY;
            addCargoButton.setDisable(false);
            addBatteryButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Add cargo from Smugglers as reward.");

        } else {
            if (smugglersPhase != SmugglersPhase.NONE) {
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.NONE;
            setMessage("Smugglers card active - State: " + state);
        }

        displayPlayerShip();
        displayOpponentShips();
        updateButtonStates();
    }

    private void updateButtonStates() {
        boolean allDoubleCannonHaveBatteries = true;
        int doubleCannonCount = 0;

        if (currentShipGrid != null) {
            for (Point cannonPos : selectedCannons) {
                if (cannonPos.x < currentShipGrid.length && cannonPos.y < currentShipGrid[cannonPos.x].length) {
                    ComponentData comp = currentShipGrid[cannonPos.x][cannonPos.y];
                    if (comp != null && "DoubleCannon".equals(comp.getType())) {
                        doubleCannonCount++;
                        boolean hasBattery = doubleCannonToBattery.containsKey(cannonPos);
                        if (!hasBattery) {
                            allDoubleCannonHaveBatteries = false;
                        }
                    }
                }
            }
        }
        switch (smugglersPhase) {
            case CHOOSE_ATTACK:
                declareCannonButton.setDisable(false);
                passButton.setDisable(false);
                break;

            case DECLARE_CANNON:
                boolean canDeclare = !selectedCannons.isEmpty() && allDoubleCannonHaveBatteries && (doubleCannonToBattery.size() == doubleCannonCount);
                declareCannonButton.setDisable(!canDeclare);

                if (!canDeclare) {
                    if (doubleCannonCount > 0 && !allDoubleCannonHaveBatteries) {
                        setMessage("Assegna una batteria a ogni doppio cannone!");
                    } else if (doubleCannonToBattery.size() != doubleCannonCount) {
                        setMessage("Il numero di batterie deve essere uguale ai doppi cannoni selezionati!");
                    } else {
                        setMessage("Seleziona almeno un cannone valido per dichiarare.");
                    }
                } else {
                    setMessage("Pronto a dichiarare la potenza! Clicca 'Declare Cannon'.");
                }

                chooseBatteryButton.setDisable(!batterySelectionMode);
                break;

            case DEFEAT:
                removeCargoButton.setDisable(false);
                removeBatteryButton.setDisable(false);
                readyButton.setDisable(false);
                break;

            case VICTORY:
                addCargoButton.setDisable(false);
                addBatteryButton.setDisable(false);
                readyButton.setDisable(false);
                if (snapshot != null && snapshot.getSmugglersCard() != null) {
                    List<?> cargoToAddList = snapshot.getSmugglersCard().getCargo();
                    if (cargoToAddList == null || cargoToAddList.isEmpty()) {
                        addCargoButton.setDisable(true);
                    }
                }
                break;

            default:
                break;
        }

        quitButton.setDisable(false);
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
    }

    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

    private void displayPlayerShip() {
        if (playerShipGrid == null || snapshot == null || snapshot.getPlayerShip() == null) {
            return;
        }

        playerShipGrid.getChildren().clear();
        double size = 300;
        playerShipGrid.setPrefSize(size, size);
        playerShipGrid.setMinSize(size, size);
        playerShipGrid.setMaxSize(size, size);

        ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/images/cardboard-1.jpg")));
        bg.setFitWidth(size);
        bg.setFitHeight(size);
        bg.setPreserveRatio(false);

        GridPane grid = new GridPane();
        grid.setMouseTransparent(false);
        playerShipGrid.setMouseTransparent(false);

        ComponentData[][] shipGrid = snapshot.getPlayerShip().getShipGrid();

        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                final int finalGameRow = gameRow;
                final int finalGameCol = gameCol;

                StackPane cell = new StackPane();
                cell.setPrefSize(40, 40);
                cell.setMinSize(40, 40);
                cell.setMaxSize(40, 40);

                final ComponentData comp;
                if (finalGameRow < shipGrid.length && finalGameCol < shipGrid[finalGameRow].length) {
                    comp = shipGrid[finalGameRow][finalGameCol];
                } else {
                    comp = null;
                }

                javafx.scene.image.ImageView img = null;
                if (comp != null) {
                    if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                        img = ComponentImageManager.getImageForComponent(comp, 36, 36, 0,
                                snapshot.getPlayerShip().getPlayerColor());
                    } else {
                        img = ComponentImageManager.getImageForComponent(comp, 36, 36);
                    }
                }
                if (img != null) {
                    cell.getChildren().add(img);
                }

                final Point p = new Point(finalGameRow, finalGameCol);

                boolean isSelectedCannon = selectedCannons.contains(p);
                boolean isSelectedBattery = doubleCannonToBattery.containsValue(p);

                if (isSelectedCannon) {
                    cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3; -fx-background-color: rgba(255,255,0,0.15);");
                } else if (isSelectedBattery) {
                    cell.setStyle("-fx-border-color: #00BFFF; -fx-border-width: 3; -fx-background-color: rgba(0,191,255,0.15);");
                } else {
                    cell.setStyle("");
                }

                if (smugglersPhase == SmugglersPhase.DECLARE_CANNON && cannonSelectionMode) {
                    if (comp != null && ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType()))) {

                        cell.setOnMouseClicked(e -> {
                            if (selectedCannons.contains(p)) {
                                selectedCannons.remove(p);

                                if ("DoubleCannon".equals(comp.getType())) {
                                    batterySelectionMode = false;
                                    pendingDoubleCannon = null;
                                    doubleCannonToBattery.remove(p);
                                    setMessage("Double cannon deselected. Select cannons to use.");
                                }
                            } else {
                                selectedCannons.add(p);
                                if ("DoubleCannon".equals(comp.getType())) {
                                    boolean hasAssignedBattery = doubleCannonToBattery.containsKey(p);

                                    if (!hasAssignedBattery) {
                                        batterySelectionMode = true;
                                        pendingDoubleCannon = p;
                                        setMessage("Double cannon selected! Now click on a battery to assign to it.");
                                    } else {
                                        setMessage("Double cannon with battery selected.");
                                    }
                                } else {
                                    setMessage("Single cannon selected. Select more cannons or declare your power.");
                                }
                            }

                            displayPlayerShip();
                            updateButtonStates();
                        });
                        Tooltip.install(cell, new Tooltip("Click to select/deselect " + comp.getType()));

                    }
                    else if (comp != null && "BatteryComponent".equals(comp.getType()) &&
                            batterySelectionMode && pendingDoubleCannon != null) {

                        cell.setOnMouseClicked(e -> {

                            doubleCannonToBattery.put(pendingDoubleCannon, p);
                            batterySelectionMode = false;
                            pendingDoubleCannon = null;
                            setMessage("Battery assigned to double cannon! Select more cannons or declare your power.");

                            displayPlayerShip();
                            updateButtonStates();
                        });

                        Tooltip.install(cell, new Tooltip("Click to assign battery to double cannon"));

                        if (!doubleCannonToBattery.containsValue(p)) {
                            cell.setStyle("-fx-border-color: #ADD8E6; -fx-border-width: 2; -fx-background-color: rgba(173,216,230,0.1);");
                        }
                    }
                    else {
                        cell.setOnMouseClicked(null);
                    }
                }
                else if (smugglersPhase == SmugglersPhase.DEFEAT && comp != null && "CargoHold".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        sendRemoveCargoToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to remove cargo"));
                }
                else if (smugglersPhase == SmugglersPhase.DEFEAT && comp != null && "BatteryComponent".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        sendRemoveBatteryToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to remove battery"));
                }
                else if (smugglersPhase == SmugglersPhase.VICTORY && comp != null && "CargoHold".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        sendAddCargoToServer(finalGameRow, finalGameCol, "yellow");
                    });
                    Tooltip.install(cell, new Tooltip("Click to add cargo"));
                }
                else if (smugglersPhase == SmugglersPhase.VICTORY && comp != null && "BatteryComponent".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        sendAddBatteryToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to add battery"));
                }
                else {
                    cell.setOnMouseClicked(null);
                }

                if (comp != null && "CargoHold".equals(comp.getType()) && comp instanceof CargoHoldData cargoHoldData && cargoHoldData.getCargoColors() != null && !cargoHoldData.getCargoColors().isEmpty()) {
                    for (String cargoColor : cargoHoldData.getCargoColors()) {
                        ImageView cargoImg = new ImageView(new Image(getClass().getResourceAsStream("/images/cargo.png")));
                        cargoImg.setFitWidth(18);
                        cargoImg.setFitHeight(18);
                        cargoImg.setPreserveRatio(true);
                        cell.getChildren().add(cargoImg);
                    }
                }

                int gridCol = finalGameCol - 4;
                int gridRow = finalGameRow - 5;
                grid.add(cell, gridCol, gridRow);
            }
        }

        grid.setHgap(0);
        grid.setVgap(0);
        grid.setPadding(javafx.geometry.Insets.EMPTY);
        grid.setAlignment(javafx.geometry.Pos.CENTER);
        grid.setMouseTransparent(false);

        playerShipGrid.getChildren().add(bg);
        playerShipGrid.getChildren().add(grid);

        updateButtonStates();
    }

    private void displayOpponentShips() {
        if (opponentShipsContainer == null || snapshot == null) return;

        opponentShipsContainer.getChildren().clear();
        var opponents = snapshot.getOtherPlayersShips();

        if (opponents != null && !opponents.isEmpty()) {
            for (var entry : opponents.entrySet()) {
                PlayerShipData opp = entry.getValue();
                if (opp == null) continue;

                VBox shipContainer = new VBox(5);
                shipContainer.setAlignment(Pos.CENTER);

                Label nameLabel = new Label(opp.getPlayerNickname() +
                        (opp.getPlayerColor() != null ? " (" + opp.getPlayerColor() + ")" : ""));
                nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");

                StackPane shipPane = new StackPane();
                double size = 120;
                shipPane.setPrefSize(size, size);
                shipPane.setMinSize(size, size);
                shipPane.setMaxSize(size, size);

                ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/images/cardboard-1.jpg")));
                bg.setFitWidth(size);
                bg.setFitHeight(size);
                bg.setPreserveRatio(false);

                GridPane grid = new GridPane();
                ComponentData[][] shipGrid = opp.getShipGrid();

                for (int gameRow = 5; gameRow <= 9; gameRow++) {
                    for (int gameCol = 4; gameCol <= 10; gameCol++) {
                        StackPane cell = new StackPane();
                        cell.setPrefSize(20, 20);
                        cell.setMinSize(20, 20);
                        cell.setMaxSize(20, 20);

                        ComponentData comp = null;
                        if (gameRow < shipGrid.length && gameCol < shipGrid[gameRow].length) {
                            comp = shipGrid[gameRow][gameCol];
                        }

                        javafx.scene.image.ImageView img = null;
                        if (comp != null) {
                            if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                                img = ComponentImageManager.getImageForComponent(comp, 18, 18, 0, opp.getPlayerColor());
                            } else {
                                img = ComponentImageManager.getImageForComponent(comp, 18, 18);
                            }
                        }
                        if (img != null) {
                            cell.getChildren().add(img);
                        }

                        int gridCol = gameCol - 4;
                        int gridRow = gameRow - 5;
                        grid.add(cell, gridCol, gridRow);
                    }
                }

                grid.setHgap(0);
                grid.setVgap(0);
                grid.setPadding(javafx.geometry.Insets.EMPTY);
                grid.setAlignment(Pos.CENTER);
                grid.setMouseTransparent(true);

                shipPane.getChildren().addAll(bg, grid);
                shipContainer.getChildren().addAll(nameLabel, shipPane);
                opponentShipsContainer.getChildren().add(shipContainer);
            }
        } else {
            opponentShipsContainer.getChildren().add(new Label("No opponent ships available."));
        }
    }

    @FXML
    public void onDeclareCannon(ActionEvent event) {

        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("ready");
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        } else {
            System.out.println("Unexpected phase for Declare Cannon: " + smugglersPhase);
        }
    }

    @FXML
    public void onReady(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("ready");
            goToDrawCardScene();
        } else if (smugglersPhase == SmugglersPhase.DEFEAT) {
            sendPlayerActionToServer("ready");
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            sendPlayerActionToServer("ready");
        }
    }

    @FXML
    public void onChooseBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
            displayPlayerShip();
        }
    }

    @FXML
    public void onPass(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        }
    }

    @FXML
    public void onAddCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            setMessage("Click on a cargo hold to add cargo from Smugglers");
        }
    }

    @FXML
    public void onRemoveCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            setMessage("Click on a cargo hold to remove cargo as penalty");
        }
    }

    @FXML
    public void onAddBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            setMessage("Click on a battery to add charge from Smugglers");
        }
    }

    @FXML
    public void onRemoveBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            setMessage("Click on a battery to remove charge as penalty");
        }
    }

    /**
     * Sends a player action to the server based on the specified action string and current phase.
     * @param action the action to send (e.g., "ready", "pass", "declareCannon", "addCargo", "removeCargo", "addBattery", "removeBattery")
     */
    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {

                switch (action) {
                    case "pass":
                        serverStub.createNewRequest(currentGameName, new PassRequest(currentNickname));
                        break;
                    case "ready":
                        serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                        break;
                    case "declareCannon":
                        serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                        break;
                    case "addCargo":
                        setMessage("Click on a cargo hold to add cargo");
                        break;
                    case "removeCargo":
                        setMessage("Click on a cargo hold to remove cargo");
                        break;
                    case "addBattery":
                        setMessage("Click on a battery to add charge");
                        break;
                    case "removeBattery":
                        setMessage("Click on a battery to remove charge");
                        break;
                    default:
                        break;
                }

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            Platform.runLater(() -> {
                                refreshStateFromServer();
                            });
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });

            } else {
                setMessage("Error: Not connected to server");
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action);
            System.err.println("Error sending action: " + action + ", " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends the selected cannons and batteries to the server for cannon declaration.
     */
    private void sendCannonSelectionToServer() {

        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                for (Point cannon : selectedCannons) {
                    if (cannon.x < currentShipGrid.length && cannon.y < currentShipGrid[cannon.x].length) {
                        ComponentData comp = currentShipGrid[cannon.x][cannon.y];
                        if (comp != null && "DoubleCannon".equals(comp.getType())) {
                            serverStub.createNewRequest(currentGameName,
                                    new DeclareDoubleCannonRequest(currentNickname, cannon.x, cannon.y));
                            Point battery = doubleCannonToBattery.get(cannon);
                            if (battery != null) {
                                serverStub.createNewRequest(currentGameName,
                                        new ChooseBatteryRequest(currentNickname, battery.x, battery.y));
                            }
                        }
                    }
                }

                boolean hasDoubleCannon = selectedCannons.stream().anyMatch(p -> {
                    ComponentData comp = currentShipGrid[p.x][p.y];
                    return comp != null && "DoubleCannon".equals(comp.getType());
                });
                if (!hasDoubleCannon && !selectedCannons.isEmpty()) {
                    serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                }

                setMessage("Cannon power declared! Waiting for battle resolution...");

                new Thread(() -> {
                    try {
                        Thread.sleep(200);
                        Platform.runLater(() -> {
                            try {
                                serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                                declareCannonButton.setDisable(true);
                                chooseBatteryButton.setDisable(true);
                                setMessage("Attendi la risoluzione dello scontro con gli Smugglers...");
                            } catch (Exception e) {
                                setMessage("Error sending final ReadyRequest");
                                System.err.println("Error sending final ReadyRequest: " + e.getMessage());
                                e.printStackTrace();
                            }
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();

            } else {
                setMessage("Error: Not connected to server");
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection");
            System.err.println("Error sending cannon selection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends a request to the server to remove cargo from the specified position.
     * @param x the row of the cargo hold
     * @param y the column of the cargo hold
     */
    private void sendRemoveCargoToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                        new RemoveCargoRequest(currentNickname, "yellow", x, y));
                setMessage("Cargo removal requested at [" + x + ", " + y + "]");
                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(500);
                            Platform.runLater(this::refreshStateFromServer);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });
            }
        } catch (Exception e) {
            setMessage("Error removing cargo");
            System.err.println("Error removing cargo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends a request to the server to remove a battery from the specified position.
     * @param x the row of the battery
     * @param y the column of the battery
     */
    private void sendRemoveBatteryToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                        new RemoveBatteryRequest(currentNickname, x, y));
                setMessage("Battery removal requested at [" + x + ", " + y + "]");

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(500);
                            Platform.runLater(this::refreshStateFromServer);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });
            }
        } catch (Exception e) {
            setMessage("Error removing battery");
            System.err.println("Error removing battery: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Maps a color string to the server code for cargo color.
     * @param color the color string (e.g., "yellow", "red", "green", "blue")
     * @return the server code for the color ("y", "r", "g", "b")
     */
    private String mapColorToServerCode(String color) {
        if (color == null) return "y";
        return switch (color.toLowerCase()) {
            case "yellow", "y" -> "y";
            case "red", "r" -> "r";
            case "green", "g" -> "g";
            case "blue", "b" -> "b";
            default -> "y";
        };
    }

    /**
     * Sends a request to the server to add cargo to the specified position.
     * @param x the row of the cargo hold
     * @param y the column of the cargo hold
     * @param color the color of the cargo to add
     */
    private void sendAddCargoToServer(int x, int y, String color) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                String serverColor = mapColorToServerCode(color);
                serverStub.createNewRequest(currentGameName,
                        new AddCargoRequest(currentNickname, serverColor, x, y));
                setMessage("Cargo addition requested at [" + x + ", " + y + "]");

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(500);
                            Platform.runLater(this::refreshStateFromServer);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });
            }
        } catch (Exception e) {
            setMessage("Error adding cargo");
            System.err.println("Error adding cargo: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Sends a request to the server to add a battery to the specified position.
     * @param x the row of the battery
     * @param y the column of the battery
     */
    private void sendAddBatteryToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                        new ChooseBatteryRequest(currentNickname, x, y));
                setMessage("Battery addition requested at [" + x + ", " + y + "]");

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(500);
                            Platform.runLater(this::refreshStateFromServer);
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });
            }
        } catch (Exception e) {
            setMessage("Error adding battery");
            System.err.println("Error adding battery: " + e.getMessage());
            e.printStackTrace();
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
        }, 5000, 5000);
    }

    /**
     * Checks if the user is currently interacting with the UI (e.g., selecting cannons or batteries).
     * @return true if the user is interacting, false otherwise
     */
    private boolean isUserInteracting() {
        return (smugglersPhase == SmugglersPhase.DECLARE_CANNON &&
                (cannonSelectionMode || batterySelectionMode ||
                        !selectedCannons.isEmpty() || !doubleCannonToBattery.isEmpty()));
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
            GameStateSnapshot freshSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);

            if (freshSnapshot != null) {
                String newState = freshSnapshot.getStateName();
                String oldState = (snapshot != null) ? snapshot.getStateName() : "null";

                Platform.runLater(() -> {
                    this.snapshot = freshSnapshot;

                    if (freshSnapshot.getPlayerShip() != null) {
                        this.currentShipGrid = freshSnapshot.getPlayerShip().getShipGrid();
                    }

                    String currentState = freshSnapshot.getStateName();
                    if (currentState != null) {
                        if (!currentState.contains("Smugglers")) {
                            stopAutoRefresh();

                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000);
                                    Platform.runLater(() -> {
                                        goToDrawCardScene();
                                    });
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            }).start();
                            return;
                        }
                    }

                    if (currentState != null && currentState.contains("Victory Smugglers") && snapshot != null && snapshot.getSmugglersCard() != null) {
                        java.util.List<?> cargoToAddList = snapshot.getSmugglersCard().getCargo();
                        if (cargoToAddList == null || cargoToAddList.isEmpty()) {
                            sendPlayerActionToServer("ready");
                            goToDrawCardScene();
                            return;
                        }
                    }

                    updateSmugglersCardView();
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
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

    /**
     * Navigates to the draw card scene using the main controller.
     * Displays an error message if the main controller is not available.
     */
    private void goToDrawCardScene() {
        if (mainController != null) {
            mainController.showDrawCard();
        } else {
            setMessage("[ERRORE] Impossibile cambiare scena: mainController non disponibile!");
            System.err.println("[ERRORE] Impossibile cambiare scena: mainController non disponibile!");
        }
    }
}