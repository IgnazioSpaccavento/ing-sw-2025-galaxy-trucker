package org.example.View.GUI;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;
import java.util.stream.Collectors;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.PopulateShipStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.DrawCardRequest;
import org.example.Network.RequestHandlers.LeaveDeckRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Main controller for the JavaFX GUI of Galaxy Trucker.
 *
 * Gestisce la logica di tutte le schermate, la connessione al server, la gestione degli eventi,
 * la sincronizzazione dello stato di gioco, la transizione tra le varie fasi e la comunicazione
 * con il server tramite RMI/TCP. Coordina i controller delle carte, la costruzione della nave,
 * la waiting room, la gestione degli errori e le interazioni utente.
 *
 * <p>Questa classe è molto estesa e funge da entry point per tutte le operazioni lato client GUI.</p>
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class GUIController implements ViewController, PropertyChangeListener {

    /**
     * Campo statico per la cache del colore selezionato dall'utente.
     */
    public static String SELECTED_COLOR_CACHE = null;

    /**
     * Costruttore di default. L'inizializzazione avviene tramite FXML.
     */
    public GUIController() {}

    @FXML private TextField serverIpField;

    @FXML public TextField gameNameField;
    @FXML public TextField nicknameField;
    @FXML public ToggleButton level1Button, level2Button;
    @FXML public ToggleButton players2Button, players3Button, players4Button;
    @FXML public ToggleButton redButton, blueButton, greenButton, yellowButton;

    @FXML public ComboBox<String> gameComboBox;

    @FXML private Label gameNameLabel, playerCountLabel;
    @FXML private ListView<String> playersListView;
    @FXML private GridPane gridPane;
    @FXML private GridPane shipGridPane;
    @FXML private ImageView shipBackgroundImage;

    @FXML private Button refreshButton;
    @FXML private Button confirmButton;
    @FXML private Button backButton;
    @FXML private Label connectionStatusLabel;
    @FXML private Button testConnectionButton;
    @FXML private Button connectButton;
    @FXML private ProgressIndicator connectionProgressIndicator;
    @FXML private ScrollPane messageScrollPane;
    @FXML private Label connectedServerLabel;
    @FXML private Label activeGamesLabel;
    @FXML private ScrollPane errorScrollPane;
    @FXML private TextArea errorArea;
    @FXML private GridPane drawCardPlayerShipGrid;
    @FXML private ImageView drawCardDeckImage;
    @FXML private HBox drawCardOpponentShipsContainer;

    @FXML private Button readyButton;
    @FXML private Button removeButton;


    @FXML private Button finishShipButton;



    @FXML private Label populateInstructionsLabel;
    @FXML private Label populateMessageLabel;
    @FXML private GridPane populateShipGridPane;
    @FXML private TextArea recentChangesArea;
    @FXML private VBox playerStatusContainer;

    private boolean inErrorCorrection = false;
    private boolean removeModeActive = false;

    private boolean isServerConnected = false;
    private VirtualServer connectedServerStub = null;

    private Stage primaryStage;

    private Game game;
    private Player player;
    private String serverIp = "localhost";
    private String currentGameName;
    private String currentNickname;
    private boolean isInitialized = false;
    private String currentInputRequest = "";
    public int selectedMode = 0;

    public VirtualServer serverStub;
    public VirtualView virtualView;
    public RMIClient rmiClient;
    public TCPClient tcpClient;
    private boolean userIsInteracting = false;

    private static String tempColorCache = null;
    private static String tempGameName = null;
    private static String tempNickname = null;

    @FXML private StackPane componentInHandPane;
    private ComponentData componentInHand = null;
    private List<ComponentData> allComponents = new ArrayList<>();
    private List<ComponentData> uncoveredComponents;
    private GameStateSnapshot currentSnapshot;
    private boolean isShipBuildingInitialized = false;
    private Timer shipBuildingRefreshTimer;
    private Timer populateShipRefreshTimer;
    private String selectedColorCache = null;

    Timer autoRefreshTimer;

    @FXML private Button leaveComponentButton;

    private ComponentData[][] currentShipGrid = null;

    @FXML private HBox opponentShipsContainer;

    @FXML private HBox cardDecksContainer;

    @FXML private Button startGameButton;

    private ComponentData pendingComponent = null;
    private int pendingRow = -1;
    private int pendingCol = -1;
    private int pendingRotationCount = 0;

    private final Map<Integer, Integer> componentRotations = new HashMap<>();

    @FXML private Button bookComponentButton;
    @FXML private HBox bookedComponentsContainer;
    @FXML private StackPane bookedComponentPane1;
    @FXML private StackPane bookedComponentPane2;
    private String currentScreen = "unknown";

    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;

    @FXML private Button landButton;
    @FXML private Button chooseCabinButton;
    @FXML private Button activateButton;
    @FXML private Button landStationButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeCargoButton;
    @FXML private Button chooseDoubleEngineButton;
    @FXML private Button deselectDoubleEngineButton;
    @FXML private Button declareDoubleCannonButton;
    @FXML private Button choosePlanetButton;
    @FXML private Button chooseBatteryButton;
    @FXML private Button declareCannonButton;
    @FXML private Button removeAstronautButton;
    @FXML private Button addAstronautButton;
    @FXML private Button removeBatteryButton;
    @FXML private Button addBatteryButton;
    @FXML private Button passButton;
    @FXML private Button quitButton;
    @FXML private Label messageLabel;

    private static int selectedLevel = 1;

    private List<Point> incorrectComponentPositions = new ArrayList<>();

    @FXML private AnchorPane boardPane;
    @FXML private ImageView boardBackground;
    @FXML private ImageView pawn1;
    @FXML private ImageView pawn2;
    @FXML private ImageView pawn3;
    @FXML private ImageView pawn4;

    @FXML private Label timerLabel;
    @FXML private Button position1Button;
    @FXML private Button position2Button;
    @FXML private Button position3Button;
    @FXML private Button position4Button;
    private HBox rankingButtonsContainer;
    private boolean rankingButtonsVisible = false;
    private Timer timerUpdateTimer;
    private boolean hasSelectedPosition = false;

    private Point selectedCabinPosition = null;

    /**
     * Sets the message label to the specified message.
     * @param msg the message to display
     */
    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

    /**
     * Displays all opponent ships in the opponentShipsContainer.
     */
    private void displayOpponentShips() {
        if (opponentShipsContainer == null || currentSnapshot == null || currentSnapshot.getOtherPlayersShips() == null) return;
        opponentShipsContainer.getChildren().clear();
        currentSnapshot.getOtherPlayersShips().forEach((playerName, shipData) -> {
            VBox shipContainer = new VBox(5);
            shipContainer.setAlignment(javafx.geometry.Pos.CENTER);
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
            grid.setAlignment(javafx.geometry.Pos.CENTER);
            shipContainer.getChildren().addAll(nameLabel, grid);
            opponentShipsContainer.getChildren().add(shipContainer);
        });
    }

    /**
     * Enables cannon selection mode and updates the player ship display.
     */
    private void enableCannonSelection() {
        displayPlayerShip();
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
    }

    /**
     * Handles the action when the player clicks the Declare Cannon button.
     * Sends the appropriate action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onDeclareCannon(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("declareCannon");
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    /**
     * Handles the action when the player clicks the Choose Battery button.
     * Enables battery selection mode.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onChooseBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            displayMessage("Click a battery to assign to a double cannon.");
        }
    }

    /**
     * Handles the action when the player clicks the Ready button.
     * Sends the appropriate action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onReady(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT || smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("ready");
        }
    }

    /**
     * Handles the action when the player clicks the Pass button.
     * Sends the pass action to the server based on the current phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onPass(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        }
    }

    /**
     * Handles the action when the player clicks the Add Cargo button.
     * Sends the add cargo action to the server if in the correct phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onAddCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("addCargo");
        }
    }

    /**
     * Handles the action when the player clicks the Remove Cargo button.
     * Sends the remove cargo action to the server if in the correct phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onRemoveCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            sendPlayerActionToServer("removeCargo");
        }
    }

    /**
     * Handles the action when the player clicks the Add Battery button.
     * Sends the add battery action to the server if in the correct phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onAddBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("addBattery");
        }
    }

    /**
     * Handles the action when the player clicks the Remove Battery button.
     * Sends the remove battery action to the server if in the correct phase.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onRemoveBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            sendPlayerActionToServer("removeBattery");
        }
    }

    /**
     * Handles the action when the player clicks the Quit button.
     * Returns to the main menu.
     * @param event the ActionEvent triggered by the button
     */
    @FXML
    public void onQuit(ActionEvent event) {
        showMainMenu();
    }

    /**
     * Sends a player action to the server based on the specified action string and current phase.
     * @param action the action to send (e.g., "ready", "pass", "declareCannon", "addCargo", "removeCargo", "addBattery", "removeBattery")
     */
    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Would send action to server: " + action);
                refreshDrawCardState();
            }
        } catch (Exception e) {
            displayError("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    /**
     * Sends the selected cannons and batteries to the server for cannon declaration.
     */
    private void sendCannonSelectionToServer() {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                System.out.println("Would send cannon selection to server: " + selectedCannons + ", batteries: " + selectedBatteries);
                refreshDrawCardState();
            }
        } catch (Exception e) {
            displayError("Error sending cannon selection: " + e.getMessage());
        }
    }

    @FXML
    private void handleTestConnection() {
        String serverIp = getServerIpFromField();

        testConnectionButton.setDisable(true);
        connectionProgressIndicator.setVisible(true);
        updateConnectionStatus("TESTING", "Testing connection...", "#ffaa00");

        new Thread(() -> {
            boolean success = testServerConnection(serverIp);

            Platform.runLater(() -> {
                testConnectionButton.setDisable(false);
                connectionProgressIndicator.setVisible(false);

                if (success) {
                    updateConnectionStatus("CONNECTED", "Connection successful", "#44ff44");
                    connectButton.setDisable(false);
                    displayMessage("Successfully connected to server at " + serverIp);
                } else {
                    updateConnectionStatus("FAILED", "Connection failed", "#ff4444");
                    connectButton.setDisable(true);
                    displayError("Failed to connect to server at " + serverIp);
                }
            });
        }).start();
    }

    @FXML
    private void handleConnect() {
        if (isServerConnected) {
            showModeSelection();
        } else {
            displayError("No server connection established. Please test connection first.");
        }
    }

    @FXML
    private void handleDisconnect() {
        disconnectFromServer();
        showServerConnection();
    }

    private String getServerIpFromField() {
        if (serverIpField != null) {
            String ip = serverIpField.getText().trim();
            return ip.isEmpty() ? "localhost" : ip;
        }
        return "localhost";
    }

    private boolean testServerConnection(String serverIp) {
        try {
            if (!isValidIpAddress(serverIp)) {
                Platform.runLater(() -> displayError("Invalid IP address format: " + serverIp));
                return false;
            }

            Registry registry = LocateRegistry.getRegistry(serverIp, 1099);
            VirtualServer testStub = (VirtualServer) registry.lookup("GameServer");

            Set<String> activeGames = testStub.getActiveGames();

            this.connectedServerStub = testStub;
            this.serverIp = serverIp;
            this.isServerConnected = true;

            Platform.runLater(() -> {
                displayMessage("Server connection established successfully");
                updateServerInfo(serverIp, activeGames.size());
            });

            return true;

        } catch (Exception e) {
            Platform.runLater(() -> {
                displayError("Connection failed: " + e.getMessage());
                logConnectionError(serverIp, e);
            });
            return false;
        }
    }

    private boolean isValidIpAddress(String ip) {
        if ("localhost".equals(ip)) return true;
        String[] parts = ip.split("\\.");
        if (parts.length != 4) return false;

        try {
            for (String part : parts) {
                int num = Integer.parseInt(part);
                if (num < 0 || num > 255) return false;
            }
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private void updateConnectionStatus(String status, String message, String color) {
        Platform.runLater(() -> {
            if (connectionStatusLabel != null) {
                if ("CONNECTED".equals(status)) {
                    connectionStatusLabel.setVisible(false);
                } else if ("FAILED".equals(status)) {
                    connectionStatusLabel.setText(message);
                    connectionStatusLabel.setTextFill(javafx.scene.paint.Color.web(color));
                    connectionStatusLabel.setVisible(true);
                } else if ("TESTING".equals(status)) {
                    connectionStatusLabel.setVisible(false);
                }
            }
        });
    }

    private void updateServerInfo(String serverIp, int activeGamesCount) {
        Platform.runLater(() -> {
            if (connectedServerLabel != null) {
                connectedServerLabel.setText("Server: " + serverIp + ":1099");
            }
            if (activeGamesLabel != null) {
                activeGamesLabel.setText("Active games: " + activeGamesCount);
            }
        });
    }

    private void logConnectionError(String serverIp, Exception e) {
        displayMessage("Connection attempt to " + serverIp + " failed:");
        displayMessage("Error: " + e.getClass().getSimpleName());
        displayMessage("Details: " + e.getMessage());

//        if (e.getClass() instanceof ConnectException) {
//            displayMessage("Suggestion: Check if the server is running and accessible");
//        } else if (e.getClass() instanceof NotBoundException) {
//            displayMessage("Suggestion: Server may not have the GameServer service running");
//        } else if (e.getClass() instanceof UnknownHostException) {
//            displayMessage("Suggestion: Check the IP address format");
//        }
    }

    private void disconnectFromServer() {
        this.isServerConnected = false;
        this.connectedServerStub = null;
        this.serverStub = null;

        updateConnectionStatus("DISCONNECTED", "Not connected", "#ff4444");
        displayMessage("Disconnected from server");
    }

    public void showServerConnection() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/server_connection.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    GUIView.transitionToScene(root, "Galaxy Trucker - Server Connection");
                } catch (IOException e) {
                    displayError("Error loading server connection screen: " + e.getMessage());
                }
            });
        }
    }

    public void showModeSelection() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/mode_selection.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    controller.connectedServerStub = this.connectedServerStub;
                    controller.serverStub = this.connectedServerStub;
                    controller.isServerConnected = this.isServerConnected;
                    controller.serverIp = this.serverIp;

                    if (controller.connectedServerStub != null) {
                        try {
                            Set<String> activeGames = controller.connectedServerStub.getActiveGames();
                            controller.updateServerInfo(controller.serverIp, activeGames.size());
                        } catch (Exception e) {
                            controller.displayError("Error updating server info: " + e.getMessage());
                        }
                    }

                    GUIView.transitionToScene(root, "Galaxy Trucker - Game Mode");
                } catch (IOException e) {
                    displayError("Error loading mode selection screen: " + e.getMessage());
                }
            });
        }
    }

    @FXML
    public void initialize() {
        try {
            setupToggleButtonGroups();
            setupGameComboBoxListener();

            if (connectionStatusLabel != null) {
                connectionStatusLabel.setVisible(false);
                if (connectButton != null) {
                    connectButton.setDisable(true);
                }
                if (connectionProgressIndicator != null) {
                    connectionProgressIndicator.setVisible(false);
                }
                if (messageScrollPane != null) {
                    messageScrollPane.setVisible(false);
                }
                if (errorScrollPane != null) {
                    errorScrollPane.setVisible(false);
                }
            }

            if (tempColorCache != null) {
                selectedColorCache = tempColorCache;
                tempColorCache = null;
            }

            if (tempGameName != null) {
                currentGameName = tempGameName;
                tempGameName = null;
            }

            if (tempNickname != null) {
                currentNickname = tempNickname;
                tempNickname = null;
            }

            uncoveredComponents = new ArrayList<>();

        } catch (Exception e) {
            displayError("Failed to initialize GUI: " + e.getMessage());
        }
    }

    /**
     * Imposta lo stage principale dell'applicazione.
     *
     * @param stage lo stage principale JavaFX
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    /**
     * Restituisce lo stage principale dell'applicazione.
     *
     * @return lo stage principale JavaFX
     */
    public Stage getPrimaryStage() {
        return this.primaryStage;
    }

    /**
     * Sets up the toggle button groups for level, player count, and color selection.
     * Ensures only one button in each group can be selected at a time.
     */
    private void setupToggleButtonGroups() {
        if (level1Button != null) {
            level1Button.setOnAction(e -> {
                level2Button.setSelected(false);
                selectedLevel = 1;
            });
        }
        if (level2Button != null) {
            level2Button.setOnAction(e -> {
                level1Button.setSelected(false);
                selectedLevel = 2;
            });
        }

        if (players2Button != null) {
            players2Button.setOnAction(e -> {
                players3Button.setSelected(false);
                players4Button.setSelected(false);
            });
        }
        if (players3Button != null) {
            players3Button.setOnAction(e -> {
                players2Button.setSelected(false);
                players4Button.setSelected(false);
            });
        }
        if (players4Button != null) {
            players4Button.setOnAction(e -> {
                players2Button.setSelected(false);
                players3Button.setSelected(false);
            });
        }

        if (redButton != null) {
            redButton.setOnAction(e -> {
                blueButton.setSelected(false);
                greenButton.setSelected(false);
                yellowButton.setSelected(false);
            });
        }
        if (blueButton != null) {
            blueButton.setOnAction(e -> {
                redButton.setSelected(false);
                greenButton.setSelected(false);
                yellowButton.setSelected(false);
            });
        }
        if (greenButton != null) {
            greenButton.setOnAction(e -> {
                redButton.setSelected(false);
                blueButton.setSelected(false);
                yellowButton.setSelected(false);
            });
        }
        if (yellowButton != null) {
            yellowButton.setOnAction(e -> {
                redButton.setSelected(false);
                blueButton.setSelected(false);
                greenButton.setSelected(false);
            });
        }
    }

    /**
     * Shows the main menu of the application.
     * Stops auto-refresh timers and loads the main menu view.
     */
    public void showMainMenu() {
        stopAutoRefresh();

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    transitionWithType(root, "Galaxy Trucker - Main Menu", "slide_right");
                } catch (IOException e) {
                    displayError("Error loading main menu: " + e.getMessage());
                }
            });
        }
    }

    /**
     * Shows the screen for creating a new game.
     * Loads the FXML view and transfers the game context.
     */
    public void showCreateGame() {
        stopAutoRefresh();
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/create_game.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;
                    controller.setCurrentGameName(this.currentGameName);

                    transitionWithType(root, "Galaxy Trucker", "slide_left");
                } catch (IOException e) {
                    displayError("Error creating the game" + e.getMessage());

                }
            });
        }
    }

    /**
     * Shows the screen for joining an existing game.
     * Loads the FXML view and updates available games and colors.
     */
    public void showJoinGame() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    if (serverStub == null && serverIp != null) {
                        try {
                            Registry registry = LocateRegistry.getRegistry(serverIp, 1099);
                            serverStub = (VirtualServer) registry.lookup("GameServer");
                        } catch (Exception e) {
                            displayError("Cannot connect to server: " + e.getMessage());
                        }
                    }

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/join_game.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;
                    controller.setCurrentGameName(this.currentGameName);

                    transitionWithType(root, "Galaxy Trucker - Join Game", "slide_left");

                    Platform.runLater(() -> {
                        controller.refreshAvailableGames();
                        controller.refreshAvailableColors();
                    });

                } catch (IOException e) {
                    displayError("Error loading join game: " + e.getMessage());
                }
            });
        }
    }

    /**
     * Aggiorna la lista dei colori disponibili per il gioco selezionato.
     * <p>
     * Questo metodo interroga il server per ottenere i colori ancora disponibili per il gioco attualmente selezionato
     * (tramite la combo box o il nome del gioco corrente) e aggiorna lo stato dei pulsanti di selezione colore di conseguenza.
     * Se il server non è disponibile, abilita tutti i colori. In caso di errore nella comunicazione col server,
     * mostra un messaggio di errore e abilita comunque tutti i colori.
     * </p>
     *
     * <ul>
     *   <li>Se il server è raggiungibile, solo i colori effettivamente disponibili saranno selezionabili.</li>
     *   <li>Se il server non è raggiungibile o si verifica un errore, tutti i colori saranno abilitati.</li>
     *   <li>Se alcuni colori sono già stati scelti da altri giocatori, viene mostrato un messaggio informativo.</li>
     * </ul>
     *
     * Non accetta parametri e non restituisce valori.
     */
    public void refreshAvailableColors() {
        if (serverStub == null) {
            updateAvailableColors(Set.of("r", "g", "b", "y"));
            return;
        }

        try {
            String selectedGame = null;

            if (gameComboBox != null && gameComboBox.getValue() != null) {
                selectedGame = gameComboBox.getValue();
            } else if (gameComboBox != null && !gameComboBox.getItems().isEmpty()) {
                selectedGame = gameComboBox.getItems().get(0);
            } else if (currentGameName != null) {
                selectedGame = currentGameName;
            }

            if (selectedGame != null) {
                Set<String> availableColors = serverStub.getAvailableColors(selectedGame);

                updateAvailableColors(availableColors);

                if (availableColors.size() < 4) {
                    int usedColors = 4 - availableColors.size();
                    displayMessage("Some colors are already taken (" + usedColors + " unavailable)");
                }
            } else {
                updateAvailableColors(Set.of("r", "g", "b", "y"));
            }

        } catch (Exception e) {
            System.err.println("Error refreshing available colors: " + e.getMessage());
            e.printStackTrace();
            updateAvailableColors(Set.of("r", "g", "b", "y"));
            displayError("Could not check color availability - all colors enabled");
        }
    }

    /**
     * Sets up a listener for changes in the game combo box selection.
     * Refreshes available colors when the selected game changes.
     */
    private void setupGameComboBoxListener() {
        if (gameComboBox != null) {
            gameComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && !newValue.equals(oldValue)) {
                    refreshAvailableColors();
                }
            });
        }
    }

    /**
     * Shows the waiting room screen for the game.
     * Loads the FXML view and updates waiting room info.
     */
    public void showWaitingRoom() {
        stopAutoRefresh();

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    tempColorCache = this.selectedColorCache;
                    tempGameName = this.currentGameName;
                    tempNickname = this.currentNickname;

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/waiting_room.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    controller.serverStub = this.serverStub;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;

                    if (this.virtualView.getClass() == GUIVirtualView.class) {
                        GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                        guiVirtualView.updateController(controller);
                        controller.virtualView = guiVirtualView;
                    } else {
                        controller.virtualView = this.virtualView;
                    }

                    transitionWithType(root, "Galaxy Trucker - Waiting Room", "slide_up");

                    controller.updateWaitingRoomInfo();

                } catch (IOException e) {
                    displayError("Error loading waiting room: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    /**
     * Handles the action to return to the main menu from the current screen.
     * Stops auto-refresh and shows the main menu.
     */
    @FXML
    private void handleBackToMain() {
        stopAutoRefresh();
        showMainMenu();
    }

    /**
     * Handles the action to start creating a new game from the server connection screen.
     * Sets the server stub and shows the create game screen.
     */
    @FXML
    private void handleCreateGame() {
        this.serverStub = this.connectedServerStub;
        showCreateGame();
    }

    /**
     * Handles the action to join a game from the server connection screen.
     * Checks server connection and shows the join game screen.
     */
    @FXML
    private void handleJoinGame() {
        if (!isServerConnected || connectedServerStub == null) {
            displayError("No server connection. Please connect to a server first.");
            return;
        }

        selectedMode = 0;
        this.serverStub = this.connectedServerStub;
        displayMessage("Opening join game form...");
        showJoinGame();
    }

    /**
     * Handles the action to refresh the list of available games from the server.
     * Updates the game combo box with the latest games.
     */
    @FXML
    private void handleRefreshGames() {
        try {
            displayMessage("Refreshing available games...");

            if (serverStub != null) {
                Set<String> activeGames = serverStub.getActiveGames();

                Platform.runLater(() -> {
                    gameComboBox.getItems().clear();
                    gameComboBox.getItems().addAll(activeGames);

                    if (activeGames.isEmpty()) {
                        displayMessage("No active games found");
                    } else {
                        displayMessage("Found " + activeGames.size() + " active games");
                    }
                });

            } else {
                displayError("Not connected to server");
            }

        } catch (Exception e) {
            displayError("Error refreshing games: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles the action to start the game from the waiting room.
     * Sends a start game request to the server and transitions to ship building.
     */
    @FXML
    private void handleStartGame() {
        try {
            if (serverStub == null) {
                displayError("No server connection available");
                return;
            }

            if (currentNickname == null || currentNickname.trim().isEmpty()) {
                displayError("No player nickname available");
                return;
            }

            if (currentGameName == null || currentGameName.trim().isEmpty()) {
                displayError("No game name available");
                return;
            }

            serverStub.startGame(currentGameName, currentNickname);

            Platform.runLater(() -> {
                new Thread(() -> {
                    try {
                        Thread.sleep(500);
                        Platform.runLater(() -> showShipBuilding());
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            });

        } catch (Exception e) {
            displayError("Error starting game: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Validates the fields required to create a new game.
     * @return true if all fields are valid, false otherwise
     */
    private boolean validateCreateGameFields() {
        if (gameNameField.getText().trim().isEmpty()) {
            displayError("Please enter a game name");
            return false;
        }

        if (nicknameField.getText().trim().isEmpty()) {
            displayError("Please enter a nickname");
            return false;
        }

        if (getSelectedLevel() == -1) {
            displayError("Please select a level");
            return false;
        }

        if (getSelectedPlayers() == -1) {
            displayError("Please select number of players");
            return false;
        }

        if (getSelectedColor() == null) {
            displayError("Please select a color");
            return false;
        }

        return true;
    }

    /**
     * Validates the fields required to join a game.
     * @return true if all fields are valid, false otherwise
     */
    private boolean validateJoinGameFields() {
        try {
            if (gameComboBox == null) {
                displayError("Game selection box not initialized");
                return false;
            }
            if (gameComboBox.getValue() == null || gameComboBox.getValue().trim().isEmpty()) {
                displayError("Please select a game to join");
                return false;
            }
            if (nicknameField == null) {
                displayError("Nickname field not initialized");
                return false;
            }
            if (nicknameField.getText().trim().isEmpty()) {
                displayError("Nickname cannot be empty");
                return false;
            }
            if (getSelectedColor() == null || getSelectedColor().isEmpty()) {
                displayError("Please select a color");
                return false;
            }

            return true;

        } catch (Exception e) {
            displayError("Validation error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Handles the action to confirm creation of a new game.
     * Validates fields, configures the RMI client, and registers for updates.
     */
    @FXML
    private void handleConfirmCreate() {
        if (!validateCreateGameFields()) {
            return;
        }

        selectedLevel = getSelectedLevel();

        try {
            String gameName = gameNameField.getText().trim();
            String nickname = nicknameField.getText().trim();
            int level = getSelectedLevel();
            int players = getSelectedPlayers();
            String color = getSelectedColor();

            SELECTED_COLOR_CACHE = color;
            setSelectedColor(color);
            currentGameName = gameName;
            currentNickname = nickname;
            setCurrentGameName(gameName);
            setCurrentNickname(nickname);

            if (rmiClient == null) {
                displayError("RMI Client not initialized. Trying to reconnect...");

                try {
                    String serverHost = getServerIp();
                    if (serverHost == null || serverHost.trim().isEmpty()) {
                        serverHost = "localhost";
                    }

                    Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
                    VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

                    rmiClient = new RMIClient(stub, this);
                    setServerStub(stub);
                    displayMessage("RMI Client reconnected successfully");

                } catch (Exception e) {
                    displayError("Failed to reconnect RMI Client: " + e.getMessage());
                    return;
                }
            }

            try {
                rmiClient.setInitialGameName(gameName);
                rmiClient.setInitialNickname(nickname);
                rmiClient.setInitialLevel(level);
                rmiClient.setInitialPlayersNumber(players);

                displayMessage("Starting client connection...");

                Thread clientThread = new Thread(() -> {
                    try {
                        rmiClient.run();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> displayError("Client connection error: " + e.getMessage()));
                    }
                });
                clientThread.setDaemon(true);
                clientThread.start();

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(2000);
                            Platform.runLater(() -> {
                                displayMessage("Connection established, entering waiting room...");
                                showWaitingRoom();
                            });
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });

            } catch (Exception e) {
                displayError("Error configuring RMI client: " + e.getMessage());
                e.printStackTrace();
            }

            try {
                if (serverStub != null && rmiClient != null && currentGameName != null) {
                    serverStub.registerForUpdates(currentGameName, ((RMIClient) rmiClient).getGuiVirtualView());
                    displayMessage("Registered GUIVirtualView for updates on game: " + currentGameName);
                }
            } catch (Exception e) {
                displayError("Failed to register GUIVirtualView for updates: " + e.getMessage());
            }

        } catch (Exception e) {
            displayError("Error creating game: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Handles the action to confirm joining a game.
     * Validates fields, configures the RMI client, and registers for updates.
     */
    @FXML
    private void handleConfirmJoin() {
        if (!validateJoinGameFields()) {
            return;
        }

        selectedLevel = getSelectedLevel();

        try {
            String gameName = gameComboBox.getValue().trim();
            String nickname = nicknameField.getText().trim();
            String color = getSelectedColor();

            SELECTED_COLOR_CACHE = color;
            setSelectedColor(color);
            currentGameName = gameName;
            currentNickname = nickname;
            setCurrentGameName(gameName);
            setCurrentNickname(nickname);

            displayMessage("Joining game: " + gameName + " as " + nickname + " (" + color + ")");

            if (rmiClient == null) {
                displayError("RMI Client not initialized. Trying to reconnect...");

                try {
                    String serverHost = getServerIp();
                    if (serverHost == null || serverHost.trim().isEmpty()) {
                        serverHost = "localhost";
                    }

                    Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
                    VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

                    rmiClient = new RMIClient(stub, this);
                    setServerStub(stub);
                    displayMessage("RMI Client reconnected successfully");

                } catch (Exception e) {
                    displayError("Failed to reconnect RMI Client: " + e.getMessage());
                    return;
                }
            }

            try {
                rmiClient.setInitialGameName(gameName);
                rmiClient.setInitialNickname(nickname);

                displayMessage("Starting client connection...");

                Thread clientThread = new Thread(() -> {
                    try {
                        rmiClient.run();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> displayError("Client connection error: " + e.getMessage()));
                    }
                });
                clientThread.setDaemon(true);
                clientThread.start();

                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(2000);
                            Platform.runLater(() -> {
                                displayMessage("Connection established, entering waiting room...");
                                showWaitingRoom();
                            });
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                });

            } catch (Exception e) {
                displayError("Error configuring RMI client: " + e.getMessage());
                e.printStackTrace();
            }

            try {
                if (serverStub != null && rmiClient != null && currentGameName != null) {
                    serverStub.registerForUpdates(currentGameName, ((RMIClient) rmiClient).getGuiVirtualView());
                    displayMessage("Registered GUIVirtualView for updates on game: " + currentGameName);
                }
            } catch (Exception e) {
                displayError("Failed to register GUIVirtualView for updates: " + e.getMessage());
            }

        } catch (Exception e) {
            displayError("Error joining game: " + e.getMessage());
            e.printStackTrace();
        }
    }


    /**
     * Returns the selected game from the combo box or current context, safely handling nulls.
     * @return the selected game name, or the current game name if none selected
     */
    public String getSelectedGameSafe() {
        if (gameComboBox == null) {
            return currentGameName;
        }

        String selected = gameComboBox.getValue();

        if (selected == null) {
            selected = gameComboBox.getSelectionModel().getSelectedItem();
        }

        if (selected == null && gameComboBox.getItems().size() == 1) {
            selected = gameComboBox.getItems().get(0);
        }

        if (selected == null) {
            selected = currentGameName;
        }

        return selected;
    }

    /**
     * Returns the selected level (1 or 2).
     * @return the selected level
     */
    private int getSelectedLevel() {
        return selectedLevel;
    }

    /**
     * Returns the selected number of players (2, 3, or 4).
     * @return the selected number of players
     */
    private int getSelectedPlayers() {
        if (players2Button.isSelected())
            return 2;
        else if (players3Button.isSelected())
            return 3;
        else return 4;
    }


    /**
     * Returns the selected color as a string ("red", "blue", "green", "yellow").
     * @return the selected color, or null if none selected
     */
    public String getSelectedColor() {
        if (SELECTED_COLOR_CACHE != null) {
            return SELECTED_COLOR_CACHE;
        }

        boolean buttonsAreNull = (redButton == null && blueButton == null && greenButton == null && yellowButton == null);
        if (selectedColorCache != null && buttonsAreNull) {
            return selectedColorCache;
        }

        if (redButton != null && redButton.isSelected()) {
            selectedColorCache = "red";
            SELECTED_COLOR_CACHE = "red";
            return "red";
        }
        if (blueButton != null && blueButton.isSelected()) {
            selectedColorCache = "blue";
            SELECTED_COLOR_CACHE = "blue";
            return "blue";
        }
        if (greenButton != null && greenButton.isSelected()) {
            selectedColorCache = "green";
            SELECTED_COLOR_CACHE = "green";
            return "green";
        }
        if (yellowButton != null && yellowButton.isSelected()) {
            selectedColorCache = "yellow";
            SELECTED_COLOR_CACHE = "yellow";
            return "yellow";
        }

        if (selectedColorCache != null) {
            return selectedColorCache;
        }
        return null;
    }

    public void setSelectedColor(String color) {
        this.selectedColorCache = color;
    }

    public void refreshAvailableGames() {
        if (gameComboBox != null) {
            String currentSelection = gameComboBox.getValue();
            gameComboBox.getItems().clear();

            try {
                if (serverStub != null) {
                    Set<String> activeGames = serverStub.getActiveGames();

                    if (activeGames != null && !activeGames.isEmpty()) {
                        Platform.runLater(() -> {
                            gameComboBox.getItems().addAll(activeGames);

                            if (currentSelection != null && activeGames.contains(currentSelection)) {
                                gameComboBox.setValue(currentSelection);
                            } else if (activeGames.size() == 1) {
                                String singleGame = activeGames.iterator().next();
                                gameComboBox.setValue(singleGame);
                            } else if (currentSelection != null && !activeGames.contains(currentSelection)) {
                                String firstGame = activeGames.iterator().next();
                                gameComboBox.setValue(firstGame);
                            }

                            Platform.runLater(() -> refreshAvailableColors());
                        });
                        displayMessage("Refreshed games list - Found " + activeGames.size() + " active games");
                    } else {
                        displayMessage("No active games found - Create a new game");
                        updateAvailableColors(Set.of("r", "g", "b", "y"));
                    }
                } else {
                    displayError("No connection to server");
                    updateAvailableColors(Set.of("r", "g", "b", "y"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                displayError("Error refreshing games list: " + e.getMessage());
                updateAvailableColors(Set.of("r", "g", "b", "y"));
            }
        }
    }

    public void updateWaitingRoomInfo() {
        Platform.runLater(() -> {
            try {
                if (gameNameLabel != null && currentGameName != null) {
                    gameNameLabel.setText("Game: " + currentGameName);
                }

                if (game != null) {
                    if (playerCountLabel != null) {
                        playerCountLabel.setText("Players: " + game.getPlayers().size() + "/" + game.getNumPlayers());
                    }

                    if (playersListView != null) {
                        playersListView.getItems().clear();
                        for (Player p : game.getPlayers()) {
                            playersListView.getItems().add(p.getNickname() + " (" + p.getColor() + ")");
                        }
                    }
                } else {
                    if (playerCountLabel != null) {
                        playerCountLabel.setText("Players: -/-");
                    }
                    if (playersListView != null) {
                        playersListView.getItems().clear();
                    }
                }
            } catch (Exception e) {
                displayError("Failed to update waiting room info: " + e.getMessage());
            }
        });
    }

    @Override
    public void setGameContext(Object game, Object player) {
        try {
            this.game = (Game) game;
            this.player = (Player) player;

            if (this.game != null && this.player != null) {
                this.game.addPropertyChangeListener(this);
                isInitialized = true;
                displayMessage("Game context initialized for player: " + this.player.getNickname());
            } else {
                displayError("Failed to initialize game context: null game or player");
            }
        } catch (ClassCastException e) {
            displayError("Invalid game context objects provided: " + e.getMessage());
        } catch (Exception e) {
            displayError("Error setting game context: " + e.getMessage());
        }
    }
    @Override
    public void displayMessage(String message) {
        System.out.println("INFO: " + message);

        if (message != null && message.startsWith("Game state changed to:") && message.contains("Smugglers")) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_36View.fxml";
                    if (snapshot != null && snapshot.getSmugglersCard() != null) {
                        Integer cardId = snapshot.getSmugglersCard().getId();
                        if (cardId != null) {
                            if (cardId == 36) fxmlPath = "/c_36View.fxml";
                            else if (cardId == 37) fxmlPath = "/c_37View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    SmugglersCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Smugglers", "gentle");
                } catch (Exception e) { displayError("Error loading Smugglers view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && message.contains("Pirates")) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_24View.fxml";
                    if (snapshot != null && snapshot.getPiratesCard() != null) {
                        Integer cardId = snapshot.getPiratesCard().getId();
                        if (cardId != null) {
                            if (cardId == 24) fxmlPath = "/c_24View.fxml";
                            else if (cardId == 25) fxmlPath = "/c_25View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    PiratesCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Pirates", "gentle");
                } catch (Exception e) { displayError("Error loading Pirates view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && (message.contains("Land Ship") || message.contains("Remove Astronaut") || message.contains("AbandonedShip"))) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String state = (snapshot != null && snapshot.getStateName() != null) ? snapshot.getStateName().toLowerCase() : "";
                    boolean isAbandonedShipPhase = state.contains("abandonedship") || state.contains("land ship") || state.contains("remove astronaut");
                    if (!isAbandonedShipPhase) {
                        showDrawCard();
                        return;
                    }
                    String fxmlPath = "/c_0View.fxml";
                    if (snapshot != null && snapshot.getAbandonedShipCard() != null) {
                        Integer cardId = snapshot.getAbandonedShipCard().getId();
                        if (cardId != null) {
                            if (cardId == 0) fxmlPath = "/c_0View.fxml";
                            else if (cardId == 1) fxmlPath = "/c_1View.fxml";
                            else if (cardId == 2) fxmlPath = "/c_2View.fxml";
                            else if (cardId == 3) fxmlPath = "/c_3View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    AbandonedShipCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Abandoned Ship", "gentle");
                } catch (IOException e) { displayError("Error loading AbandonedShip view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && (message.contains("Land Station") || message.contains("Cargo Station") || message.contains("AbandonedStation"))) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_4View.fxml";
                    if (snapshot != null && snapshot.getAbandonedStationCard() != null) {
                        Integer cardId = snapshot.getAbandonedStationCard().getId();
                        if (cardId != null) {
                            if (cardId == 4) fxmlPath = "/c_4View.fxml";
                            else if (cardId == 5) fxmlPath = "/c_5View.fxml";
                            else if (cardId == 6) fxmlPath = "/c_6View.fxml";
                            else if (cardId == 7) fxmlPath = "/c_7View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    AbandonedStationCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Abandoned Station", "gentle");
                } catch (Exception e) { displayError("Error loading AbandonedStation view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && message.contains("Epidemic")) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_10View.fxml";
                    if (snapshot != null && snapshot.getEpidemicCard() != null) {
                        Integer cardId = snapshot.getEpidemicCard().getId();
                        if (cardId != null && cardId == 10) fxmlPath = "/c_10View.fxml";
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    EpidemicCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Epidemic", "gentle");
                } catch (Exception e) { displayError("Error loading Epidemic view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && (message.contains("Defend Small Meteor") || message.contains("Defend Big Meteor") || message.contains("MeteorSwarm"))) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_11View.fxml";
                    if (snapshot != null && snapshot.getMeteorSwarmCard() != null) {
                        Integer cardId = snapshot.getMeteorSwarmCard().getId();
                        if (cardId != null && cardId >= 11 && cardId <= 16) fxmlPath = "/c_" + cardId + "View.fxml";
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    MeteorSwarmCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Meteor Swarm", "gentle");
                } catch (Exception e) { displayError("Error loading MeteorSwarm view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && message.contains("Activate Engine")) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_17View.fxml";
                    if (snapshot != null && snapshot.getOpenSpaceCard() != null) {
                        Integer cardId = snapshot.getOpenSpaceCard().getId();
                        if (cardId != null && cardId >= 17 && cardId <= 23) fxmlPath = "/c_" + cardId + "View.fxml";
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    OpenSpaceCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Open Space", "gentle");
                } catch (Exception e) { displayError("Error loading OpenSpace view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && (message.contains("Land Planet") || message.contains("Planet Cargo") || message.contains("Planets"))) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_26View.fxml";
                    if (snapshot != null && snapshot.getPlanetsCard() != null) {
                        Integer cardId = snapshot.getPlanetsCard().getId();
                        if (cardId != null && cardId >= 26 && cardId <= 33) fxmlPath = "/c_" + cardId + "View.fxml";
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    PlanetsCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Planets", "gentle");
                } catch (Exception e) { displayError("Error loading Planets view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && (message.contains("Choose To Attack Slavers") || message.contains("Declare Cannon Power Slavers") || message.contains("Defeat Slavers") || message.contains("Slavers"))) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_34View.fxml";
                    if (snapshot != null && snapshot.getSlaversCard() != null) {
                        Integer cardId = snapshot.getSlaversCard().getId();
                        if (cardId != null) {
                            if (cardId == 34) fxmlPath = "/c_34View.fxml";
                            else if (cardId == 35) fxmlPath = "/c_35View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    SlaversCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Slavers", "gentle");
                } catch (Exception e) { displayError("Error loading Slavers view: " + e.getMessage()); }
            });
        }
        if (message != null && message.startsWith("Game state changed to:") && message.contains("StarDust")) {
            Platform.runLater(() -> {
                try {
                    String stateName = message.replace("Game state changed to: ", "").trim();
                    GameStateSnapshot snapshot = null;
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try { snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname); } catch (Exception ignored) {}
                    }
                    String fxmlPath = "/c_38View.fxml";
                    if (snapshot != null && snapshot.getStarDustCard() != null) {
                        Integer cardId = snapshot.getStarDustCard().getId();
                        if (cardId != null) {
                            if (cardId == 38) fxmlPath = "/c_38View.fxml";
                            else if (cardId == 39) fxmlPath = "/c_39View.fxml";
                        }
                    }
                    FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                    Parent root = loader.load();
                    StarDustCardController controller = loader.getController();
                    controller.setMainController(this);
                    controller.updateServerContext(this.serverStub, this.currentGameName, this.serverIp);
                    controller.updateClientContext(this.rmiClient, this.tcpClient, this.virtualView);
                    controller.updatePlayerContext(this.selectedColorCache);
                    if (snapshot == null || !stateName.equals(snapshot.getStateName())) {
                        if (snapshot == null) snapshot = createMockSnapshot(stateName);
                        else snapshot.setStateName(stateName);
                    }
                    Game gameToSet = this.game;
                    Player playerToSet = this.player;
                    if (gameToSet == null) gameToSet = fetchGameFromServer(currentGameName);
                    if (playerToSet == null) playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                    controller.setGameContext(gameToSet, playerToSet, snapshot);
                    transitionWithType(root, "Galaxy Trucker - Star Dust", "gentle");
                } catch (Exception e) { displayError("Error loading StarDust view: " + e.getMessage()); }
            });
        }
    }

    private GameStateSnapshot createMockSnapshot(String stateName) {
        try {
            if (serverStub != null && currentGameName != null && currentNickname != null) {
                GameStateSnapshot realSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                if (realSnapshot != null) {
                    realSnapshot.setStateName(stateName);
                    return realSnapshot;
                }
            }

            return null;

        } catch (Exception e) {
            System.err.println("Error creating mock snapshot: " + e.getMessage());
            return null;
        }
    }

    @Override
    public void displayError(String error) {
        System.err.println("ERROR: " + error);
    }

    @Override
    public String getUserInput(String prompt) {
        if (prompt.toLowerCase().contains("server") || prompt.toLowerCase().contains("ip")) {
            if (serverIpField != null) {
                String value = serverIpField.getText().trim();
                return value.isEmpty() ? "localhost" : value;
            }
            return serverIp;
        } else if (prompt.toLowerCase().contains("game name")) {
            if (gameNameField != null) {
                return gameNameField.getText().trim();
            }
            return currentGameName != null ? currentGameName : "NewGame";
        } else if (prompt.toLowerCase().contains("game")) {

            if (currentGameName != null && !currentGameName.trim().isEmpty()) {
                return currentGameName;
            }

            if (gameComboBox != null && gameComboBox.getValue() != null) {
                String selected = gameComboBox.getValue();
                return selected;
            }

            try {
                String selected = getSelectedGameSafe();
                if (selected != null && !selected.trim().isEmpty()) {
                    return selected;
                }
            } catch (Exception e) {
                System.err.println("Error in getUserInput calling getSelectedGameSafe: " + e.getMessage());
            }

            return null;
        } else if (prompt.toLowerCase().contains("nickname")) {
            if (nicknameField != null) {
                return nicknameField.getText().trim();
            }
            return currentNickname != null ? currentNickname : "Player";
        }

        displayError("Unhandled input prompt: " + prompt);
        return null;
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        if (prompt.toLowerCase().contains("level")) {
            int level = getSelectedLevel();
            return (level != -1) ? level - 1 : 0;
        } else if (prompt.toLowerCase().contains("player") && prompt.toLowerCase().contains("number")) {
            int players = getSelectedPlayers();
            return (players != -1) ? players - 2 : 0;
        } else if (prompt.toLowerCase().contains("color")) {
            String color = getSelectedColor();
            if (color != null) {
                return options.indexOf(color);
            }
            return 0;
        } else if (prompt.toLowerCase().contains("game")) {
            if (gameComboBox != null && gameComboBox.getValue() != null) {
                String selectedGame = gameComboBox.getValue();
                int index = options.indexOf(selectedGame);
                return (index >= 0) ? index : 0;
            }
            return 0;
        } else if (prompt.toLowerCase().contains("mode")) {
            return selectedMode;
        }
        displayError("Unhandled selection prompt: " + prompt);
        return 0;
    }

    @Override
    public int getIntInput(String prompt) {
        String request = !currentInputRequest.isEmpty() ? currentInputRequest : prompt;

        if (request.toLowerCase().contains("level")) {
            int level = getSelectedLevel();
            return (level != -1) ? level : 1;
        } else if (request.toLowerCase().contains("num_players") || request.toLowerCase().contains("player")) {
            int players = getSelectedPlayers();
            return (players != -1) ? players : 2;
        }

        displayError("Unhandled integer input prompt: " + prompt);
        return 1;
    }

    @Override
    public void updateGameView() {
        displayMessage("Game view updated");
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

        if ("gameState".equals(evt.getPropertyName())) {
            Object newValue = evt.getNewValue();

            if (newValue.getClass() == GameStateSnapshot.class) {
                GameStateSnapshot snapshot = (GameStateSnapshot) newValue;
                String currentState = snapshot.getStateName();

                if (currentState != null && currentState.contains("Declare Cannon Power Smugglers")) {
                    java.net.URL fxmlUrl = getClass().getResource("/c_36View.fxml");
                    Platform.runLater(() -> {
                        try {
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/c_36View.fxml"));
                            Parent root = loader.load();
                            SmugglersCardController controller = loader.getController();
                            controller.setMainController(this);
                            Game gameToSet = this.game;
                            Player playerToSet = this.player;
                            if (gameToSet == null) {
                                gameToSet = fetchGameFromServer(currentGameName);
                            }
                            if (playerToSet == null) {
                                playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                            }
                            controller.setGameContext(gameToSet, playerToSet, snapshot);
                            transitionWithType(root, "Galaxy Trucker - Smugglers", "gentle");
                        } catch (IOException e) {
                            displayError("Error loading Smugglers card view: " + e.getMessage());
                            e.printStackTrace();
                        }
                    });
                    return;
                } else if (currentState != null && (
                        currentState.toLowerCase().contains("drawcard") ||
                                currentState.toLowerCase().contains("draw card") ||
                                currentState.toLowerCase().contains("draw_card") ||
                                currentState.equals("DrawCardState") ||
                                currentState.contains("DrawCard"))) {
                    Platform.runLater(this::showDrawCard);
                    return;
                } else if (currentState != null && (
                        currentState.toLowerCase().contains("populateship") ||
                                currentState.toLowerCase().contains("populate ship") ||
                                currentState.toLowerCase().contains("populate_ship") ||
                                currentState.equals("PopulateShipState") ||
                                currentState.contains("PopulateShip"))) {
                    Platform.runLater(this::showPopulateShip);
                    return;
                }
            }
        }

        if (!isInitialized) return;

        try {
            switch (evt.getPropertyName()) {
                case "gameState":
                    if (game != null && game.getCurrState() != null) {
                        String newState = game.getCurrState().stateToString();
                        displayMessage("Game state changed to: " + newState);

                        if (newState != null) {
                            if (newState.contains("Declare Cannon Power Smugglers") ||
                                    newState.contains("Declare Cannon Power") ||
                                    newState.contains("Smugglers")) {
                                Platform.runLater(() -> {
                                    try {
                                        GameStateSnapshot snapshot = null;
                                        if (serverStub != null && currentGameName != null && currentNickname != null) {
                                            try {
                                                snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                                            } catch (Exception e) {
                                                System.err.println("Error fetching snapshot: " + e.getMessage());
                                            }
                                        }

                                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/c_36View.fxml"));
                                        Parent root = loader.load();

                                        SmugglersCardController controller = loader.getController();
                                        controller.setMainController(this);

                                        Game gameToSet = this.game;
                                        Player playerToSet = this.player;
                                        if (gameToSet == null) {
                                            gameToSet = fetchGameFromServer(currentGameName);
                                        }
                                        if (playerToSet == null) {
                                            playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                                        }

                                        controller.setGameContext(gameToSet, playerToSet, snapshot);

                                        transitionWithType(root, "Galaxy Trucker - Smugglers", "gentle");

                                    } catch (IOException e) {
                                        displayError("Error loading Smugglers card view: " + e.getMessage());
                                        e.printStackTrace();
                                    }
                                });
                                return;
                            }

                            if (newState.contains("Choose To Attack Slavers") ||
                                    newState.contains("Declare Cannon Power Slavers") ||
                                    newState.contains("Defeat Slavers") ||
                                    newState.contains("Slavers")) {
                                Platform.runLater(() -> {
                                    try {
                                        GameStateSnapshot snapshot = null;
                                        if (serverStub != null && currentGameName != null && currentNickname != null) {
                                            try {
                                                snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                                            } catch (Exception e) {
                                                System.err.println("Error fetching snapshot: " + e.getMessage());
                                            }
                                        }

                                        String fxmlPath = "/c_34View.fxml";
                                        if (snapshot != null && snapshot.getSlaversCard() != null) {
                                            Integer cardId = snapshot.getSlaversCard().getId();
                                            if (cardId != null) {
                                                if (cardId == 34) fxmlPath = "/c_34View.fxml";
                                                else if (cardId == 35) fxmlPath = "/c_35View.fxml";
                                            }
                                        }

                                        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                                        Parent root = loader.load();

                                        SlaversCardController controller = loader.getController();
                                        controller.setMainController(this);

                                        Game gameToSet = this.game;
                                        Player playerToSet = this.player;
                                        if (gameToSet == null) {
                                            gameToSet = fetchGameFromServer(currentGameName);
                                        }
                                        if (playerToSet == null) {
                                            playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                                        }

                                        controller.setGameContext(gameToSet, playerToSet, snapshot);

                                        transitionWithType(root, "Galaxy Trucker - Slavers", "gentle");

                                    } catch (IOException e) {
                                        displayError("Error loading Slavers card view: " + e.getMessage());
                                        e.printStackTrace();
                                    }
                                });
                                return;
                            }

                            if (newState.contains("StarDust")) {
                                Platform.runLater(() -> {
                                    try {
                                        GameStateSnapshot snapshot = null;
                                        if (serverStub != null && currentGameName != null && currentNickname != null) {
                                            try {
                                                snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                                            } catch (Exception e) {
                                                System.err.println("Error fetching snapshot: " + e.getMessage());
                                            }
                                        }

                                        String fxmlPath = "/c_38View.fxml";
                                        if (snapshot != null && snapshot.getStarDustCard() != null) {
                                            Integer cardId = snapshot.getStarDustCard().getId();
                                            if (cardId != null) {
                                                if (cardId == 38) fxmlPath = "/c_38View.fxml";
                                                else if (cardId == 39) fxmlPath = "/c_39View.fxml";
                                            }
                                        }
                                        FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
                                        Parent root = loader.load();

                                        StarDustCardController controller = loader.getController();
                                        controller.setMainController(this);

                                        Game gameToSet = this.game;
                                        Player playerToSet = this.player;
                                        if (gameToSet == null) {
                                            gameToSet = fetchGameFromServer(currentGameName);
                                        }
                                        if (playerToSet == null) {
                                            playerToSet = fetchPlayerFromServer(currentGameName, currentNickname);
                                        }

                                        controller.setGameContext(gameToSet, playerToSet, snapshot);

                                        transitionWithType(root, "Galaxy Trucker - Star Dust", "gentle");

                                    } catch (Exception e) { displayError("Error loading StarDust view: " + e.getMessage()); }
                                });
                                return;
                            }

                            String lowerState = newState.toLowerCase();
                            boolean isDrawCard = lowerState.contains("drawcard") ||
                                    lowerState.contains("draw card") ||
                                    lowerState.contains("draw_card") ||
                                    newState.equals("DrawCardState") ||
                                    newState.contains("DrawCard");

                            if (isDrawCard) {
                                Platform.runLater(() -> showDrawCard());
                                return;
                            }

                            if (newState.toLowerCase().contains("ship") && newState.toLowerCase().contains("building")) {
                                Platform.runLater(this::showShipBuilding);
                            }
                        }
                    }
                    updateGameView();
                    break;

                case "tuiMessage":
                    String message = "" + evt.getNewValue();
                    displayMessage(message);

                    if (message.startsWith("Card: ")) {
                        handleCardMessage(message);
                    }

                    if (message.contains("started the Game!")) {
                        Platform.runLater(() -> {
                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000);
                                    if (game != null && game.getCurrState() != null) {
                                        String state = game.getCurrState().stateToString();
                                        if (state.toLowerCase().contains("ship") && state.toLowerCase().contains("building")) {
                                            Platform.runLater(this::showShipBuilding);
                                        }
                                    }
                                } catch (InterruptedException e) {
                                    Thread.currentThread().interrupt();
                                }
                            }).start();
                        });
                    }
                    break;

                case "playerAction":
                    handlePlayerAction(evt);
                    updateWaitingRoomInfo();
                    break;

                case "shipUpdated":
                    handleShipUpdated(evt);
                    break;

                case "componentsUpdated":
                    if (isShipBuildingInitialized) {
                        refreshFullStateFromServer();
                    }
                    displayMessage("Available components updated");
                    break;

                case "componentBooked":
                    if (isShipBuildingInitialized) {
                        displayMessage("Component booked - refreshing display...");
                        refreshFullStateFromServer();
                    }
                    break;

                case "bookedComponentTaken":
                    if (isShipBuildingInitialized) {
                        displayMessage("Booked component taken - refreshing display...");
                        refreshFullStateFromServer();
                    }
                    break;

                default:
                    updateWaitingRoomInfo();
                    break;
            }
        } catch (Exception e) {
            displayError("Error handling property change event: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleRemoveMoment(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        boolean errorCorrection = false;

        if (shipBuildingSnapshot != null) {
            Map<String, Boolean> playerRemoveMoment = shipBuildingSnapshot.getPlayerRemoveMoment();

            if (playerRemoveMoment != null && currentNickname != null) {
                Boolean isCurrentPlayerInRemoveMode = playerRemoveMoment.get(currentNickname);
                errorCorrection = Boolean.TRUE.equals(isCurrentPlayerInRemoveMode);
            }
        }

        inErrorCorrection = errorCorrection;

        if (readyButton != null) {
            if (inErrorCorrection) {
                readyButton.setDisable(true);
                displayMessage("STILL IN ERROR CORRECTION - ship still has connection errors after your last change");
                displayMessage("You may need to remove more components or check different connections.");
            } else {
                readyButton.setDisable(false);
            }
        }
    }

    private void updateButtonStatesForCorrectionPhase() {
        Platform.runLater(() -> {
            if (readyButton != null && removeButton != null && leaveComponentButton != null && bookComponentButton != null) {
                if (inErrorCorrection) {
                    readyButton.setDisable(false);
                    readyButton.setText("Ready");

                    removeButton.setDisable(false);
                    removeButton.setVisible(true);
                    removeButton.setText(removeModeActive ? "Cancel Remove" : "Remove");

                    leaveComponentButton.setDisable(true);
                    bookComponentButton.setDisable(true);

                    displayMessage("ERROR CORRECTION: Use 'Remove' to select incorrect components. Click 'Ready' when ship is valid.");
                } else {
                    removeButton.setDisable(true);
                    removeButton.setVisible(true);
                    removeButton.setText("Remove");
                    removeModeActive = false;

                    readyButton.setDisable(false);
                    readyButton.setText("Ready");

                    leaveComponentButton.setDisable(componentInHand == null);
                    bookComponentButton.setDisable(componentInHand == null);
                }
            }
        });
    }

    private List<String> cardMessages = new ArrayList<>();
    private Timer cardCollectionTimer;

    private void handleCardMessage(String message) {
        if (message.startsWith("Card: ")) {
            String cardName = message.substring(6);
            cardMessages.add(cardName);

            if (cardCollectionTimer != null) {
                cardCollectionTimer.cancel();
            }

            cardCollectionTimer = new Timer();
            cardCollectionTimer.schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> {
                        if (!cardMessages.isEmpty()) {
                            cardMessages.clear();
                        }
                    });
                }
            }, 500);
        }
    }

    private void handlePlayerAction(PropertyChangeEvent evt) {
        Object[] args = (Object[]) evt.getNewValue();
        if (args != null && args.length >= 3) {
            String playerNick = (String) args[0];
            String action = (String) args[1];
            String details = (String) args[2];

            if ("SYSTEM".equals(playerNick)) {
                displayMessage(details);
            } else if (player != null && playerNick.equals(player.getNickname())) {
                if (!action.contains("Component")) {
                    displayMessage(action + " completed");
                }
            } else {
                displayMessage(playerNick + " " + action +
                        (details != null && !details.isEmpty() ? " - " + details : ""));
            }
        }
    }

    private void handleShipUpdated(PropertyChangeEvent evt) {
        Object[] shipArgs = (Object[]) evt.getNewValue();
        if (shipArgs != null && shipArgs.length >= 1) {
            String playerNick = (String) shipArgs[0];
            if (player != null && playerNick.equals(player.getNickname())) {
                displayMessage("Your ship has been updated!");
            } else {
                displayMessage(playerNick + "'s ship has been updated");
            }

            if (isShipBuildingInitialized) {
                refreshOpponentShipsFromServer();
            }
        }
    }

    public static GUIController getController() {
        try {
            FXMLLoader loader = new FXMLLoader(GUIController.class.getResource("/main_menu.fxml"));
            Parent root = loader.load();
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load GUI controller", e);
        }
    }

    public String getServerIp() {
        return serverIp;
    }

    public String getCurrentGameName() {
        return currentGameName;
    }

    public void setServerStub(VirtualServer stub) {
        this.serverStub = stub;
    }

    public void setVirtualView(VirtualView view) {
        this.virtualView = view;
    }

    public void setRMIClient(RMIClient client) {
        this.rmiClient = client;
    }

    public void setTCPClient(TCPClient client) {
        this.tcpClient = client;
    }

    public void setCurrentGameName(String gameName) {
        this.currentGameName = gameName;
    }

    public String getCurrentNickname() {
        return currentNickname;
    }

    public void setCurrentNickname(String nickname) {
        this.currentNickname = nickname;
    }

    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
        }
    }

    public void cleanup() {
        stopAutoRefresh();
        stopShipBuildingAutoRefresh();
        stopDrawCardAutoRefresh();
        stopTimerUpdates();
        hideRankingButtons();
    }

    private void stopDrawCardAutoRefresh() {
        if (drawCardRefreshTimer != null) {
            drawCardRefreshTimer.cancel();
            drawCardRefreshTimer = null;
        }
    }

    public void updateAvailableColors(Set<String> availableColors) {

        Platform.runLater(() -> {
            if (redButton != null) {
                redButton.setDisable(false);
                redButton.setOpacity(1.0);
            }
            if (blueButton != null) {
                blueButton.setDisable(false);
                blueButton.setOpacity(1.0);
            }
            if (greenButton != null) {
                greenButton.setDisable(false);
                greenButton.setOpacity(1.0);
            }
            if (yellowButton != null) {
                yellowButton.setDisable(false);
                yellowButton.setOpacity(1.0);
            }

            if (availableColors != null) {
                if (!availableColors.contains("r") && redButton != null) {
                    redButton.setDisable(true);
                    redButton.setSelected(false);
                    redButton.setOpacity(0.3);
                }
                if (!availableColors.contains("b") && blueButton != null) {
                    blueButton.setDisable(true);
                    blueButton.setSelected(false);
                    blueButton.setOpacity(0.3);
                }
                if (!availableColors.contains("g") && greenButton != null) {
                    greenButton.setDisable(true);
                    greenButton.setSelected(false);
                    greenButton.setOpacity(0.3);
                }
                if (!availableColors.contains("y") && yellowButton != null) {
                    yellowButton.setDisable(true);
                    yellowButton.setSelected(false);
                    yellowButton.setOpacity(0.3);
                }

                String currentColor = getSelectedColor();
                if (currentColor != null) {
                    String colorCode = mapColorNameToCode(currentColor);
                    if (colorCode != null && !availableColors.contains(colorCode)) {
                        SELECTED_COLOR_CACHE = null;
                    }
                }
            }
        });
    }

    private String mapColorNameToCode(String colorName) {
        if (colorName == null) return null;
        return switch (colorName) {
            case "red" -> "r";
            case "blue" -> "b";
            case "green" -> "g";
            case "yellow" -> "y";
            default -> null;
        };
    }

    public void showShipBuilding() {
        stopAutoRefresh();

        if (serverStub != null && currentGameName != null && currentNickname != null) {
            try {
                currentSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            } catch (Exception e) {
                displayError("Error fetching latest snapshot: " + e.getMessage());
            }
        }

        int gameLevel = (currentSnapshot != null && currentSnapshot.getLevel() != 0) ?
                currentSnapshot.getLevel() : 2;

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    tempColorCache = this.selectedColorCache;
                    tempGameName = this.currentGameName;
                    tempNickname = this.currentNickname;

                    FXMLLoader loader;
                    Parent root;
                    GUIController controller;
                    if (gameLevel == 2) {
                        loader = new FXMLLoader(getClass().getResource("/shipBuilding_2.fxml"));
                        root = loader.load();
                        controller = loader.getController();
                        controller.setPrimaryStage(primaryStage);
                        controller.serverStub = this.serverStub;
                        controller.rmiClient = this.rmiClient;
                        controller.tcpClient = this.tcpClient;
                        controller.serverIp = this.serverIp;
                        controller.game = this.game;
                        controller.player = this.player;
                        if (this.virtualView.getClass() == GUIVirtualView.class) {
                            GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                            guiVirtualView.updateController(controller);
                            controller.virtualView = guiVirtualView;
                        }
                        transitionWithType(root, "Galaxy Trucker - Ship Building (Level 2)", "sophisticated");
                        controller.initializeShipBuildingGrid2();
                        controller.startShipBuildingAutoRefresh();
                        displayMessage("Entering ship building phase (level 2)...");
                    } else {
                        loader = new FXMLLoader(getClass().getResource("/ShipBuilding.fxml"));
                        root = loader.load();
                        controller = loader.getController();
                        controller.setPrimaryStage(primaryStage);
                        controller.serverStub = this.serverStub;
                        controller.rmiClient = this.rmiClient;
                        controller.tcpClient = this.tcpClient;
                        controller.serverIp = this.serverIp;
                        controller.game = this.game;
                        controller.player = this.player;
                        if (this.virtualView instanceof GUIVirtualView) {
                            GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                            guiVirtualView.updateController(controller);
                            controller.virtualView = guiVirtualView;
                        }
                        transitionWithType(root, "Galaxy Trucker - Ship Building", "sophisticated");
                        controller.initializeShipBuildingGrid();
                        controller.startShipBuildingAutoRefresh();
                        displayMessage("Entering ship building phase...");
                    }
                } catch (IOException e) {
                    displayError("Error loading ship building screen: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    public void initializeShipBuildingGrid2() {
        if (gridPane != null) {
            try {
                displayMessage("Initializing ship building grid (level 2)...");
                initializeShipGrid2();
                startShipBuildingAutoRefresh();
                startTimerUpdates();
                hideRankingButtons();
                hasSelectedPosition = false;
                isShipBuildingInitialized = true;
                displayMessage("Ship building grid (level 2) initialized successfully!");
            } catch (Exception e) {
                displayError("Error initializing ship building grid (level 2): " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            displayError("GridPane not found - check FXML file (level 2)");
        }
    }

    private void initializeShipGrid2() {
        if (shipGridPane == null) {
            displayError("Ship grid not found in FXML (level 2)");
            return;
        }
        try {
            shipGridPane.getChildren().clear();
            for (int row = 5; row <= 9; row++) {
                for (int col = 4; col <= 10; col++) {
                    if (isValidShipPosition2(row, col)) {
                        addShipCell2(row, col);
                    }
                }
            }
            displayMessage("Ship grid (level 2) initialized with real ship shape");
        } catch (Exception e) {
            displayError("Error initializing ship grid (level 2): " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void addShipCell2(int gameRow, int gameCol) {
        StackPane shipCell = createShipCell(gameRow, gameCol);
        int gridRow, gridCol;
        if (gameRow == 5) gridRow = 0;
        else if (gameRow == 6) gridRow = 1;
        else if (gameRow == 7) gridRow = 2;
        else if (gameRow == 8) gridRow = 3;
        else gridRow = 4;
        gridCol = gameCol - 4;
        shipGridPane.add(shipCell, gridCol, gridRow);
    }

    private void initializeShipGrid() {
        if (shipGridPane == null) {
            displayError("Ship grid not found in FXML");
            return;
        }

        try {
            shipGridPane.getChildren().clear();

            for (int gameRow = 5; gameRow <= 9; gameRow++) {
                for (int gameCol = 4; gameCol <= 10; gameCol++) {

                    if (isValidShipPosition(gameRow, gameCol)) {
                        StackPane shipCell = createShipCell(gameRow, gameCol);

                        int gridCol = gameCol - 4;
                        int gridRow = gameRow - 5;

                        shipGridPane.add(shipCell, gridCol, gridRow);
                    }
                }
            }

            displayMessage("Ship grid initialized with real ship shape");

        } catch (Exception e) {
            displayError("Error initializing ship grid: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private boolean isValidShipPosition(int row, int col) {
        switch (row) {
            case 5:
                return col == 7;
            case 6:
                return col >= 6 && col <= 8;
            case 7:
                return col >= 5 && col <= 9;
            case 8:
                return col >= 5 && col <= 9;
            case 9:
                return (col >= 5 && col <= 6) || (col >= 8 && col <= 9);
            default:
                return false;
        }
    }

    private StackPane createShipCell(int gameRow, int gameCol) {
        StackPane cell = new StackPane();
        cell.setPrefSize(52, 52);
        cell.setMinSize(52, 52);
        cell.setMaxSize(52, 52);
        cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                "-fx-border-color: rgba(255,255,255,0.2); " +
                "-fx-border-width: 1;");

        if (gameRow == 7 && gameCol == 7) {
            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                    "-fx-border-color: rgba(255,255,255,0.5); " +
                    "-fx-border-width: 2;");
            return cell;
        }

        if (inErrorCorrection) {
            boolean hasRemovableComponent = (currentShipGrid != null &&
                    gameRow < currentShipGrid.length &&
                    gameCol < currentShipGrid[gameRow].length &&
                    currentShipGrid[gameRow][gameCol] != null &&
                    currentShipGrid[gameRow][gameCol].getId() > 0);

            if (hasRemovableComponent) {
                if (removeModeActive) {
                    cell.setOnMouseClicked(event -> handleRemoveComponent(gameRow, gameCol));

                    boolean isServerMarkedIncorrect = incorrectComponentPositions != null &&
                            incorrectComponentPositions.stream().anyMatch(p -> p.x == gameRow && p.y == gameCol);

                    if (isServerMarkedIncorrect) {
                        cell.setStyle(cell.getStyle() + "-fx-border-color: #FF4444; -fx-border-width: 3; -fx-background-color: rgba(255,68,68,0.3);");
                        Tooltip.install(cell, new Tooltip("Server marked as incorrect - Click to remove"));
                    } else {
                        cell.setStyle(cell.getStyle() + "-fx-border-color: #FFAA44; -fx-border-width: 2; -fx-background-color: rgba(255,170,68,0.2);");
                        Tooltip.install(cell, new Tooltip("Click to remove this component"));
                    }
                } else {
                    cell.setOnMouseClicked(null);
                    boolean isServerMarkedIncorrect = incorrectComponentPositions != null &&
                            incorrectComponentPositions.stream().anyMatch(p -> p.x == gameRow && p.y == gameCol);

                    if (isServerMarkedIncorrect) {
                        cell.setStyle(cell.getStyle() + "-fx-border-color: #FF4444; -fx-border-width: 3;");
                        Tooltip.install(cell, new Tooltip("Server marked as incorrect - use Remove mode"));
                    }
                }
            } else {
                cell.setOnMouseClicked(null);
            }
        } else {
            cell.setOnMouseClicked(event -> {
                if (pendingComponent != null && pendingRow == gameRow && pendingCol == gameCol) {
                    rotatePendingComponent();
                }
                else if (componentInHand != null) {
                    handleComponentDrop(gameRow, gameCol);
                }
            });
        }

        return cell;
    }


    private void handleRemoveComponent(int gameRow, int gameCol) {
        if (!inErrorCorrection || !removeModeActive) {
            displayMessage("You need to be in error correction phase and activate remove mode first.");
            return;
        }

        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Not connected to server");
            return;
        }

        if (currentShipGrid == null || gameRow >= currentShipGrid.length ||
                gameCol >= currentShipGrid[gameRow].length ||
                currentShipGrid[gameRow][gameCol] == null) {
            displayError("No component at position [" + gameRow + ", " + gameCol + "]");
            return;
        }

        ComponentData componentAtPosition = currentShipGrid[gameRow][gameCol];

        if (componentAtPosition.getId() == -1 || componentAtPosition.getId() == -2) {
            displayError("No component to remove at this position");
            return;
        }

        if (componentAtPosition.getId() == 0) {
            displayError("Cannot remove the central cabin!");
            return;
        }

        try {
            displayMessage("Removing " + componentAtPosition.getType() + " at [" + gameRow + ", " + gameCol + "]");

            serverStub.createNewRequest(currentGameName,
                    new org.example.Network.RequestHandlers.RemoveComponentRequest(currentNickname, gameRow, gameCol));

            removeModeActive = false;
            removeButton.setText("Remove");

            displayMessage("Component removal sent. You can remove more components or click Ready when done.");

            new Thread(() -> {
                try {
                    Thread.sleep(800);
                    Platform.runLater(() -> refreshFullStateFromServer());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            displayError("Error removing component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateButtonStatesForCorrection() {
        Platform.runLater(() -> {
            if (readyButton != null && removeButton != null && leaveComponentButton != null && bookComponentButton != null) {
                if (inErrorCorrection) {
                    readyButton.setDisable(true);
                    readyButton.setText("Ready");

                    removeButton.setDisable(false);
                    removeButton.setVisible(true);
                    removeButton.setText(removeModeActive ? "Cancel Remove" : "Remove");

                    leaveComponentButton.setDisable(true);
                    bookComponentButton.setDisable(true);

                    displayMessage("ERROR CORRECTION: Fix your ship before you can be ready. Use 'Remove' to select incorrect components. Click 'Ready' when ship is valid.");
                } else {
                    readyButton.setDisable(false);
                    readyButton.setText("Ready");

                    removeButton.setDisable(true);
                    removeButton.setVisible(true);
                    removeButton.setText("Remove");
                    removeModeActive = false;

                    leaveComponentButton.setDisable(componentInHand == null);
                    bookComponentButton.setDisable(componentInHand == null);
                }
            }
        });
    }


    private boolean handleComponentDrop(int gameRow, int gameCol) {
        if (componentInHand == null) {
            displayMessage("No component in hand to drop.");
            return false;
        }

        if (currentShipGrid != null && currentShipGrid[gameRow][gameCol] != null) {
            int id = currentShipGrid[gameRow][gameCol].getId();
            if (id >= 0) {
                displayError("This position is already occupied by another component!");
                return false;
            }
        }

        if (isBoardEffectivelyEmpty()) {
            if (!isAdjacentTo(gameRow, gameCol, 7, 7)) {
                displayError("The first component must be placed next to the central cabin!");
                return false;
            }
        } else {
            if (!hasAdjacentComponent(gameRow, gameCol)) {
                displayError("You can only place a component adjacent to another one!");
                return false;
            }
        }

        try {
            this.pendingComponent = this.componentInHand;
            this.pendingRow = gameRow;
            this.pendingCol = gameCol;
            this.pendingRotationCount = 0;
            this.componentInHand = null;

            displayMessage("Component placed temporarily. Click on it to rotate. Take another component to confirm.");

            displayShipGrid(this.currentShipGrid);
            displayComponentInHand();

            return true;
        } catch (Exception e) {
            displayError("Error during component drop: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    private boolean isBoardEffectivelyEmpty() {
        if (currentShipGrid == null) {
            return true;
        }
        for (int r = 0; r < currentShipGrid.length; r++) {
            for (int c = 0; c < currentShipGrid[r].length; c++) {
                if (currentShipGrid[r][c] != null && currentShipGrid[r][c].getId() > 0) {
                    return false;
                }
            }
        }
        return true;
    }

    private boolean isAdjacentTo(int r1, int c1, int r2, int c2) {
        int rowDiff = Math.abs(r1 - r2);
        int colDiff = Math.abs(c1 - c2);
        return (rowDiff == 1 && colDiff == 0) || (rowDiff == 0 && colDiff == 1);
    }

    private boolean hasAdjacentComponent(int row, int col) {
        if (currentShipGrid == null) {
            return false;
        }
        int[] dr = {-1, 1, 0, 0};
        int[] dc = {0, 0, -1, 1};

        for (int i = 0; i < 4; i++) {
            int newRow = row + dr[i];
            int newCol = col + dc[i];

            if (newRow >= 0 && newRow < currentShipGrid.length && newCol >= 0 && newCol < currentShipGrid[newRow].length) {
                ComponentData neighbor = currentShipGrid[newRow][newCol];
                if (neighbor != null && neighbor.getId() >= 0) {
                    return true;
                }
            }
        }
        return false;
    }

    private void handleUncoveredComponentClick(int componentIndex) {
        if (currentNickname == null || currentGameName == null) return;

        confirmPendingComponent();

        if (componentInHand != null) {
            try {
                serverStub.leaveComponent(currentGameName, currentNickname);
            } catch (Exception e) {
                displayError("Error leaving previous component: " + e.getMessage());
            }
        }

        try {
            serverStub.takeUncoveredComponent(currentGameName, currentNickname, componentIndex);
        } catch (Exception e) {
            displayError("Error taking component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void initializeShipBuildingGrid() {
        if (gridPane != null) {
            try {
                displayMessage("Initializing ship building grid...");
                initializeShipGrid();
                startShipBuildingAutoRefresh();
                isShipBuildingInitialized = true;
                displayMessage("Ship building grid initialized successfully!");
            } catch (Exception e) {
                displayError("Error initializing ship building grid: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            displayError("GridPane not found - check FXML file");
        }
    }

    private void refreshComponentGrid() {
        if (gridPane == null) {
            return;
        }
        gridPane.getChildren().clear();

        displayInitialTileGrid();
        displayUncoveredComponents();
    }

    private void displayInitialTileGrid() {
        if (allComponents == null || allComponents.isEmpty()) {
            return;
        }

        List<ComponentData> filteredComponents = allComponents.stream()
                .filter(component -> component != null && component.getId() != 0)
                .collect(java.util.stream.Collectors.toList());

        int maxComponentsPerRow = 13;
        for (int i = 0; i < filteredComponents.size(); i++) {
            int row = i / maxComponentsPerRow;
            int col = i % maxComponentsPerRow;
            displayCoveredTileInCell(row, col);
        }
    }

    private void displayCoveredTileInCell(int row, int col) {
        StackPane cellContainer = new StackPane();
        cellContainer.setPrefSize(40, 40);
        cellContainer.setStyle("-fx-background-color: #8B4513; -fx-border-color: #654321; -fx-border-width: 2; -fx-background-radius: 4;");

        Tooltip.install(cellContainer, new Tooltip("Covered Component\nClick to take"));

        cellContainer.setOnMouseClicked(e -> handleCoveredTileClick());
        gridPane.add(cellContainer, col, row);
    }

    private void handleCoveredTileClick() {
        if (currentNickname == null || currentGameName == null) return;

        confirmPendingComponent();

        if (componentInHand != null) {
            try {
                serverStub.leaveComponent(currentGameName, currentNickname);
            } catch (Exception e) {
                displayError("Error leaving previous component: " + e.getMessage());
            }
        }

        try {
            serverStub.takeComponent(currentGameName, currentNickname);
        } catch (Exception e) {
            displayError("Error taking component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayUncoveredComponents() {
        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            return;
        }

        List<ComponentData> filteredUncoveredComponents = uncoveredComponents.stream()
                .filter(component -> component != null && component.getId() != 0)
                .collect(Collectors.toList());

        int maxComponentsPerRow = 13;
        int startRow = (allComponents.size() / maxComponentsPerRow) + 1;

        for (int i = 0; i < filteredUncoveredComponents.size(); i++) {
            ComponentData component = filteredUncoveredComponents.get(i);
            int row = startRow + (i / maxComponentsPerRow);
            int col = i % maxComponentsPerRow;
            displayUncoveredComponentInCell(row, col, component, i);
        }
    }

    private void displayUncoveredComponentInCell(int row, int col, ComponentData component, int componentIndex) {
        if (component == null) return;

        ImageView componentImage = ComponentImageManager.getImageForComponent(component, 38, 38);
        StackPane cellContainer = new StackPane();
        if(componentImage != null) {
            cellContainer.getChildren().add(componentImage);
        }
        cellContainer.setPrefSize(40, 40);
        cellContainer.setStyle("-fx-background-color: lightyellow; -fx-border-color: orange; -fx-border-width: 1;");

        Tooltip.install(cellContainer, new Tooltip(component.getType() + "\nID: " + component.getId() + "\nClick to take"));

        cellContainer.setOnMouseClicked(e -> {
            handleUncoveredComponentClick(componentIndex);
        });

        gridPane.add(cellContainer, col, row);
    }

    private void displayComponentInHand() {
        if (componentInHandPane != null) {
            componentInHandPane.getChildren().clear();

            if (componentInHand != null && !inErrorCorrection) {
                ImageView componentImage = ComponentImageManager.getImageForComponent(componentInHand, 50, 50);
                if (componentImage != null) {
                    componentInHandPane.getChildren().add(componentImage);
                    componentInHandPane.setOnDragDetected(event -> {
                        Dragboard db = componentInHandPane.startDragAndDrop(TransferMode.MOVE);
                        ClipboardContent content = new ClipboardContent();
                        content.putString("component_in_hand");
                        db.setContent(content);
                        event.consume();
                    });
                }
            } else {
                componentInHandPane.setOnDragDetected(null);
            }
        }

        updateButtonStatesForCorrection();
    }

    private void checkForStateChange() {
        if (game != null && game.getCurrState() != null) {
            String currentState = game.getCurrState().stateToString();

            boolean isDrawCard = false;
            boolean isPopulateShip = false;
            if (currentState != null) {
                String lowerState = currentState.toLowerCase();
                isDrawCard = lowerState.contains("drawcard") ||
                        lowerState.contains("draw card") ||
                        lowerState.contains("draw_card") ||
                        currentState.equals("DrawCardState") ||
                        currentState.contains("DrawCard");

                isPopulateShip = lowerState.contains("populateship") ||
                        lowerState.contains("populate ship") ||
                        lowerState.contains("populate_ship") ||
                        currentState.equals("PopulateShipState") ||
                        currentState.contains("PopulateShip");
            }

            if (isDrawCard) {
                Platform.runLater(() -> showDrawCard());
            } else if (isPopulateShip) {
                userIsInteracting = false;
                Platform.runLater(() -> showPopulateShip());
            }
        }
    }

    private void startShipBuildingAutoRefresh() {
        if (shipBuildingRefreshTimer != null) {
            shipBuildingRefreshTimer.cancel();
        }
        shipBuildingRefreshTimer = new Timer(true);
        shipBuildingRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                if (!userIsInteracting && pendingComponent == null) {
                    checkForStateChange();
                    refreshFullStateFromServer();
                }
            }
        }, 2000, 3500);
    }

    private void refreshFullStateFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }
        try {
            final GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            final List<ComponentData> mainStack = serverStub.getUncoveredComponents(currentGameName);

            Platform.runLater(() -> {
                if (snapshot == null) {
                    return;
                }

                String currentState = snapshot.getStateName();

                boolean isDrawCardState = false;
                boolean isPopulateShipState = false;
                if (currentState != null) {
                    String lowerState = currentState.toLowerCase();
                    isDrawCardState = lowerState.contains("drawcard") ||
                            lowerState.contains("draw card") ||
                            lowerState.contains("draw_card") ||
                            currentState.equals("DrawCardState") ||
                            currentState.contains("DrawCard");

                    isPopulateShipState = lowerState.contains("populateship") ||
                            lowerState.contains("populate ship") ||
                            lowerState.contains("populate_ship") ||
                            currentState.equals("PopulateShipState") ||
                            currentState.contains("PopulateShip");
                }

                if (isDrawCardState) {
                    showDrawCard();
                    return;
                }

                if (isPopulateShipState) {
                    showPopulateShip();
                    return;
                }

                this.currentSnapshot = snapshot;

                this.allComponents = mainStack;
                this.uncoveredComponents = snapshot.getUncoveredComponents();
                this.componentInHand = snapshot.getTookComponent();
                if(snapshot.getPlayerShip() != null) {
                    this.currentShipGrid = snapshot.getPlayerShip().getShipGrid();
                    this.incorrectComponentPositions = snapshot.getPlayerShip().getIncorrectComponentPositions();
                    if (currentShipGrid[7][7] == null || currentShipGrid[7][7].getId() != 0) {
                        placeCentralCabin();
                    }
                    int componentCount = 0;
                    for (int i = 0; i < currentShipGrid.length; i++) {
                        if (currentShipGrid[i] != null) {
                            for (int j = 0; j < currentShipGrid[i].length; j++) {
                                if (currentShipGrid[i][j] != null) {
                                    componentCount++;
                                }
                            }
                        }
                    }
                }

                refreshComponentGrid();
                if(this.currentShipGrid != null) {
                    displayShipGrid(this.currentShipGrid);
                }
                displayComponentInHand();
                displayOpponentShips(snapshot.getOtherPlayersShips());

                ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                if (shipBuildingSnapshot != null) {
                    displayCardDecks(shipBuildingSnapshot);
                    if (snapshot.getPlayerShip() != null) {
                        displayBookedComponents(snapshot.getPlayerShip().getBookedComponents());
                    }
                    handleRemoveMoment(shipBuildingSnapshot);

                    if (currentSnapshot != null && currentSnapshot.getLevel() == 2) {
                        updateRankingButtonsAvailability();

                        List<String> readyPlayers = currentSnapshot.getReadyPlayers();
                        if (readyPlayers != null && readyPlayers.contains(currentNickname)) {
                            if (readyButton != null) {
                                readyButton.setDisable(true);
                            }
                        }

                        Map<String, Integer> readyPlayersPositions = shipBuildingSnapshot.getReadyPlayersPositions();
                        if (readyPlayersPositions != null && readyPlayersPositions.containsKey(currentNickname)) {
                            hasSelectedPosition = true;
                            hideRankingButtons();
                        } else {
                            hasSelectedPosition = false;
                        }

                        checkIfAllPlayersSelectedPosition();
                    }
                } else {
                    if (cardDecksContainer != null) {
                        cardDecksContainer.getChildren().clear();
                    }
                    handleRemoveMoment(null);
                }
            });
        } catch (Exception e) {
            Platform.runLater(() -> displayError("Error refreshing game state: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    private void stopShipBuildingAutoRefresh() {
        if (shipBuildingRefreshTimer != null) {
            shipBuildingRefreshTimer.cancel();
            shipBuildingRefreshTimer = null;
        }
    }

    private void rotatePendingComponent() {
        if (pendingComponent == null) {
            return;
        }

        try {
            String type = pendingComponent.getType().toLowerCase();
            if (type.contains("engine")) {
                displayError("Engines cannot be rotated!");
                return;
            }

            serverStub.shiftComponent(currentGameName, currentNickname);

            String temp = pendingComponent.getFrontConnection();
            pendingComponent.setFrontConnection(pendingComponent.getLeftConnection());
            pendingComponent.setLeftConnection(pendingComponent.getBackConnection());
            pendingComponent.setBackConnection(pendingComponent.getRightConnection());
            pendingComponent.setRightConnection(temp);

            pendingRotationCount = (pendingRotationCount + 1) % 4;

            displayMessage("Component rotated 90° clockwise. (Rotation " + pendingRotationCount + "/4)");

            displayShipGrid(this.currentShipGrid);

        } catch (Exception e) {
            displayError("Error rotating component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void confirmPendingComponent() {
        if (pendingComponent == null) {
            return;
        }

        try {
            componentRotations.put(pendingComponent.getId(), pendingRotationCount);

            serverStub.putComponent(currentGameName, currentNickname, pendingRow, pendingCol);

            pendingComponent = null;
            pendingRow = -1;
            pendingCol = -1;
            pendingRotationCount = 0;

            displayMessage("Component placed successfully!");

            refreshFullStateFromServer();

        } catch (Exception e) {
            displayError("Error confirming component placement: " + e.getMessage());
        }
    }

    @FXML
    private void handleLeaveComponent() {
        if (inErrorCorrection) {
            displayMessage("Leave component is disabled during error correction phase.");
            return;
        }

        confirmPendingComponent();
        if (componentInHand != null) {
            try {
                serverStub.leaveComponent(currentGameName, currentNickname);
                componentInHand = null;
                displayComponentInHand();
                displayMessage("Component left successfully.");
            } catch (Exception e) {
                displayError("Error leaving component: " + e.getMessage());
            }
        } else {
            displayMessage("No component in hand to leave.");
        }
    }

    private int calculateRotationFromConnections(ComponentData component) {
        if (component == null) {
            return 0;
        }
        return 0;
    }

    private void displayShipGrid(ComponentData[][] shipGrid) {
        if (shipGridPane == null) {
            return;
        }
        shipGridPane.getChildren().clear();

        int gameLevel = 1;
        if (currentSnapshot != null && currentSnapshot.getLevel() != 0) {
            gameLevel = currentSnapshot.getLevel();
        }

        Image astronautImg = null;
        Image batteryImg = null;
        try {
            astronautImg = new Image(getClass().getResourceAsStream("/images/astronaut.png"));
            if (astronautImg == null || astronautImg.isError()) {
                System.out.println("ASTRONAUT IMAGE NULL OR ERROR");
            }
        } catch (Exception e) {
            System.err.println("Could not load astronaut.png");
        }
        try {
            batteryImg = new Image(getClass().getResourceAsStream("/images/battery.png"));
            if (batteryImg == null || batteryImg.isError()) {
                System.out.println("BATTERY IMAGE NULL OR ERROR");
            }
        } catch (Exception e) {
            System.err.println("Could not load battery.png");
        }

        ComponentData[][] displayGrid = (shipGrid != null) ? shipGrid : new ComponentData[12][12];

        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                boolean valid = (gameLevel == 2) ? isValidShipPosition2(gameRow, gameCol) : isValidShipPosition(gameRow, gameCol);
                if (valid) {
                    StackPane cell = createShipCell(gameRow, gameCol);
                    int gridCol = gameCol - 4;
                    int gridRow = gameRow - 5;

                    ComponentData comp = null;
                    boolean isPending = false;

                    if (pendingComponent != null && gameRow == pendingRow && gameCol == pendingCol) {
                        comp = pendingComponent;
                        isPending = true;
                    } else if (gameRow < displayGrid.length && gameCol < displayGrid[gameRow].length) {
                        comp = displayGrid[gameRow][gameCol];
                    }

                    int rotationDegrees = 0;
                    if (comp != null) {
                        if (isPending) {
                            rotationDegrees = pendingRotationCount * 90;
                        } else {
                            Integer storedRotation = componentRotations.get(comp.getId());
                            if (storedRotation != null) {
                                rotationDegrees = storedRotation * 90;
                            } else {
                                rotationDegrees = calculateRotationFromConnections(comp) * 90;
                            }
                        }
                    }

                    ImageView img = null;
                    if (comp != null) {
                        if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                            img = ComponentImageManager.getImageForComponent(comp, 48, 48, rotationDegrees, getSelectedColor());
                        } else {
                            img = ComponentImageManager.getImageForComponent(comp, 48, 48, rotationDegrees);
                        }
                    }

                    if (comp != null) {
                        if (comp.getId() == 0 && comp.getType().equals("Cabine")) {
                            String playerColor = getSelectedColor();
                            String borderColor = switch (playerColor.toLowerCase()) {
                                case "red" -> "#FF0000";
                                case "blue" -> "#0000FF";
                                case "green" -> "#00FF00";
                                case "yellow" -> "#FFFF00";
                                default -> "#FFFFFF";
                            };
                            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                                    "-fx-border-color: " + borderColor + ";" +
                                    "-fx-border-width: 3;" +
                                    "-fx-border-radius: 4;");
                        } else if (isPending) {
                            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                                    "-fx-border-color: #FFFF00;" +
                                    "-fx-border-width: 3;" +
                                    "-fx-border-radius: 4;");
                        } else {
                            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                                    "-fx-border-color: rgba(255,255,255,0.2);" +
                                    "-fx-border-width: 1;");
                        }
                    }

                    if (img != null) {
                        cell.getChildren().add(img);
                        if (isPending) {
                            cell.setStyle("-fx-border-color: yellow; -fx-border-width: 2; -fx-background-color: rgba(255,255,0,0.1);");
                            Tooltip.install(cell, new Tooltip("Pending: " + comp.getType() + "\nClick to rotate"));
                        }
                    }

                    if (comp != null) {
                        HBox overlayBox = new HBox(2);
                        overlayBox.setAlignment(Pos.CENTER);
                        boolean hasOverlay = false;
                        if (comp instanceof org.example.Network.DTO.Component.CabineData cabine) {
                            int numAstronauts = cabine.getNumAstronauts();
                            System.out.println("Cabina trovata con astronauti: " + numAstronauts);
                            if (astronautImg != null && numAstronauts > 0) {
                                for (int i = 0; i < numAstronauts; i++) {
                                    ImageView astroView = new ImageView(astronautImg);
                                    astroView.setFitWidth(16);
                                    astroView.setFitHeight(16);
                                    overlayBox.getChildren().add(astroView);
                                }
                                hasOverlay = true;
                            }
                        }
                        if (comp instanceof org.example.Network.DTO.Component.BatteryComponentData battery) {
                            int numBatteries = battery.getBatteryAvailable();
                            System.out.println("Batteria trovata con carica: " + numBatteries);
                            if (batteryImg != null && numBatteries > 0) {
                                for (int i = 0; i < numBatteries; i++) {
                                    ImageView batteryView = new ImageView(batteryImg);
                                    batteryView.setFitWidth(16);
                                    batteryView.setFitHeight(16);
                                    overlayBox.getChildren().add(batteryView);
                                }
                                hasOverlay = true;
                            }
                        }
                        if (hasOverlay) {
                            cell.getChildren().add(overlayBox);
                        }
                    }

                    shipGridPane.add(cell, gridCol, gridRow);
                }
            }
        }
    }

    private void refreshOpponentShipsFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);

            if (snapshot == null) {
                return;
            }

            Map<String, PlayerShipData> otherPlayersShips = snapshot.getOtherPlayersShips();
            if (otherPlayersShips == null || otherPlayersShips.isEmpty()) {
                Platform.runLater(() -> clearOpponentShipsDisplay());
                return;
            }
            Platform.runLater(() -> displayOpponentShips(otherPlayersShips));

        } catch (Exception e) {
            displayError("Error fetching opponent ships: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayOpponentShips(Map<String, PlayerShipData> opponentShips) {
        if (opponentShipsContainer == null || opponentShips == null) {
            return;
        }
        Platform.runLater(() -> {
            opponentShipsContainer.getChildren().clear();
            if (opponentShips.isEmpty()) {
                Label noPlayersLabel = new Label("No other players yet.");
                noPlayersLabel.setStyle("-fx-text-fill: white;");
                opponentShipsContainer.getChildren().add(noPlayersLabel);
                return;
            }
            int gameLevel = 1;
            if (currentSnapshot != null && currentSnapshot.getLevel() != 0) {
                gameLevel = currentSnapshot.getLevel();
            }
            for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
                String playerName = entry.getKey();
                PlayerShipData shipData = entry.getValue();
                VBox shipContainer = new VBox(5);
                shipContainer.setAlignment(Pos.CENTER);
                Label nameLabel = new Label(playerName);
                nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");
                if (shipData != null) {
                    StackPane shipPane = new StackPane();
                    double size = 120;
                    shipPane.setPrefSize(size, size);
                    shipPane.setMinSize(size, size);
                    shipPane.setMaxSize(size, size);
                    String bgPath = (gameLevel == 2) ? "/images/cardboard-1b.jpg" : "/images/cardboard-1.jpg";
                    ImageView bg = new ImageView(new Image(getClass().getResourceAsStream(bgPath)));
                    bg.setFitWidth(size);
                    bg.setFitHeight(size);
                    bg.setPreserveRatio(false);
                    GridPane grid = new GridPane();
                    for (int gameRow = 5; gameRow <= 9; gameRow++) {
                        for (int gameCol = 4; gameCol <= 10; gameCol++) {
                            boolean valid = (gameLevel == 2) ? isValidShipPosition2(gameRow, gameCol) : isValidShipPosition(gameRow, gameCol);
                            if (valid) {
                                StackPane cell = createShipCell(gameRow, gameCol);
                                cell.setPrefSize(20, 20);
                                cell.setMinSize(20, 20);
                                cell.setMaxSize(20, 20);
                                ComponentData[][] displayGrid = shipData.getShipGrid();
                                ComponentData comp = null;
                                if (gameRow < displayGrid.length && gameCol < displayGrid[gameRow].length) {
                                    comp = displayGrid[gameRow][gameCol];
                                }
                                int rotationDegrees = 0;
                                if (comp != null) {
                                    Integer storedRotation = componentRotations.get(comp.getId());
                                    if (storedRotation != null) {
                                        rotationDegrees = storedRotation * 90;
                                    }
                                }
                                ImageView img = null;
                                if (comp != null) {
                                    if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                                        img = ComponentImageManager.getImageForComponent(comp, 18, 18, rotationDegrees, shipData.getPlayerColor());
                                    } else {
                                        img = ComponentImageManager.getImageForComponent(comp, 18, 18, rotationDegrees);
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
                    }
                    grid.setHgap(0);
                    grid.setVgap(0);
                    grid.setPadding(Insets.EMPTY);
                    grid.setAlignment(Pos.CENTER);
                    grid.setMouseTransparent(true);
                    shipPane.getChildren().addAll(bg, grid);
                    shipContainer.getChildren().addAll(nameLabel, shipPane);
                } else {
                    shipContainer.getChildren().add(nameLabel);
                }
                opponentShipsContainer.getChildren().add(shipContainer);
            }
        });
    }

    private void clearOpponentShipsDisplay() {
        if (opponentShipsContainer != null) {
            opponentShipsContainer.getChildren().clear();
        }
    }

    private VBox createDeckContainer(int deckIndex, String ownerNickname) {
        VBox container = new VBox(5);
        container.setAlignment(Pos.CENTER);
        container.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3); -fx-padding: 10; -fx-border-color: white; -fx-border-width: 1;");

        ImageView deckImage = new ImageView();
        deckImage.setFitHeight(120);
        deckImage.setFitWidth(80);
        deckImage.setPreserveRatio(true);
        deckImage.setPickOnBounds(true);

        String imagePath = getDeckImagePath(deckIndex);
        try {
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            deckImage.setImage(image);
        } catch (Exception e) {
            try {
                Image defaultImage = new Image(getClass().getResourceAsStream("/images/GT-cards_I_IT_0121.jpg"));
                deckImage.setImage(defaultImage);
            } catch (Exception ex) {
                displayMessage("Could not load deck image for deck " + deckIndex);
            }
        }

        Label deckLabel = new Label("Deck " + deckIndex);
        deckLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        if (ownerNickname != null) {
            Label ownerLabel = new Label("Occupied by " + ownerNickname);
            ownerLabel.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            container.getChildren().addAll(deckImage, deckLabel, ownerLabel);
        } else {
            container.getChildren().addAll(deckImage, deckLabel);
        }

        deckImage.setOnMouseClicked(event -> handleDeckClick(deckIndex, ownerNickname));

        return container;
    }

    private String getDeckImagePath(int deckIndex) {
        return "/images/GT-cards_I_IT_0121.jpg";
    }
    private void showDeckCardsModal(int deckIndex, List<AdventureCardData> cardNames) {
        if (cardNames == null || cardNames.isEmpty()) {
            displayMessage("No cards in this deck.");
            return;
        }
        Stage modalStage = new Stage();
        modalStage.initOwner(primaryStage);
        modalStage.setTitle("Deck " + deckIndex + " Cards");
        modalStage.setResizable(false);

        VBox root = new VBox(15);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #222; -fx-padding: 30;");

        HBox cardsBox = new HBox(20);
        cardsBox.setAlignment(Pos.CENTER);

        for (AdventureCardData cardName : cardNames) {
            VBox cardContainer = new VBox(5);
            cardContainer.setAlignment(Pos.CENTER);
            cardContainer.setStyle("-fx-background-color: #333; -fx-padding: 10; -fx-border-color: white; -fx-border-width: 1;");

            Integer cardId = cardName.getId();
            String imagePath = null;
            if (cardId != null) {
                imagePath = "/images/c_" + cardId + ".jpg";
            }

            if (imagePath != null) {
                try {
                    ImageView cardImage = new ImageView(new Image(getClass().getResourceAsStream(imagePath)));
                    cardImage.setFitHeight(150);
                    cardImage.setFitWidth(100);
                    cardImage.setPreserveRatio(true);
                    cardContainer.getChildren().add(cardImage);
                } catch (Exception e) {
                    Label fallback = new Label(cardName.getCardType() + " (err)");
                    fallback.setStyle("-fx-text-fill: red;");
                    cardContainer.getChildren().add(fallback);
                    System.err.println("Failed to load image for card: " + cardName.getCardType() + " from path: " + imagePath);
                }
            } else {
                Label fallback = new Label(cardName.getCardType());
                fallback.setStyle("-fx-text-fill: white;");
                cardContainer.getChildren().add(fallback);
                System.err.println("Could not find ID for card name: " + cardName.getCardType());
            }

            Label nameLabel = new Label(cardName.getCardType());
            nameLabel.setStyle("-fx-text-fill: white; -fx-font-size: 12px;");
            cardContainer.getChildren().add(nameLabel);
            cardsBox.getChildren().add(cardContainer);
        }

        Button leaveDeckButton = new Button("Leave Deck");
        leaveDeckButton.setOnAction(e -> {
            modalStage.close();
            leaveDeck();
        });

        Button justCloseButton = new Button("Just Close");
        justCloseButton.setOnAction(e -> modalStage.close());

        HBox buttonBox = new HBox(10, justCloseButton, leaveDeckButton);
        buttonBox.setAlignment(Pos.CENTER);

        root.getChildren().addAll(cardsBox, buttonBox);

        Scene scene = new Scene(root);
        modalStage.setScene(scene);
        modalStage.showAndWait();
    }

    private void handleDeckClick(int deckIndex, String ownerNickname) {
        if (ownerNickname != null && !ownerNickname.equals(currentNickname)) {
            displayMessage("Deck " + deckIndex + " is currently being viewed by " + ownerNickname);
            return;
        }

        if (ownerNickname != null && ownerNickname.equals(currentNickname)) {
            if (currentSnapshot != null && currentSnapshot.getShipBuildingStateSnapshot() != null) {
                Map<String, List<AdventureCardData>> playerDeckView = currentSnapshot.getShipBuildingStateSnapshot().getPlayerDeckView();
                if (playerDeckView != null && playerDeckView.containsKey(currentNickname)) {
                    List<AdventureCardData> cardNames = playerDeckView.get(currentNickname);
                    showDeckCardsModal(deckIndex, cardNames);
                }
            }
        } else {
            pickDeck(deckIndex);
        }
    }

    private void pickDeck(int deckIndex) {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot pick deck: missing server connection or player info");
            return;
        }

        try {
            displayMessage("Requesting to view deck " + deckIndex + "...");

            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                if (snapshot != null && snapshot.getShipBuildingStateSnapshot() != null) {
                    ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                    Map<String, Integer> viewingDeckMap = shipBuildingSnapshot.getPlayerViewingDeck();
                    if (viewingDeckMap != null && viewingDeckMap.containsKey(currentNickname)) {
                        Integer currentDeck = viewingDeckMap.get(currentNickname);

                        Map<String, List<AdventureCardData>> deckViewMap = shipBuildingSnapshot.getPlayerDeckView();
                        if (deckViewMap != null && deckViewMap.containsKey(currentNickname)) {
                            List<AdventureCardData> cardNames = deckViewMap.get(currentNickname);
                            showDeckCardsModal(currentDeck, cardNames);
                            return;
                        }
                    }
                }
            } catch (Exception e) {
                displayMessage("Error checking current state: " + e.getMessage());
            }

            serverStub.createNewRequest(currentGameName, new PickSmallDeckRequest(currentNickname, deckIndex));
        } catch (Exception e) {
            displayError("Error picking deck: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void leaveDeck() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot leave deck: missing server connection or player info");
            return;
        }

        try {
            displayMessage("Leaving deck view...");

            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                if (snapshot != null && snapshot.getShipBuildingStateSnapshot() != null) {
                    ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                    Map<String, Integer> viewingDeckMap = shipBuildingSnapshot.getPlayerViewingDeck();
                    if (viewingDeckMap != null && viewingDeckMap.containsKey(currentNickname)) {
                        Integer currentDeck = viewingDeckMap.get(currentNickname);
                    }
                }
            } catch (Exception e) {
                displayMessage("Error checking state before leaving: " + e.getMessage());
            }

            serverStub.createNewRequest(currentGameName, new LeaveDeckRequest(currentNickname));

            cardMessages.clear();
            if (cardCollectionTimer != null) {
                cardCollectionTimer.cancel();
                cardCollectionTimer = null;
            }

        } catch (Exception e) {
            displayError("Error leaving deck: " + e.getMessage());
            e.printStackTrace();
        }
    }


    private void log(String message) {
        System.out.println("GUI Message: " + message);
    }


    private void displayCardDecks(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        if (cardDecksContainer == null) {
            return;
        }

        Platform.runLater(() -> {
            cardDecksContainer.getChildren().clear();

            if (shipBuildingSnapshot == null) {
                return;
            }

            List<Integer> smallDecksCount = shipBuildingSnapshot.getSmallDecksCount();
            if (smallDecksCount == null || smallDecksCount.isEmpty()) {
                return;
            }

            Map<Integer, String> deckOwners = shipBuildingSnapshot.getDeckOwners();

            for (int i = 0; i < smallDecksCount.size(); i++) {
                String owner = (deckOwners != null && deckOwners.containsKey(i)) ? deckOwners.get(i) : null;
                VBox deckContainer = createDeckContainer(i, owner);
                cardDecksContainer.getChildren().add(deckContainer);
            }
        });
    }

    private void placeCentralCabin() {
        if (currentShipGrid == null) {
            return;
        }

        try {
            CabineData centralCabin = new CabineData();
            centralCabin.setId(0);
            centralCabin.setType("Cabine");
            centralCabin.setName("Cabine");
            centralCabin.setDiscovered(true);
            centralCabin.setCentral(true);
            centralCabin.setNumAstronauts(0);
            centralCabin.setHasPurpleAlien(false);
            centralCabin.setHasBrownAlien(false);

            centralCabin.setFrontConnection("UNIVERSAL");
            centralCabin.setRightConnection("UNIVERSAL");
            centralCabin.setBackConnection("UNIVERSAL");
            centralCabin.setLeftConnection("UNIVERSAL");

            currentShipGrid[7][7] = centralCabin;

            componentRotations.put(0, 0);

            displayMessage("Central cabin automatically placed in ship center!");

        } catch (Exception e) {
            displayError("Error placing central cabin: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private GridPane createOpponentShipGrid(PlayerShipData opponentData) {
        GridPane opponentGridPane = new GridPane();
        ComponentData[][] gridData = opponentData.getShipGrid();
        String opponentColor = opponentData.getPlayerColor();

        if (gridData != null) {
            for (int row = 0; row < gridData.length; row++) {
                for (int col = 0; col < gridData[row].length; col++) {
                    ComponentData comp = gridData[row][col];
                    if (comp != null && comp.getId() != -1 && comp.getId() != -2) {
                        int rotation = componentRotations.getOrDefault(comp.getId(), 0) * 90;

                        ImageView img;
                        if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                            img = ComponentImageManager.getImageForComponent(comp, 20, 20, rotation, opponentColor);
                        } else {
                            img = ComponentImageManager.getImageForComponent(comp, 20, 20, rotation);
                        }

                        if (img != null) {
                            opponentGridPane.add(img, col, row);
                        }
                    }
                }
            }
        }
        return opponentGridPane;
    }

    @FXML
    private void handleBookComponent() {
        if (inErrorCorrection) {
            displayMessage("You cannot book a component during error correction. Use Remove mode to remove incorrect components.");
            return;
        }
        if (componentInHand == null) {
            displayError("You must have a component in hand to book it.");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName, new BookComponentRequest(currentNickname));
            displayMessage("Component booked successfully!");
            componentInHand = null;
            displayComponentInHand();

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> refreshFullStateFromServer());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        } catch (Exception e) {
            displayError("Error booking component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayBookedComponents(List<ComponentData> bookedComponents) {
        if (bookedComponentPane1 == null || bookedComponentPane2 == null) {
            return;
        }

        Platform.runLater(() -> {
            bookedComponentPane1.getChildren().clear();
            bookedComponentPane2.getChildren().clear();

            if (bookedComponents != null && !bookedComponents.isEmpty()) {
                if (bookedComponents.size() > 0 && bookedComponents.get(0) != null) {
                    ComponentData comp1 = bookedComponents.get(0);
                    ImageView img1 = ComponentImageManager.getImageForComponent(comp1, 45, 45);
                    img1.setOnMouseClicked(e -> handleBookedComponentClick(0));
                    bookedComponentPane1.getChildren().add(img1);
                }

                if (bookedComponents.size() > 1 && bookedComponents.get(1) != null) {
                    ComponentData comp2 = bookedComponents.get(1);
                    ImageView img2 = ComponentImageManager.getImageForComponent(comp2, 45, 45);
                    img2.setOnMouseClicked(e -> handleBookedComponentClick(1));
                    bookedComponentPane2.getChildren().add(img2);
                }
            }
        });
    }

    private void handleBookedComponentClick(int componentIndex) {
        if (componentInHand != null) {
            displayError("You already have a component in hand. Place it or leave it first.");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName, new TakeBookedComponentRequest(currentNickname, componentIndex));
            displayMessage("Took booked component. You can now place it.");
        } catch (Exception e) {
            displayError("Error taking booked component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void transitionWithType(Parent newRoot, String title, String transitionType) {
        switch (transitionType.toLowerCase()) {
            case "slide_left":
                GUIView.slideTransitionToScene(newRoot, title, "left");
                break;
            case "slide_right":
                GUIView.slideTransitionToScene(newRoot, title, "right");
                break;
            case "slide_up":
                GUIView.slideTransitionToScene(newRoot, title, "up");
                break;
            case "slide_down":
                GUIView.slideTransitionToScene(newRoot, title, "down");
                break;
            case "sophisticated":
                GUIView.sophisticatedTransitionToScene(newRoot, title);
                break;
            case "fade":
            default:
                GUIView.transitionToScene(newRoot, title);
                break;
        }
    }

    @FXML
    private void handleReady(ActionEvent event) {
        if (currentScreen != null && currentScreen.equals("populateship")) {
            handlePopulateShipReady();
            return;
        }

        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Not connected to server or missing game/player info");
            return;
        }

        if (inErrorCorrection) {
            displayError("You must fix your ship before you can be ready. Remove or reposition incorrect components as indicated, then try again.");
            readyButton.setDisable(true);
            return;
        }

        if (componentInHand != null) {
            componentInHand = null;
            updateComponentInHandDisplay();
        }

        try {
            int gameLevel = (currentSnapshot != null && currentSnapshot.getLevel() != 0) ? currentSnapshot.getLevel() : 1;

            if (gameLevel == 2) {
                serverStub.ready(currentGameName, currentNickname);
                readyButton.setDisable(true);
                displayMessage("Ready status sent to server. Choose your position in the ranking.");

                showRankingButtons();

                new Thread(() -> {
                    try {
                        Thread.sleep(500);
                        Platform.runLater(() -> {
                            updateRankingButtonsAvailability();
                            refreshFullStateFromServer();
                        });
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                serverStub.ready(currentGameName, currentNickname);
                readyButton.setDisable(true);
                displayMessage("Ready status sent to server. Waiting for other players...");
                new Thread(() -> {
                    try {
                        Thread.sleep(200);
                        Platform.runLater(this::refreshFullStateFromServer);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        } catch (Exception e) {
            displayError("Failed to send ready status: " + e.getMessage());
            readyButton.setDisable(false);
        }
    }

    private void handlePopulateShipReady() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Not connected to server or missing game/player info");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName,
                    new org.example.Network.RequestHandlers.ReadyRequest(currentNickname));
            readyButton.setDisable(true);
            displayMessage("Ready status sent to server. Waiting for other players...");

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> refreshPopulateShipState());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            displayError("Failed to send ready status: " + e.getMessage());
            readyButton.setDisable(false);
        }
    }

    private void updateComponentInHandDisplay() {
        System.out.println("Component in hand cleared");
    }

    @FXML
    private void handleRemove() {
        if (!inErrorCorrection) {
            displayError("Remove mode is only available during error correction phase.");
            return;
        }

        removeModeActive = !removeModeActive;

        if (removeModeActive) {
            displayMessage("REMOVE MODE: Click on any component to remove it.");
            removeButton.setText("Cancel Remove");
        } else {
            displayMessage("Remove mode cancelled.");
            removeButton.setText("Remove");
        }

        if (currentShipGrid != null) {
            displayShipGrid(currentShipGrid);
        }
    }

    public void showDrawCard() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    currentScreen = "drawcard";

                    stopShipBuildingAutoRefresh();
                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try {
                            currentSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                        } catch (Exception e) {
                            displayError("Error fetching latest snapshot for DrawCard: " + e.getMessage());
                        }
                    }

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/DrawCard.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();

                    controller.setPrimaryStage(primaryStage);
                    controller.currentScreen = "drawcard";

                    controller.currentSnapshot = this.currentSnapshot;
                    controller.currentShipGrid = this.currentShipGrid;
                    controller.currentGameName = this.currentGameName;
                    controller.currentNickname = this.currentNickname;
                    controller.serverStub = this.serverStub;
                    controller.serverIp = this.serverIp;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.selectedColorCache = this.selectedColorCache;
                    controller.game = this.game;
                    controller.player = this.player;

                    if (game != null && player != null) {
                        controller.setGameContext(game, player);
                        displayMessage("Game context transferred successfully to DrawCard controller");
                    } else {
                        displayError("Cannot transfer game context: game or player is null in current controller");
                        displayMessage("Game: " + (game != null ? "OK" : "NULL"));
                        displayMessage("Player: " + (player != null ? "OK" : "NULL"));
                    }

                    if (this.virtualView instanceof GUIVirtualView) {
                        GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                        guiVirtualView.updateController(controller);
                        controller.virtualView = guiVirtualView;
                    }

                    if (game != null) {
                        game.removePropertyChangeListener(this);
                        controller.game.addPropertyChangeListener(controller);
                    }

                    controller.initializeDrawCard();
                    controller.updateBoardPawns();

                    transitionWithType(root, "Galaxy Trucker - Draw Cards", "gentle");

                } catch (IOException e) {
                    displayError("Error loading Draw Card screen: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    public void initializeDrawCard() {
        try {
            displayMessage("Initializing DrawCard view...");

            if (currentSnapshot == null) {
                displayError("Cannot initialize DrawCard: snapshot is null");
                return;
            }

            if (currentSnapshot.getPlayerShip() != null) {
                currentShipGrid = currentSnapshot.getPlayerShip().getShipGrid();
                displayDrawCardPlayerShip();
            } else {
                displayError("No player ship data in snapshot");
            }
            if (currentSnapshot.getOtherPlayersShips() != null) {
                displayDrawCardOpponentShips(currentSnapshot.getOtherPlayersShips());
            } else {
                displayError("No opponent ships data in snapshot");
            }
            startDrawCardAutoRefresh();
            displayMessage("DrawCard initialization completed successfully");
            updateBoardPawns();
        } catch (Exception e) {
            displayError("Error initializing DrawCard: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayDrawCardPlayerShip() {
        VBox container = new VBox(5);
        container.setAlignment(Pos.CENTER);
        Label nameLabel = new Label(currentNickname != null ? currentNickname : "You");
        nameLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");
        StackPane shipPane = new StackPane();
        double size = 300;
        shipPane.setPrefSize(size, size);
        shipPane.setMinSize(size, size);
        shipPane.setMaxSize(size, size);
        ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/images/cardboard-1.jpg")));
        bg.setFitWidth(size);
        bg.setFitHeight(size);
        bg.setPreserveRatio(false);
        GridPane grid = new GridPane();
        int gameLevel = 1;
        if (currentSnapshot != null && currentSnapshot.getLevel() != 0) {
            gameLevel = currentSnapshot.getLevel();
        }
        if (currentShipGrid != null) {
            for (int gameRow = 5; gameRow <= 9; gameRow++) {
                for (int gameCol = 4; gameCol <= 10; gameCol++) {
                    boolean valid = (gameLevel == 2) ? isValidShipPosition2(gameRow, gameCol) : isValidShipPosition(gameRow, gameCol);
                    if (valid) {
                        StackPane cell = createShipCell(gameRow, gameCol);
                        cell.setPrefSize(40, 40);
                        cell.setMinSize(40, 40);
                        cell.setMaxSize(40, 40);
                        ComponentData comp = null;
                        if (gameRow < currentShipGrid.length && gameCol < currentShipGrid[gameRow].length) {
                            comp = currentShipGrid[gameRow][gameCol];
                        }
                        int rotationDegrees = 0;
                        if (comp != null) {
                            Integer storedRotation = componentRotations.get(comp.getId());
                            if (storedRotation != null) {
                                rotationDegrees = storedRotation * 90;
                            }
                        }
                        ImageView img = null;
                        if (comp != null) {
                            if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                                img = ComponentImageManager.getImageForComponent(comp, 36, 36, rotationDegrees, getSelectedColor());
                            } else {
                                img = ComponentImageManager.getImageForComponent(comp, 36, 36, rotationDegrees);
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
            }
        }
        grid.setHgap(0);
        grid.setVgap(0);
        grid.setPadding(Insets.EMPTY);
        grid.setAlignment(Pos.CENTER);
        grid.setMouseTransparent(true);
        shipPane.getChildren().addAll(bg, grid);
        container.getChildren().addAll(nameLabel, shipPane);
        if (drawCardPlayerShipGrid != null && drawCardPlayerShipGrid.getParent() instanceof VBox parent) {
            parent.getChildren().clear();
            parent.getChildren().add(container);
        }
    }

    private void displayDrawCardOpponentShips(Map<String, PlayerShipData> opponentShips) {
        HBox container = (drawCardOpponentShipsContainer != null) ? drawCardOpponentShipsContainer : opponentShipsContainer;
        if (container == null || opponentShips == null) {
            return;
        }
        Platform.runLater(() -> {
            container.getChildren().clear();
            int gameLevel = 1;
            if (currentSnapshot != null && currentSnapshot.getLevel() != 0) {
                gameLevel = currentSnapshot.getLevel();
            }
            for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
                String playerName = entry.getKey();
                PlayerShipData shipData = entry.getValue();
                VBox shipContainer = new VBox(5);
                shipContainer.setAlignment(Pos.CENTER);
                Label nameLabel = new Label(playerName);
                nameLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: white; -fx-font-weight: bold;");
                if (shipData != null) {
                    StackPane shipPane = new StackPane();
                    double size = 300;
                    shipPane.setPrefSize(size, size);
                    shipPane.setMinSize(size, size);
                    shipPane.setMaxSize(size, size);
                    ImageView bg = new ImageView(new Image(getClass().getResourceAsStream("/images/cardboard-1.jpg")));
                    bg.setFitWidth(size);
                    bg.setFitHeight(size);
                    bg.setPreserveRatio(false);
                    GridPane grid = new GridPane();
                    for (int gameRow = 5; gameRow <= 9; gameRow++) {
                        for (int gameCol = 4; gameCol <= 10; gameCol++) {
                            boolean valid = (gameLevel == 2) ? isValidShipPosition2(gameRow, gameCol) : isValidShipPosition(gameRow, gameCol);
                            if (valid) {
                                StackPane cell = createShipCell(gameRow, gameCol);
                                cell.setPrefSize(40, 40);
                                cell.setMinSize(40, 40);
                                cell.setMaxSize(40, 40);
                                ComponentData[][] displayGrid = shipData.getShipGrid();
                                ComponentData comp = null;
                                if (gameRow < displayGrid.length && gameCol < displayGrid[gameRow].length) {
                                    comp = displayGrid[gameRow][gameCol];
                                }
                                int rotationDegrees = 0;
                                if (comp != null) {
                                    Integer storedRotation = componentRotations.get(comp.getId());
                                    if (storedRotation != null) {
                                        rotationDegrees = storedRotation * 90;
                                    }
                                }
                                ImageView img = null;
                                if (comp != null) {
                                    if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                                        img = ComponentImageManager.getImageForComponent(comp, 36, 36, rotationDegrees, shipData.getPlayerColor());
                                    } else {
                                        img = ComponentImageManager.getImageForComponent(comp, 36, 36, rotationDegrees);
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
                    }
                    grid.setHgap(0);
                    grid.setVgap(0);
                    grid.setPadding(Insets.EMPTY);
                    grid.setAlignment(Pos.CENTER);
                    grid.setMouseTransparent(true);
                    shipPane.getChildren().addAll(bg, grid);
                    shipContainer.getChildren().addAll(nameLabel, shipPane);
                } else {
                    shipContainer.getChildren().add(nameLabel);
                }
                container.getChildren().add(shipContainer);
            }
        });
    }

    private Timer drawCardRefreshTimer;

    private void startDrawCardAutoRefresh() {
        if (drawCardRefreshTimer != null) {
            drawCardRefreshTimer.cancel();
        }

        drawCardRefreshTimer = new Timer(true);
        drawCardRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                refreshDrawCardState();
            }
        }, 5000, 10000);
    }

    private void refreshDrawCardState() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            if (snapshot != null) {
                boolean needsUpdate = false;

                if (currentSnapshot == null || snapshot.getTimestamp() != currentSnapshot.getTimestamp()) {
                    needsUpdate = true;
                }

                if (needsUpdate) {
                    Platform.runLater(() -> {
                        currentSnapshot = snapshot;

                        if (snapshot.getOtherPlayersShips() != null && drawCardOpponentShipsContainer != null) {
                            displayDrawCardOpponentShips(snapshot.getOtherPlayersShips());
                        }
                        updateBoardPawns();
                    });
                } else {
                }
            }
        } catch (Exception e) {
            System.err.println("Error refreshing DrawCard state: " + e.getMessage());
        }
    }

    @FXML
    private void handleDrawCardDeckClick() {
        try {
            if (serverStub == null) {
                displayError("Server connection is missing! Cannot draw card.");
                return;
            }

            if (currentGameName == null || currentNickname == null) {
                displayError("Game context is missing! Cannot draw card.");
                return;
            }

            displayMessage("Drawing card for player: " + currentNickname);

            serverStub.createNewRequest(currentGameName, new DrawCardRequest(currentNickname));
        } catch (Exception e) {
            displayError("Error drawing card: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Game fetchGameFromServer(String gameName) {
        if (serverStub != null && gameName != null && currentNickname != null) {
            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(gameName, currentNickname);
                if (snapshot != null) {
                    Game mockGame = new Game();
                    return mockGame;
                }
            } catch (Exception e) {
                System.err.println("fetchGameFromServer exception: " + e.getMessage());
            }
        }
        return null;
    }

    private Player fetchPlayerFromServer(String gameName, String nickname) {
        if (serverStub != null && gameName != null && nickname != null) {
            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(gameName, nickname);
                String playerNick = (snapshot != null && snapshot.getPlayerNickname() != null)
                        ? snapshot.getPlayerNickname()
                        : nickname;
                if (playerNick != null) {
                    return new Player(playerNick, java.awt.Color.YELLOW, 1);
                }
            } catch (Exception e) {
                System.err.println("fetchPlayerFromServer exception: " + e.getMessage());
            }
        }
        return new Player(nickname, java.awt.Color.YELLOW, 1);
    }

    private enum SmugglersPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    private SmugglersPhase smugglersPhase = SmugglersPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final List<Point> selectedBatteries = new ArrayList<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    private boolean isSmugglersCard(GameStateSnapshot snapshot) {
        return snapshot != null && snapshot.getSmugglersCard() != null;
    }

    private void updateSmugglersCardView() {
        String state = (game != null && game.getCurrState() != null) ? game.getCurrState().stateToString() : "";
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        String stateLower = state.toLowerCase();
        if (stateLower.contains("Choose to Attack Smugglers") && stateLower.contains("attack")) {
            smugglersPhase = SmugglersPhase.CHOOSE_ATTACK;
            declareCannonButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to fight the Smugglers or pass.");
        } else if (stateLower.contains("declare") && stateLower.contains("cannon")) {
            smugglersPhase = SmugglersPhase.DECLARE_CANNON;
            declareCannonButton.setDisable(false);
            chooseBatteryButton.setDisable(false);
            quitButton.setDisable(false);
            cannonSelectionMode = true;
            setMessage("Select cannons to use. For double cannons, select a battery.");
        } else if (stateLower.contains("defeat")) {
            smugglersPhase = SmugglersPhase.DEFEAT;
            removeCargoButton.setDisable(false);
            removeBatteryButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Remove cargo or batteries as penalty.");
        } else if (stateLower.contains("victory")) {
            smugglersPhase = SmugglersPhase.VICTORY;
            addCargoButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Add cargo from Smugglers as reward.");
        } else {
            smugglersPhase = SmugglersPhase.NONE;
            setMessage("");
        }
        displayPlayerShip();
        displayOpponentShips();
    }

    private void displayPlayerShip() {
        if (playerShipGrid == null || currentShipGrid == null) return;
        playerShipGrid.getChildren().clear();
        for (int row = 0; row < currentShipGrid.length; row++) {
            for (int col = 0; col < currentShipGrid[row].length; col++) {
                final int rowFinal = row;
                final int colFinal = col;
                ComponentData comp = currentShipGrid[row][col];
                StackPane cell = new StackPane();
                cell.setPrefSize(36, 36);
                if (comp != null) {
                    javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 36, 36);
                    if (node != null) cell.getChildren().add(node);
                    if ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType())) {
                        Point p = new Point(rowFinal, colFinal);
                        if (selectedCannons.contains(p)) {
                            cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3;");
                        } else {
                            selectedCannons.add(p);
                            cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3;");
                            if ("DoubleCannon".equals(comp.getType())) {
                                batterySelectionMode = true;
                                setMessage("Select a battery for the double cannon at (" + rowFinal + "," + colFinal + ")");
                                enableBatterySelection(rowFinal, colFinal);
                                return;
                            }
                        }
                        displayPlayerShip();
                    }
                }
                playerShipGrid.add(cell, col, row);
            }
        }
    }

    private void enableBatterySelection(int cannonRow, int cannonCol) {
        for (int row = 0; row < currentShipGrid.length; row++) {
            for (int col = 0; col < currentShipGrid[row].length; col++) {
                final int rowFinal = row;
                final int colFinal = col;
                ComponentData comp = currentShipGrid[row][col];
                if (comp != null && "BatteryComponent".equals(comp.getType())) {
                    for (javafx.scene.Node node : playerShipGrid.getChildren()) {
                        Integer gridCol = GridPane.getColumnIndex(node);
                        Integer gridRow = GridPane.getRowIndex(node);
                        if (gridCol != null && gridRow != null && gridCol == colFinal && gridRow == rowFinal) {
                            node.setStyle("-fx-border-color: #00ffff; -fx-border-width: 2;");
                            node.setOnMouseClicked(e -> {
                                selectedBatteries.add(new Point(rowFinal, colFinal));
                                setMessage("Battery selected for double cannon at (" + cannonRow + "," + cannonCol + ")");
                                batterySelectionMode = false;
                                displayPlayerShip();
                            });
                        }
                    }
                }
            }
        }
    }

    public void updateBoardPawns() {
        if (pawn1 == null || pawn2 == null || pawn3 == null || pawn4 == null) {
            return;
        }

        java.util.List<org.example.Player> ranking = new java.util.ArrayList<>();

        if (game != null && game.getRanking() != null && !game.getRanking().isEmpty()) {
            for (var pair : game.getRanking()) {
                ranking.add(pair.getKey());
            }
        }
        else if (currentSnapshot.getAllPlayersData() != null && !currentSnapshot.getAllPlayersData().isEmpty()) {
            var allPlayers = new java.util.ArrayList<>(currentSnapshot.getAllPlayersData().values());
            allPlayers.sort(java.util.Comparator.comparingInt(org.example.Network.DTO.PlayerShipData::getPosition));
            for (var ship : allPlayers) {
                ranking.add(new org.example.Player(ship.getPlayerNickname(), mapColorStringToAwt(ship.getPlayerColor()), 1));
            }
        }

        ImageView[] pawns = {pawn1, pawn2, pawn3, pawn4};
        for (int i = 0; i < pawns.length; i++) {
            if (pawns[i] != null) {
                pawns[i].setVisible(false);
            }
        }
        for (int i = 0; i < ranking.size() && i < pawns.length; i++) {
            org.example.Player p = ranking.get(i);
            String color = mapAwtColorToString(p.getColor());
            String imgPath = "/images/" + color + ".png";
            try {
                java.io.InputStream is = getClass().getResourceAsStream(imgPath);
                if (is == null) {
                    pawns[i].setVisible(false);
                    continue;
                }
                Image pawnImg = new Image(is);
                pawns[i].setImage(pawnImg);
                pawns[i].setVisible(true);
            } catch (Exception e) {
                pawns[i].setVisible(false);
            }
        }
    }

    private String mapAwtColorToString(java.awt.Color color) {
        if (color == null) return "red";
        if (color.equals(java.awt.Color.RED)) return "red";
        if (color.equals(java.awt.Color.YELLOW)) return "yellow";
        if (color.equals(java.awt.Color.GREEN)) return "green";
        if (color.equals(java.awt.Color.BLUE)) return "blue";
        return "red";
    }

    private Color mapColorStringToAwt(String color) {
        if (color == null) return java.awt.Color.RED;
        switch (color.toLowerCase()) {
            case "red": return java.awt.Color.RED;
            case "yellow": return java.awt.Color.YELLOW;
            case "green": return java.awt.Color.GREEN;
            case "blue": return java.awt.Color.BLUE;
            default: return java.awt.Color.RED;
        }
    }

    private boolean isValidShipPosition2(int row, int col) {
        switch (row) {
            case 5:
                return col == 6 || col == 8;
            case 6:
                return col >= 5 && col <= 9;
            case 7:
            case 8:
                return col >= 4 && col <= 10;
            case 9:
                return col == 4 || col == 5 || col == 6 || col == 8 || col == 9 || col == 10;
            default:
                return false;
        }
    }

    private void startTimerUpdates() {
        if (timerUpdateTimer != null) {
            timerUpdateTimer.cancel();
        }
        timerUpdateTimer = new Timer(true);
        timerUpdateTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> updateTimerDisplay());
            }
        }, 0, 1000);
    }

    private void stopTimerUpdates() {
        if (timerUpdateTimer != null) {
            timerUpdateTimer.cancel();
            timerUpdateTimer = null;
        }
    }

    private void updateTimerDisplay() {
        if (timerLabel == null || currentSnapshot == null || currentSnapshot.getShipBuildingStateSnapshot() == null) {
            return;
        }

        ShipBuildingStateSnapshot shipBuildingSnapshot = currentSnapshot.getShipBuildingStateSnapshot();
        long remainingSeconds = calculateRemainingTime(shipBuildingSnapshot);
        String timerLabelText = getActiveTimerLabel(shipBuildingSnapshot);

        if (remainingSeconds > 0) {
            this.timerLabel.setText(timerLabelText + " " + remainingSeconds + "s");
            this.timerLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: white; -fx-font-weight: bold;");
        } else {
            this.timerLabel.setText(timerLabelText + " TIME'S UP!");
            this.timerLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: red; -fx-font-weight: bold;");

            new Thread(() -> {
                try {
                    Thread.sleep(2000);
                    Platform.runLater(() -> refreshFullStateFromServer());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    private long calculateRemainingTime(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        if (currentSnapshot == null || currentSnapshot.getLevel() != 2 || shipBuildingSnapshot == null) {
            return 0;
        }
        if (shipBuildingSnapshot.isThirdTimerStarted() && shipBuildingSnapshot.getThirdTimerRemainingSeconds() > 0) {
            return shipBuildingSnapshot.getThirdTimerRemainingSeconds();
        } else if (shipBuildingSnapshot.getSecondTimerRemainingSeconds() > 0) {
            return shipBuildingSnapshot.getSecondTimerRemainingSeconds();
        } else if (shipBuildingSnapshot.getFirstTimerRemainingSeconds() > 0) {
            return shipBuildingSnapshot.getFirstTimerRemainingSeconds();
        }
        return 0;
    }

    private String getActiveTimerLabel(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        if (currentSnapshot == null || currentSnapshot.getLevel() != 2 || shipBuildingSnapshot == null) {
            return "⏳ Timer:";
        }
        if (shipBuildingSnapshot.isThirdTimerStarted() && shipBuildingSnapshot.getThirdTimerRemainingSeconds() > 0) {
            return "⏳ Third Timer:";
        } else if (shipBuildingSnapshot.getSecondTimerRemainingSeconds() > 0) {
            return "⏳ Second Timer:";
        } else {
            return "⏳ First Timer:";
        }
    }

    private void showRankingButtons() {
        if (rankingButtonsVisible) {
            return;
        }

        Platform.runLater(() -> {
            if (rankingButtonsContainer == null) {
                rankingButtonsContainer = new HBox(10);
                rankingButtonsContainer.setAlignment(Pos.CENTER);
                rankingButtonsContainer.setStyle("-fx-padding: 10; -fx-background-color: rgba(0,0,0,0.7); -fx-background-radius: 5;");

                if (position1Button == null) {
                    position1Button = new Button("Position 1");
                    position1Button.setOnAction(e -> handlePositionSelection(1));
                    position1Button.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");
                    System.out.println("[CLIENT] Created position1Button");
                }
                if (position2Button == null) {
                    position2Button = new Button("Position 2");
                    position2Button.setOnAction(e -> handlePositionSelection(2));
                    position2Button.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");
                    System.out.println("[CLIENT] Created position2Button");
                }
                if (position3Button == null) {
                    position3Button = new Button("Position 3");
                    position3Button.setOnAction(e -> handlePositionSelection(3));
                    position3Button.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");
                    System.out.println("[CLIENT] Created position3Button");
                }
                if (position4Button == null) {
                    position4Button = new Button("Position 4");
                    position4Button.setOnAction(e -> handlePositionSelection(4));
                    position4Button.setStyle("-fx-font-size: 16px; -fx-padding: 10 20;");
                    System.out.println("[CLIENT] Created position4Button");
                }

                rankingButtonsContainer.getChildren().addAll(position1Button, position2Button, position3Button, position4Button);
                System.out.println("[CLIENT] Added all position buttons to container");
            }

            if (primaryStage != null && primaryStage.getScene() != null) {
                AnchorPane root = (AnchorPane) primaryStage.getScene().getRoot();
                if (!root.getChildren().contains(rankingButtonsContainer)) {
                    AnchorPane.setTopAnchor(rankingButtonsContainer, 200.0);
                    AnchorPane.setLeftAnchor(rankingButtonsContainer, 400.0);
                    AnchorPane.setRightAnchor(rankingButtonsContainer, 400.0);
                    root.getChildren().add(rankingButtonsContainer);
                    System.out.println("[CLIENT] Added ranking buttons container to scene");
                } else {
                    System.out.println("[CLIENT] Ranking buttons container already in scene");
                }
            } else {
                System.out.println("[CLIENT] ERROR: primaryStage or scene is null");
            }

            rankingButtonsVisible = true;
            displayMessage("Choose your position in the ranking (1-4)");
            System.out.println("[CLIENT] Ranking buttons should now be visible");
        });
    }

    private void hideRankingButtons() {
        if (!rankingButtonsVisible) {
            return;
        }

        Platform.runLater(() -> {
            if (rankingButtonsContainer != null && primaryStage != null && primaryStage.getScene() != null) {
                AnchorPane root = (AnchorPane) primaryStage.getScene().getRoot();
                root.getChildren().remove(rankingButtonsContainer);
            }
            rankingButtonsVisible = false;
        });
    }

    private void handlePositionSelection(int position) {
        System.out.println("[CLIENT] handlePositionSelection(" + position + ") called");
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot select position: missing server connection or player info");
            return;
        }

        if (hasSelectedPosition) {
            displayMessage("You have already selected a position. Please wait for other players.");
            return;
        }

        try {
            displayMessage("Selected position " + position + " in ranking");
            System.out.println("[CLIENT] About to call serverStub.finishShip(" + currentGameName + ", " + currentNickname + ", " + position + ")");
            serverStub.finishShip(currentGameName, currentNickname, position);
            System.out.println("[CLIENT] serverStub.finishShip() call completed");
            hasSelectedPosition = true;

            if (serverStub != null && currentGameName != null && currentNickname != null) {
                serverStub.createNewRequest(currentGameName,
                    new org.example.Network.RequestHandlers.ReadyRequest(currentNickname));
            }

            hideRankingButtons();

            if (finishShipButton != null) finishShipButton.setDisable(true);
            if (bookComponentButton != null) bookComponentButton.setDisable(true);
            if (leaveComponentButton != null) leaveComponentButton.setDisable(true);
            if (removeButton != null) removeButton.setDisable(true);
            if (addAstronautButton != null) addAstronautButton.setDisable(true);
            if (removeAstronautButton != null) removeAstronautButton.setDisable(true);
            if (position1Button != null) position1Button.setDisable(true);
            if (position2Button != null) position2Button.setDisable(true);
            if (position3Button != null) position3Button.setDisable(true);
            if (position4Button != null) position4Button.setDisable(true);
            userIsInteracting = true;

            Platform.runLater(this::showPopulateShip);

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> {
                        refreshFullStateFromServer();
                        checkIfAllPlayersSelectedPosition();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            System.out.println("[CLIENT] Error in handlePositionSelection: " + e.getMessage());
            displayError("Error selecting position: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void updateRankingButtonsAvailability() {
        if (currentSnapshot == null || currentSnapshot.getShipBuildingStateSnapshot() == null) {
            return;
        }

        ShipBuildingStateSnapshot shipBuildingSnapshot = currentSnapshot.getShipBuildingStateSnapshot();
        Map<String, Integer> readyPlayersPositions = shipBuildingSnapshot.getReadyPlayersPositions();

        if (readyPlayersPositions == null) {
            return;
        }

        Platform.runLater(() -> {
            if (position1Button != null) {
                position1Button.setDisable(readyPlayersPositions.containsValue(1));
            }
            if (position2Button != null) {
                position2Button.setDisable(readyPlayersPositions.containsValue(2));
            }
            if (position3Button != null) {
                position3Button.setDisable(readyPlayersPositions.containsValue(3));
            }
            if (position4Button != null) {
                position4Button.setDisable(readyPlayersPositions.containsValue(4));
            }
        });
    }

    private void checkIfAllPlayersSelectedPosition() {
        if (currentSnapshot == null || currentSnapshot.getShipBuildingStateSnapshot() == null) {
            return;
        }

        ShipBuildingStateSnapshot shipBuildingSnapshot = currentSnapshot.getShipBuildingStateSnapshot();
        Map<String, Integer> readyPlayersPositions = shipBuildingSnapshot.getReadyPlayersPositions();
        List<String> readyPlayers = currentSnapshot.getReadyPlayers();

        if (readyPlayersPositions == null || readyPlayers == null) {
            return;
        }

        boolean allPlayersSelected = readyPlayers.stream()
                .allMatch(player -> readyPlayersPositions.containsKey(player));

        if (allPlayersSelected && readyPlayers.size() > 0) {
            displayMessage("All players have selected their positions! Third timer starting...");

            new Thread(() -> {
                try {
                    Thread.sleep(1000);
                    Platform.runLater(() -> {
                        refreshFullStateFromServer();
                        updateTimerDisplay();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        }
    }

    @FXML
    private void handleFinishShip() {
        System.out.println("[CLIENT] handleFinishShip() called");
        System.out.println("[CLIENT] finishShipButton is null: " + (finishShipButton == null));
        System.out.println("[CLIENT] finishShipButton is disabled: " + (finishShipButton != null ? finishShipButton.isDisabled() : "N/A"));
        System.out.println("[CLIENT] finishShipButton is visible: " + (finishShipButton != null ? finishShipButton.isVisible() : "N/A"));

        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Not connected to server or missing game/player info");
            return;
        }

        if (inErrorCorrection) {
            displayError("You must fix your ship before you can finish. Remove or reposition incorrect components as indicated, then try again.");
            finishShipButton.setDisable(true);
            return;
        }

        if (componentInHand != null) {
            componentInHand = null;
            updateComponentInHandDisplay();
        }

        try {
            displayMessage("Choose your position in the ranking (1-4)");
            System.out.println("[CLIENT] About to show ranking buttons");
            showRankingButtons();

            finishShipButton.setDisable(true);

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> {
                        updateRankingButtonsAvailability();
                        refreshFullStateFromServer();
                    });
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            displayError("Failed to show ranking selection: " + e.getMessage());
            finishShipButton.setDisable(false);
        }
    }

    public void showPopulateShip() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    currentScreen = "populateship";

                    stopShipBuildingAutoRefresh();
                    startPopulateShipAutoRefresh();

                    if (serverStub != null && currentGameName != null && currentNickname != null) {
                        try {
                            currentSnapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                        } catch (Exception e) {
                            displayError("Error fetching latest snapshot for PopulateShip: " + e.getMessage());
                        }
                    }

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/PopulateShip.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();

                    controller.setPrimaryStage(primaryStage);
                    controller.currentScreen = "populateship";

                    controller.currentSnapshot = this.currentSnapshot;
                    controller.currentShipGrid = this.currentShipGrid;
                    controller.currentGameName = this.currentGameName;
                    controller.currentNickname = this.currentNickname;
                    controller.serverStub = this.serverStub;
                    controller.serverIp = this.serverIp;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.selectedColorCache = this.selectedColorCache;
                    controller.game = this.game;
                    controller.player = this.player;

                    if (game != null && player != null) {
                        controller.setGameContext(game, player);
                        displayMessage("Game context transferred successfully to PopulateShip controller");
                    } else {
                        displayError("Cannot transfer game context: game or player is null in current controller");
                        displayMessage("Game: " + (game != null ? "OK" : "NULL"));
                        displayMessage("Player: " + (player != null ? "OK" : "NULL"));
                    }

                    if (this.virtualView instanceof GUIVirtualView) {
                        GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                        guiVirtualView.updateController(controller);
                        controller.virtualView = guiVirtualView;
                    }

                    if (game != null) {
                        game.removePropertyChangeListener(this);
                        controller.game.addPropertyChangeListener(controller);
                    }

                    controller.initializePopulateShip();

                    transitionWithType(root, "Galaxy Trucker - Populate Ship", "gentle");

                } catch (IOException e) {
                    displayError("Error loading Populate Ship screen: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    public void initializePopulateShip() {
        try {
            displayMessage("Initializing PopulateShip view...");

            if (currentSnapshot == null) {
                displayError("Cannot initialize PopulateShip: snapshot is null");
                return;
            }

            if (currentSnapshot.getPlayerShip() != null) {
                currentShipGrid = currentSnapshot.getPlayerShip().getShipGrid();
                displayPopulateShipGrid();
            } else {
                displayError("No player ship data in snapshot");
            }

            if (currentSnapshot.getPopulateShipStateSnapshot() != null) {
                displayRecentChanges();
                displayPlayerStatus();
            }

            displayMessage("PopulateShip initialization completed successfully");
        } catch (Exception e) {
            displayError("Error initializing PopulateShip: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayPopulateShipGrid() {
        if (populateShipGridPane == null || currentShipGrid == null) {
            return;
        }

        populateShipGridPane.getChildren().clear();

        int gameLevel = 1;
        if (currentSnapshot != null && currentSnapshot.getLevel() != 0) {
            gameLevel = currentSnapshot.getLevel();
        }

        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                boolean valid = (gameLevel == 2) ? isValidShipPosition2(gameRow, gameCol) : isValidShipPosition(gameRow, gameCol);
                if (valid) {
                    ComponentData component = null;
                    if (gameRow < currentShipGrid.length && gameCol < currentShipGrid[gameRow].length) {
                        component = currentShipGrid[gameRow][gameCol];
                    }

                    StackPane cell = createPopulateShipCell(gameRow, gameCol, component);
                    int gridCol = gameCol - 4;
                    int gridRow = gameRow - 5;
                    populateShipGridPane.add(cell, gridCol, gridRow);
                }
            }
        }

        if (selectedCabinPosition != null) {
            updateCabinSelectionVisual();
        }
    }

    private StackPane createPopulateShipCell(int row, int col, ComponentData component) {
        StackPane cell = new StackPane();
        cell.setPrefSize(50, 50);
        cell.setStyle("-fx-border-color: white; -fx-border-width: 1; -fx-background-color: #00000033;");

        if (component != null) {
            javafx.scene.Node componentNode = ComponentImageManager.getImageForComponent(component, 40, 40);
            if (componentNode != null) {
                cell.getChildren().add(componentNode);
            }

            cell.setOnMouseClicked(e -> handleCabinClick(row, col, component));

            if (component.getType().equals("Cabine")) {
                Tooltip.install(cell, new Tooltip("Cabin - Click to select for astronaut operations"));
            }
        } else {
            cell.setStyle("-fx-border-color: gray; -fx-border-width: 1; -fx-background-color: #00000011;");
        }

        return cell;
    }

    private void handleCabinClick(int row, int col, ComponentData component) {
        if (component != null && component.getType().equals("Cabine")) {
            selectedCabinPosition = new Point(row, col);
            displayMessage("Cabin selected at (" + row + "," + col + "). Use Add/Remove Astronaut buttons.");

            updateCabinSelectionVisual();
        } else {
            displayMessage("This is not a cabin. Please click on a cabin to select it.");
        }
    }

    private void updateCabinSelectionVisual() {
        if (populateShipGridPane == null || selectedCabinPosition == null) {
            return;
        }

        for (javafx.scene.Node node : populateShipGridPane.getChildren()) {
            if (node instanceof StackPane) {
                StackPane cell = (StackPane) node;
                Integer gridRow = GridPane.getRowIndex(node);
                Integer gridCol = GridPane.getColumnIndex(node);

                if (gridRow != null && gridCol != null) {
                    cell.setStyle("-fx-border-color: white; -fx-border-width: 1; -fx-background-color: #00000033;");
                }
            }
        }

        for (javafx.scene.Node node : populateShipGridPane.getChildren()) {
            if (node instanceof StackPane) {
                StackPane cell = (StackPane) node;
                Integer gridRow = GridPane.getRowIndex(node);
                Integer gridCol = GridPane.getColumnIndex(node);

                if (gridRow != null && gridCol != null &&
                        gridRow == selectedCabinPosition.x && gridCol == selectedCabinPosition.y) {
                    cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3; -fx-background-color: #ffff0033;");
                    break;
                }
            }
        }
    }

    private void displayRecentChanges() {
        if (recentChangesArea == null || currentSnapshot.getPopulateShipStateSnapshot() == null) {
            return;
        }

        PopulateShipStateSnapshot populateSnapshot = currentSnapshot.getPopulateShipStateSnapshot();
        List<String> recentChanges = populateSnapshot.getRecentCabinChanges();

        if (recentChanges != null && !recentChanges.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (String change : recentChanges) {
                sb.append(change).append("\n");
            }
            recentChangesArea.setText(sb.toString());
        } else {
            recentChangesArea.setText("No recent changes");
        }
    }

    private void displayPlayerStatus() {
        if (playerStatusContainer == null || currentSnapshot.getPopulateShipStateSnapshot() == null) {
            return;
        }

        playerStatusContainer.getChildren().clear();
        PopulateShipStateSnapshot populateSnapshot = currentSnapshot.getPopulateShipStateSnapshot();
        List<String> readyPlayers = populateSnapshot.getPlayersReady();

        if (readyPlayers != null) {
            for (String playerName : readyPlayers) {
                Label statusLabel = new Label(playerName + " - Ready");
                statusLabel.setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                playerStatusContainer.getChildren().add(statusLabel);
            }
        }
    }

    @FXML
    private void handleAddAstronaut(ActionEvent event) {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot add astronaut: missing server connection or player info");
            return;
        }

        if (selectedCabinPosition == null) {
            displayError("Please select a cabin first by clicking on it");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName,
                    new org.example.Network.RequestHandlers.AddAstronautRequest(
                            currentNickname, selectedCabinPosition.x, selectedCabinPosition.y));
            displayMessage("Add astronaut request sent for cabin at (" +
                    selectedCabinPosition.x + "," + selectedCabinPosition.y + ")");

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> refreshPopulateShipState());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            displayError("Error adding astronaut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRemoveAstronaut(ActionEvent event) {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot remove astronaut: missing server connection or player info");
            return;
        }

        if (selectedCabinPosition == null) {
            displayError("Please select a cabin first by clicking on it");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName,
                    new org.example.Network.RequestHandlers.RemoveAstronautRequest(
                            currentNickname, selectedCabinPosition.x, selectedCabinPosition.y));
            displayMessage("Remove astronaut request sent for cabin at (" +
                    selectedCabinPosition.x + "," + selectedCabinPosition.y + ")");

            new Thread(() -> {
                try {
                    Thread.sleep(500);
                    Platform.runLater(() -> refreshPopulateShipState());
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();

        } catch (Exception e) {
            displayError("Error removing astronaut: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleQuit(ActionEvent event) {
        showMainMenu();
    }

    private void refreshPopulateShipState() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            if (snapshot != null) {
                Platform.runLater(() -> {
                    currentSnapshot = snapshot;
                    if (currentSnapshot.getPlayerShip() != null) {
                        currentShipGrid = currentSnapshot.getPlayerShip().getShipGrid();
                        displayPopulateShipGrid();
                    }
                    if (currentSnapshot.getPopulateShipStateSnapshot() != null) {
                        displayRecentChanges();
                        displayPlayerStatus();
                    }
                });
            }
        } catch (Exception e) {
            displayError("Error refreshing PopulateShip state: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void startPopulateShipAutoRefresh() {
        if (populateShipRefreshTimer != null) {
            populateShipRefreshTimer.cancel();
        }
        populateShipRefreshTimer = new Timer(true);
        populateShipRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                if (!userIsInteracting) {
                    refreshPopulateShipState();
                }
            }
        }, 2000, 3500);
    }
}