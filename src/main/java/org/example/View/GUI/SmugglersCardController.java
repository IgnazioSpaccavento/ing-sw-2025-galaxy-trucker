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
 * Controller for the Smugglers card GUI (c_36/c_37).
 * Handles all stateful logic and UI for the Smugglers card.
 * Replicates exactly the same communication pattern as the main GUIController.
 */
public class SmugglersCardController {
    // --- FXML fields ---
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

    // --- Game context (same pattern as GUIController) ---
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

    // --- Smugglers state (same as TUI views) ---
    private enum SmugglersPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    private SmugglersPhase smugglersPhase = SmugglersPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final Map<Point, Point> doubleCannonToBattery = new HashMap<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    // --- Auto refresh timer (same pattern as GUIController) ---
    private Timer autoRefreshTimer;

    // --- Riferimento al controller principale (GUIController) ---
    private GUIController mainController;
    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
    }

    // --- Public context setters (same pattern as GUIController) ---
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
            // IMPORTANTE: Estrai anche il nickname dallo snapshot se non presente nel player
            if (this.currentNickname == null && snapshot.getPlayerNickname() != null) {
                this.currentNickname = snapshot.getPlayerNickname();
            }
        }

        // Log context for debugging (same as GUIController)
        System.out.println("[DEBUG] setGameContext - game: " + (this.game != null) +
                ", player: " + (this.player != null) +
                ", snapshot: " + (this.snapshot != null));
        System.out.println("[DEBUG] setGameContext - currentNickname: " + this.currentNickname);
        System.out.println("[DEBUG] setGameContext - serverStub: " + (this.serverStub != null));
        System.out.println("[DEBUG] setGameContext - currentGameName: " + this.currentGameName);

        if (this.snapshot != null && this.snapshot.getStateName() != null) {
            System.out.println("[DEBUG] setGameContext - snapshot state: " + this.snapshot.getStateName());
        }

        // Update view immediately
        updateSmugglersCardView();

        // Start auto refresh (same pattern as GUIController)
        startAutoRefresh();
    }

    @FXML
    public void initialize() {
        Platform.runLater(this::updateSmugglersCardView);
    }

    private void updateSmugglersCardView() {
        String state = (snapshot != null) ? snapshot.getStateName() : "";
        System.out.println("[DEBUG] updateSmugglersCardView - Stato attuale: '" + state + "'");

        // Reset UI state but PRESERVE user selections during the same phase
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;

        // IMPORTANTE: NON cancellare le selezioni se siamo nella stessa fase
        SmugglersPhase previousPhase = smugglersPhase;

        // Handle each specific state (exact same logic as TUI views)
        if (state.contains("Choose To Attack Smugglers")) {
            System.out.println("[DEBUG] Setting up CHOOSE_ATTACK phase");
            if (smugglersPhase != SmugglersPhase.CHOOSE_ATTACK) {
                // Solo cancella le selezioni se cambiamo fase
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.CHOOSE_ATTACK;
            declareCannonButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to fight the Smugglers or pass.");

        } else if (state.contains("Declare Cannon Power Smugglers")) {
            System.out.println("[DEBUG] Setting up DECLARE_CANNON phase");
            if (smugglersPhase != SmugglersPhase.DECLARE_CANNON) {
                // Solo cancella le selezioni se cambiamo fase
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
            System.out.println("[DEBUG] Setting up DEFEAT phase");
            if (smugglersPhase != SmugglersPhase.DEFEAT) {
                // Solo cancella le selezioni se cambiamo fase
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
            System.out.println("[DEBUG] Setting up VICTORY phase");
            if (smugglersPhase != SmugglersPhase.VICTORY) {
                // Solo cancella le selezioni se cambiamo fase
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
            System.out.println("[DEBUG] Unknown or NONE phase: '" + state + "'");
            if (smugglersPhase != SmugglersPhase.NONE) {
                // Solo cancella le selezioni se cambiamo fase
                selectedCannons.clear();
                doubleCannonToBattery.clear();
            }
            smugglersPhase = SmugglersPhase.NONE;
            setMessage("Smugglers card active - State: " + state);
        }

        System.out.println("[DEBUG] Final phase: " + smugglersPhase +
                ", cannonSelectionMode: " + cannonSelectionMode +
                ", batterySelectionMode: " + batterySelectionMode +
                ", selectedCannons preserved: " + selectedCannons.size() +
                ", doubleCannonToBattery preserved: " + doubleCannonToBattery.size());

        // Update the display
        displayPlayerShip();
        displayOpponentShips();
        updateButtonStates();
    }

    private void updateButtonStates() {
        System.out.println("[DEBUG] updateButtonStates - phase: " + smugglersPhase +
                ", cannonSelectionMode: " + cannonSelectionMode +
                ", selectedCannons: " + selectedCannons.size() +
                ", doubleCannonToBattery: " + doubleCannonToBattery.size() +
                ", batterySelectionMode: " + batterySelectionMode);

        // Controlla se tutti i doppi cannoni hanno le batterie assegnate
        boolean allDoubleCannonHaveBatteries = true;
        int doubleCannonCount = 0;

        if (currentShipGrid != null) {
            for (Point cannonPos : selectedCannons) {
                if (cannonPos.x < currentShipGrid.length && cannonPos.y < currentShipGrid[cannonPos.x].length) {
                    ComponentData comp = currentShipGrid[cannonPos.x][cannonPos.y];
                    if (comp != null && "DoubleCannon".equals(comp.getType())) {
                        doubleCannonCount++;
                        // Controlla se questo doppio cannone ha una batteria assegnata
                        boolean hasBattery = doubleCannonToBattery.containsKey(cannonPos);
                        if (!hasBattery) {
                            allDoubleCannonHaveBatteries = false;
                            System.out.println("[DEBUG] DoubleCannon at (" + cannonPos.x + "," + cannonPos.y + ") is missing battery");
                        }
                    }
                }
            }
        }

        System.out.println("[DEBUG] DoubleCannonCount: " + doubleCannonCount + ", allHaveBatteries: " + allDoubleCannonHaveBatteries);

        // Update button states based on current phase
        switch (smugglersPhase) {
            case CHOOSE_ATTACK:
                declareCannonButton.setDisable(false);
                passButton.setDisable(false);
                break;

            case DECLARE_CANNON:
                // Enable "Declare Cannon" only if:
                // 1. Almeno un cannone selezionato
                // 2. Tutti i DoubleCannon hanno la batteria associata
                // 3. Il numero di batterie è esattamente uguale al numero di DoubleCannon selezionati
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
                // Disabilita addCargoButton se non ci sono più cargo da aggiungere
                if (snapshot != null && snapshot.getSmugglersCard() != null) {
                    java.util.List<?> cargoToAddList = snapshot.getSmugglersCard().getCargo();
                    if (cargoToAddList == null || cargoToAddList.isEmpty()) {
                        addCargoButton.setDisable(true);
                    }
                }
                break;

            default:
                // All buttons disabled for unknown states
                break;
        }

        // Quit is always available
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
            System.out.println("[DEBUG] Cannot display player ship - missing data");
            return;
        }

        System.out.println("[DEBUG] displayPlayerShip called - phase: " + smugglersPhase +
                ", cannonSelectionMode: " + cannonSelectionMode);

        playerShipGrid.getChildren().clear();
        double size = 300;
        playerShipGrid.setPrefSize(size, size);
        playerShipGrid.setMinSize(size, size);
        playerShipGrid.setMaxSize(size, size);

        // Background image (same as GUIController)
        ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/images/cardboard-1.jpg")));
        bg.setFitWidth(size);
        bg.setFitHeight(size);
        bg.setPreserveRatio(false);

        GridPane grid = new GridPane();
        grid.setMouseTransparent(false);
        playerShipGrid.setMouseTransparent(false);

        ComponentData[][] shipGrid = snapshot.getPlayerShip().getShipGrid();

        // Same ship grid rendering as GUIController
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

                // Add component image (same as GUIController)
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

                // Styling based on selection (same logic as main controller)
                boolean isSelectedCannon = selectedCannons.contains(p);
                boolean isSelectedBattery = doubleCannonToBattery.containsValue(p);

                if (isSelectedCannon) {
                    cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3; -fx-background-color: rgba(255,255,0,0.15);");
                } else if (isSelectedBattery) {
                    cell.setStyle("-fx-border-color: #00BFFF; -fx-border-width: 3; -fx-background-color: rgba(0,191,255,0.15);");
                } else {
                    cell.setStyle("");
                }

                // INTERACTION LOGIC BASED ON PHASE (same as TUI logic)
                if (smugglersPhase == SmugglersPhase.DECLARE_CANNON && cannonSelectionMode) {
                    System.out.println("[DEBUG] Setting up interaction for cell (" + finalGameRow + "," + finalGameCol + ")");

                    // Cannon selection
                    if (comp != null && ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType()))) {
                        System.out.println("[DEBUG] Found cannon: " + comp.getType() + " at (" + finalGameRow + "," + finalGameCol + ")");

                        cell.setOnMouseClicked(e -> {
                            System.out.println("[DEBUG] Click on cannon: " + comp.getType() + " at (" + finalGameRow + "," + finalGameCol + ")");

                            if (selectedCannons.contains(p)) {
                                // Deselect cannon
                                selectedCannons.remove(p);
                                System.out.println("[DEBUG] Deselected cannon");

                                if ("DoubleCannon".equals(comp.getType())) {
                                    // Remove associated battery and reset mode
                                    batterySelectionMode = false;
                                    pendingDoubleCannon = null;
                                    // Rimuovi la batteria associata a questo doppio cannone
                                    doubleCannonToBattery.remove(p);
                                    setMessage("Double cannon deselected. Select cannons to use.");
                                }
                            } else {
                                // Select cannon
                                selectedCannons.add(p);
                                System.out.println("[DEBUG] Selected cannon");

                                if ("DoubleCannon".equals(comp.getType())) {
                                    // Controlla se questo doppio cannone ha già una batteria assegnata
                                    boolean hasAssignedBattery = doubleCannonToBattery.containsKey(p);

                                    if (!hasAssignedBattery) {
                                        // Activate battery selection mode for double cannon
                                        batterySelectionMode = true;
                                        pendingDoubleCannon = p;
                                        setMessage("Double cannon selected! Now click on a battery to assign to it.");
                                        System.out.println("[DEBUG] Activated battery selection mode for double cannon at (" + finalGameRow + "," + finalGameCol + ")");
                                    } else {
                                        setMessage("Double cannon with battery selected.");
                                    }
                                } else {
                                    setMessage("Single cannon selected. Select more cannons or declare your power.");
                                }
                            }

                            displayPlayerShip(); // Refresh display
                            updateButtonStates();
                        });

                        // Tooltip for cannons
                        Tooltip.install(cell, new Tooltip("Click to select/deselect " + comp.getType()));

                    }
                    // Battery selection (only if in battery mode)
                    else if (comp != null && "BatteryComponent".equals(comp.getType()) &&
                            batterySelectionMode && pendingDoubleCannon != null) {

                        System.out.println("[DEBUG] Found battery at (" + finalGameRow + "," + finalGameCol + ") - battery selection active");

                        cell.setOnMouseClicked(e -> {
                            System.out.println("[DEBUG] Click on battery at (" + finalGameRow + "," + finalGameCol + ")");

                            // Associa la batteria al DoubleCannon selezionato
                            doubleCannonToBattery.put(pendingDoubleCannon, p);
                            batterySelectionMode = false;
                            pendingDoubleCannon = null;
                            setMessage("Battery assigned to double cannon! Select more cannons or declare your power.");

                            displayPlayerShip();
                            updateButtonStates();
                        });

                        // Tooltip for selectable batteries
                        Tooltip.install(cell, new Tooltip("Click to assign battery to double cannon"));

                        // Special styling for selectable batteries
                        if (!doubleCannonToBattery.containsValue(p)) {
                            cell.setStyle("-fx-border-color: #ADD8E6; -fx-border-width: 2; -fx-background-color: rgba(173,216,230,0.1);");
                        }
                    }
                    else {
                        // Non-interactive cell in this mode
                        cell.setOnMouseClicked(null);
                    }
                }
                // Other phases (DEFEAT, VICTORY) - placeholder for now
                else if (smugglersPhase == SmugglersPhase.DEFEAT && comp != null && "CargoHold".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        System.out.println("[DEBUG] Remove cargo clicked");
                        sendRemoveCargoToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to remove cargo"));
                }
                else if (smugglersPhase == SmugglersPhase.DEFEAT && comp != null && "BatteryComponent".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        System.out.println("[DEBUG] Remove battery clicked");
                        sendRemoveBatteryToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to remove battery"));
                }
                else if (smugglersPhase == SmugglersPhase.VICTORY && comp != null && "CargoHold".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        System.out.println("[DEBUG] Add cargo clicked");
                        sendAddCargoToServer(finalGameRow, finalGameCol, "yellow"); // You can change color if you want
                    });
                    Tooltip.install(cell, new Tooltip("Click to add cargo"));
                }
                else if (smugglersPhase == SmugglersPhase.VICTORY && comp != null && "BatteryComponent".equals(comp.getType())) {
                    cell.setOnMouseClicked(e -> {
                        System.out.println("[DEBUG] Add battery clicked");
                        sendAddBatteryToServer(finalGameRow, finalGameCol);
                    });
                    Tooltip.install(cell, new Tooltip("Click to add battery"));
                }
                else {
                    // No interaction for this phase/component
                    cell.setOnMouseClicked(null);
                }

                // Mostra visivamente i cargo nei CargoHold
                if (comp != null && "CargoHold".equals(comp.getType()) && comp instanceof CargoHoldData cargoHoldData && cargoHoldData.getCargoColors() != null && !cargoHoldData.getCargoColors().isEmpty()) {
                    for (String cargoColor : cargoHoldData.getCargoColors()) {
                        // Mostra l'immagine cargo.png per ogni cargo presente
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

        System.out.println("[DEBUG] displayPlayerShip completed - selectedCannons: " + selectedCannons.size() +
                ", doubleCannonToBattery: " + doubleCannonToBattery.size());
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

    // --- Button Handlers (adattati all'ordine effettivo) ---
    @FXML
    public void onDeclareCannon(ActionEvent event) {
        System.out.println("[DEBUG] *** DECLARE CANNON BUTTON CLICKED ***");
        System.out.println("[DEBUG] Current phase: " + smugglersPhase);
        System.out.println("[DEBUG] Selected cannons: " + selectedCannons.size());
        System.out.println("[DEBUG] doubleCannonToBattery: " + doubleCannonToBattery.size());

        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            System.out.println("[DEBUG] Handling CHOOSE_ATTACK phase - attacking smugglers");
            sendPlayerActionToServer("ready"); // Sceglie di attaccare
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            System.out.println("[DEBUG] Handling DECLARE_CANNON phase - declaring cannon power");
            sendCannonSelectionToServer(); // Invia selezione cannoni e batterie
        } else {
            System.out.println("[DEBUG] Unexpected phase for Declare Cannon: " + smugglersPhase);
        }
    }

    @FXML
    public void onReady(ActionEvent event) {
        System.out.println("[DEBUG] *** READY BUTTON CLICKED ***");
        System.out.println("[DEBUG] Current phase: " + smugglersPhase);

        if (smugglersPhase == SmugglersPhase.VICTORY) {
            System.out.println("[DEBUG] Handling VICTORY phase - finishing reward collection");
            sendPlayerActionToServer("ready");
            goToDrawCardScene();
        } else if (smugglersPhase == SmugglersPhase.DEFEAT) {
            System.out.println("[DEBUG] Handling DEFEAT phase - finishing penalty");
            sendPlayerActionToServer("ready"); // Finisce penalità
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            System.out.println("[DEBUG] Handling DECLARE_CANNON phase - confirming cannon power");
            sendPlayerActionToServer("ready"); // Conferma potenza cannoni
        } else {
            System.out.println("[DEBUG] Unexpected phase for Ready: " + smugglersPhase);
        }
    }

    @FXML
    public void onChooseBattery(ActionEvent event) {
        System.out.println("[DEBUG] *** CHOOSE BATTERY BUTTON CLICKED ***");
        System.out.println("[DEBUG] Current phase: " + smugglersPhase);

        if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            System.out.println("[DEBUG] Activating battery selection mode");
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
            displayPlayerShip(); // Refresh to show battery selection mode
        } else {
            System.out.println("[DEBUG] Unexpected phase for Choose Battery: " + smugglersPhase);
        }
    }

    @FXML
    public void onPass(ActionEvent event) {
        System.out.println("[DEBUG] *** PASS BUTTON CLICKED ***");
        System.out.println("[DEBUG] Current phase: " + smugglersPhase);

        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            System.out.println("[DEBUG] Handling CHOOSE_ATTACK phase - fleeing from smugglers");
            sendPlayerActionToServer("pass"); // Sceglie di fuggire
        } else {
            System.out.println("[DEBUG] Unexpected phase for Pass: " + smugglersPhase);
        }
    }

    @FXML
    public void onAddCargo(ActionEvent event) {
        System.out.println("[DEBUG] *** ADD CARGO BUTTON CLICKED ***");
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            setMessage("Click on a cargo hold to add cargo from Smugglers");
        } else {
            System.out.println("[DEBUG] Unexpected phase for Add Cargo: " + smugglersPhase);
        }
    }

    @FXML
    public void onRemoveCargo(ActionEvent event) {
        System.out.println("[DEBUG] *** REMOVE CARGO BUTTON CLICKED ***");
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            setMessage("Click on a cargo hold to remove cargo as penalty");
        } else {
            System.out.println("[DEBUG] Unexpected phase for Remove Cargo: " + smugglersPhase);
        }
    }

    @FXML
    public void onAddBattery(ActionEvent event) {
        System.out.println("[DEBUG] *** ADD BATTERY BUTTON CLICKED ***");
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            setMessage("Click on a battery to add charge from Smugglers");
        } else {
            System.out.println("[DEBUG] Unexpected phase for Add Battery: " + smugglersPhase);
        }
    }

    @FXML
    public void onRemoveBattery(ActionEvent event) {
        System.out.println("[DEBUG] *** REMOVE BATTERY BUTTON CLICKED ***");
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            setMessage("Click on a battery to remove charge as penalty");
        } else {
            System.out.println("[DEBUG] Unexpected phase for Remove Battery: " + smugglersPhase);
        }
    }

    @FXML
    public void onQuit(ActionEvent event) {
        // TODO: Navigate back to main menu or previous screen (same as GUIController)
        System.out.println("[DEBUG] Quit button clicked");

        // DEBUG: Simula il cambio di stato per testare
        if (System.getProperty("DEBUG_MODE") != null) {
            simulateStateChange();
        }

        // Could call showMainMenu() if you have access to the main controller
    }

    // METODO DEBUG per simulare i cambi di stato
    private void simulateStateChange() {
        Platform.runLater(() -> {
            // Simula vittoria o sconfitta casualmente
            boolean victory = Math.random() > 0.5;

            String newStateName;
            if (victory) {
                newStateName = "Victory Smugglers";
                System.out.println("[DEBUG] Simulating VICTORY state");
            } else {
                newStateName = "Defeat Smugglers";
                System.out.println("[DEBUG] Simulating DEFEAT state");
            }

            // Crea uno snapshot mock con il nuovo stato
            if (snapshot != null) {
                // Aggiorna lo stato nel snapshot corrente
                snapshot.setStateName(newStateName);

                // Aggiorna la vista
                updateSmugglersCardView();

                System.out.println("[DEBUG] State simulated: " + newStateName);
            }
        });
    }

    // --- Server Communication Helpers (EXACT same pattern as GUIController) ---
    private void sendPlayerActionToServer(String action) {
        // Debug dettagliato per ogni azione
        System.out.println("[DEBUG] sendPlayerActionToServer called with action: " + action);
        System.out.println("[DEBUG] serverStub: " + (serverStub != null));
        System.out.println("[DEBUG] currentGameName: " + currentGameName);
        System.out.println("[DEBUG] currentNickname: " + currentNickname);

        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("[DEBUG] Sending action to server: " + action);

                switch (action) {
                    case "pass":
                        System.out.println("[DEBUG] Sending PassRequest");
                        serverStub.createNewRequest(currentGameName, new PassRequest(currentNickname));
                        break;
                    case "ready":
                        System.out.println("[DEBUG] Sending ReadyRequest");
                        serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                        break;
                    case "declareCannon":
                        System.out.println("[DEBUG] Sending ReadyRequest for declareCannon");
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
                        System.out.println("[DEBUG] Unknown action: " + action);
                        break;
                }

                System.out.println("[DEBUG] Action sent successfully: " + action);

                // Refresh state after action (same as GUIController)
                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(1000); // Wait longer for server processing
                            Platform.runLater(() -> {
                                System.out.println("[DEBUG] Triggering refresh after action: " + action);
                                refreshStateFromServer();
                            });
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });

            } else {
                setMessage("Error: Not connected to server");
                System.err.println("[DEBUG] Cannot send action - missing server connection");
                System.err.println("[DEBUG] Missing: serverStub=" + (serverStub == null) +
                        ", gameName=" + (currentGameName == null) +
                        ", nickname=" + (currentNickname == null));
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action);
            System.err.println("Error sending action: " + action + ", " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void sendCannonSelectionToServer() {
        // Debug info per capire cosa manca
        System.out.println("[DEBUG] sendCannonSelectionToServer called");
        System.out.println("[DEBUG] serverStub: " + (serverStub != null));
        System.out.println("[DEBUG] currentGameName: " + currentGameName);
        System.out.println("[DEBUG] currentNickname: " + currentNickname);
        System.out.println("[DEBUG] selectedCannons: " + selectedCannons.size());
        System.out.println("[DEBUG] doubleCannonToBattery: " + doubleCannonToBattery.size());

        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("[DEBUG] Sending cannon selection to server");
                System.out.println("[DEBUG] Selected cannons: " + selectedCannons);
                System.out.println("[DEBUG] doubleCannonToBattery: " + doubleCannonToBattery);

                // Invia solo per DoubleCannon
                for (Point cannon : selectedCannons) {
                    if (cannon.x < currentShipGrid.length && cannon.y < currentShipGrid[cannon.x].length) {
                        ComponentData comp = currentShipGrid[cannon.x][cannon.y];
                        if (comp != null && "DoubleCannon".equals(comp.getType())) {
                            System.out.println("[DEBUG] Sending DeclareDoubleCannonRequest for cannon at [" + cannon.x + ", " + cannon.y + "]");
                            serverStub.createNewRequest(currentGameName,
                                    new DeclareDoubleCannonRequest(currentNickname, cannon.x, cannon.y));
                            // Invia anche la batteria associata
                            Point battery = doubleCannonToBattery.get(cannon);
                            if (battery != null) {
                                System.out.println("[DEBUG] Sending ChooseBatteryRequest for battery at [" + battery.x + ", " + battery.y + "]");
                                serverStub.createNewRequest(currentGameName,
                                        new ChooseBatteryRequest(currentNickname, battery.x, battery.y));
                            } else {
                                System.out.println("[DEBUG] WARNING: DoubleCannon selected without battery!");
                            }
                        }
                        // Se è un SingleCannon, non fare nulla!
                    }
                }

                // Se ci sono cannoni selezionati e nessun DoubleCannon, invia comunque la dichiarazione
                boolean hasDoubleCannon = selectedCannons.stream().anyMatch(p -> {
                    ComponentData comp = currentShipGrid[p.x][p.y];
                    return comp != null && "DoubleCannon".equals(comp.getType());
                });
                if (!hasDoubleCannon && !selectedCannons.isEmpty()) {
                    System.out.println("[DEBUG] Sending ReadyRequest for SingleCannon selection");
                    serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                }

                setMessage("Cannon power declared! Waiting for battle resolution...");

                // Invia la ReadyRequest dopo un piccolo delay per dare tempo al server di processare le altre request
                new Thread(() -> {
                    try {
                        Thread.sleep(200); // 200ms di attesa
                        Platform.runLater(() -> {
                            try {
                                System.out.println("[DEBUG] Sending final ReadyRequest after all selections");
                                serverStub.createNewRequest(currentGameName, new ReadyRequest(currentNickname));
                                // Dopo l'invio, disabilita i bottoni e mostra messaggio di attesa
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
                System.err.println("[DEBUG] Cannot send cannon selection - missing server connection");
                System.err.println("[DEBUG] Missing: serverStub=" + (serverStub == null) +
                        ", gameName=" + (currentGameName == null) +
                        ", nickname=" + (currentNickname == null));
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection");
            System.err.println("Error sending cannon selection: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // --- Additional server communication helpers ---
    private void sendRemoveCargoToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                // You can choose the color to remove, here "yellow" as example
                serverStub.createNewRequest(currentGameName,
                        new RemoveCargoRequest(currentNickname, "yellow", x, y));
                setMessage("Cargo removal requested at [" + x + ", " + y + "]");

                // Refresh after action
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

    private void sendRemoveBatteryToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                        new RemoveBatteryRequest(currentNickname, x, y));
                setMessage("Battery removal requested at [" + x + ", " + y + "]");

                // Refresh after action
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

    // Mappa i nomi dei colori alle lettere accettate dal server
    private String mapColorToServerCode(String color) {
        if (color == null) return "y";
        return switch (color.toLowerCase()) {
            case "yellow", "y" -> "y";
            case "red", "r" -> "r";
            case "green", "g" -> "g";
            case "blue", "b" -> "b";
            default -> "y"; // fallback su yellow
        };
    }

    private void sendAddCargoToServer(int x, int y, String color) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                String serverColor = mapColorToServerCode(color);
                serverStub.createNewRequest(currentGameName,
                        new AddCargoRequest(currentNickname, serverColor, x, y));
                setMessage("Cargo addition requested at [" + x + ", " + y + "]");

                // Refresh after action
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

    private void sendAddBatteryToServer(int x, int y) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                        new ChooseBatteryRequest(currentNickname, x, y));
                setMessage("Battery addition requested at [" + x + ", " + y + "]");

                // Refresh after action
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

    // --- Auto refresh functionality (same pattern as GUIController) ---
    private void startAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
        }

        autoRefreshTimer = new Timer(true);
        autoRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                // NON fare refresh automatico durante le selezioni attive
                if (!isUserInteracting()) {
                    refreshStateFromServer();
                }
            }
        }, 5000, 5000); // Refresh meno frequentemente e con delay maggiore

        System.out.println("[DEBUG] Auto refresh started for Smugglers card (slower pace)");
    }

    // Metodo per sapere se l'utente sta interagendo
    private boolean isUserInteracting() {
        return (smugglersPhase == SmugglersPhase.DECLARE_CANNON &&
                (cannonSelectionMode || batterySelectionMode ||
                        !selectedCannons.isEmpty() || !doubleCannonToBattery.isEmpty()));
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
            System.out.println("[DEBUG] Auto refresh stopped for Smugglers card");
        }
    }

    private void refreshStateFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            System.out.println("[DEBUG] refreshStateFromServer skipped - missing connection info");
            return;
        }

        try {
            System.out.println("[DEBUG] refreshStateFromServer - fetching fresh snapshot...");

            // Fetch fresh snapshot from server (same as GUIController)
            GameStateSnapshot freshSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);

            if (freshSnapshot != null) {
                String newState = freshSnapshot.getStateName();
                String oldState = (snapshot != null) ? snapshot.getStateName() : "null";

                System.out.println("[DEBUG] refreshStateFromServer - old state: '" + oldState + "'");
                System.out.println("[DEBUG] refreshStateFromServer - new state: '" + newState + "'");

                Platform.runLater(() -> {
                    // Update our state with fresh data
                    this.snapshot = freshSnapshot;

                    if (freshSnapshot.getPlayerShip() != null) {
                        this.currentShipGrid = freshSnapshot.getPlayerShip().getShipGrid();
                    }

                    // Check if we need to transition to a different state
                    String currentState = freshSnapshot.getStateName();
                    if (currentState != null) {
                        // If no longer in a Smugglers state, we might need to transition out
                        if (!currentState.contains("Smugglers")) {
                            System.out.println("[DEBUG] No longer in Smugglers state: " + currentState);
                            stopAutoRefresh();
                            
                            // DELAY per dare tempo al server di notificare tutti i client
                            System.out.println("[DEBUG] Waiting 1 second for server to notify all clients...");
                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000); // 1 secondo di attesa
                                    Platform.runLater(() -> {
                                        System.out.println("[DEBUG] Changing to DrawCard scene after delay");
                                        goToDrawCardScene();
                                    });
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            }).start();
                            return;
                        }
                    }

                    // --- LOGICA: se siamo in VICTORY e cargo è vuoto, invia ReadyRequest e cambia scena ---
                    if (currentState != null && currentState.contains("Victory Smugglers") && snapshot != null && snapshot.getSmugglersCard() != null) {
                        java.util.List<?> cargoToAddList = snapshot.getSmugglersCard().getCargo();
                        if (cargoToAddList == null || cargoToAddList.isEmpty()) {
                            System.out.println("[DEBUG] Tutti i cargo aggiunti, invio ReadyRequest e cambio scena automaticamente");
                            sendPlayerActionToServer("ready");
                            goToDrawCardScene();
                            return;
                        }
                    }

                    // Update the view with fresh data
                    updateSmugglersCardView();
                });
            } else {
                System.out.println("[DEBUG] refreshStateFromServer - received null snapshot");
            }

        } catch (Exception e) {
            System.err.println("[DEBUG] Error refreshing Smugglers state from server: " + e.getMessage());
            e.printStackTrace();
            // Don't spam the user with error messages during auto-refresh
        }
    }

    // --- Cleanup method (same pattern as GUIController) ---
    public void cleanup() {
        stopAutoRefresh();

        // Clear selections
        selectedCannons.clear();
        doubleCannonToBattery.clear();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        smugglersPhase = SmugglersPhase.NONE;

        System.out.println("[DEBUG] Smugglers card controller cleaned up");
    }

    // --- Utility methods for integration with main controller ---
    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;

        System.out.println("[DEBUG] Server context updated - serverStub: " + (serverStub != null) +
                ", gameName: " + currentGameName + ", serverIp: " + serverIp);
    }

    public void updateClientContext(Object rmiClient, Object tcpClient, Object virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;

        System.out.println("[DEBUG] Client context updated");
    }

    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;

        System.out.println("[DEBUG] Player context updated - color: " + selectedColorCache);
    }

    // --- Debug/status methods ---
    public SmugglersPhase getCurrentPhase() {
        return smugglersPhase;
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

    public List<Point> getSelectedBatteries() {
        return new ArrayList<>(doubleCannonToBattery.values());
    }

    public String getCurrentStateName() {
        return snapshot != null ? snapshot.getStateName() : "Unknown";
    }

    // --- PATCH: cambio scena robusto ---
    private void goToDrawCardScene() {
        if (mainController != null) {
            mainController.showDrawCard();
        } else {
            setMessage("[ERRORE] Impossibile cambiare scena: mainController non disponibile!");
            System.err.println("[ERRORE] Impossibile cambiare scena: mainController non disponibile!");
        }
    }
}