package org.example.View.GUI;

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
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.LeaveDeckRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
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
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class GUIController implements ViewController, PropertyChangeListener {
    @FXML private TextField serverIpField;
    @FXML private TextArea messageArea;

    @FXML public TextField gameNameField;
    @FXML public TextField nicknameField;
    @FXML public ToggleButton level1Button, level2Button;
    @FXML public ToggleButton players2Button, players3Button, players4Button;
    @FXML public ToggleButton redButton, blueButton, greenButton, yellowButton;

    @FXML public ComboBox<String> gameComboBox;

    @FXML private Label gameNameLabel, playerCountLabel;
    @FXML private ListView<String> playersListView;
    @FXML private GridPane gridPane;
    // Aggiungi questi campi dopo le dichiarazioni esistenti
    @FXML private GridPane shipGridPane;
    @FXML private ImageView shipBackgroundImage;

    // Per gestire il drag & drop
    private ComponentData draggedComponent = null;
    private int draggedComponentIndex = -1;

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
    private long lastUserInteractionTime = 0;
    private static final long USER_INTERACTION_COOLDOWN = 3000;

    private static String tempColorCache = null;
    private static String tempGameName = null;
    private static String tempNickname = null;

    // Aggiungi questi campi dopo le dichiarazioni esistenti
    @FXML private StackPane componentInHandPane;
    private ComponentData componentInHand = null;
    private List<ComponentData> allComponents = new ArrayList<>();
    private List<ComponentData> uncoveredComponents;
    private GameStateSnapshot currentSnapshot;
    private boolean isShipBuildingInitialized = false;
    private Timer shipBuildingRefreshTimer;
    private GridPane uncoveredComponentsGrid; // Per i componenti uncovered separati dalla nave
    public static String SELECTED_COLOR_CACHE = null;
    private String selectedColorCache = null;

    Timer autoRefreshTimer;

    @FXML private Button leaveComponentButton;

    private ComponentData[][] currentShipGrid = null;

    @FXML private HBox opponentShipsContainer;

    @FXML private HBox cardDecksContainer;

    // NEW FIELDS FOR TILE GRID LOGIC
    private List<ComponentData> allComponentsStack; // The initial covered tile stack
    private ComponentData selectedComponent = null; // Currently selected component from tile grid
    private int selectedComponentIndex = -1; // Index of selected component in the stack
    private boolean hasComponentInHand = false; // Whether player has taken a component but not placed it

    @FXML private Label lobbyStatusLabel;
    private String gameName;
    private int requiredPlayers;
    @FXML private Button startGameButton;

    // Fields for pending component rotation
    private ComponentData pendingComponent = null;
    private int pendingRow = -1;
    private int pendingCol = -1;
    private int pendingRotationCount = 0;

    // Local storage for component rotations (component ID -> rotation count)
    private final Map<Integer, Integer> componentRotations = new HashMap<>();

    @FXML private Button bookComponentButton;
    @FXML private HBox bookedComponentsContainer;
    @FXML private StackPane bookedComponentPane1;
    @FXML private StackPane bookedComponentPane2;

    @FXML
    private void handleTestConnection() {
        String serverIp = getServerIpFromField();

        testConnectionButton.setDisable(true);
        connectionProgressIndicator.setVisible(true);
        updateConnectionStatus("TESTING", "Testing connection...", "#ffaa00");
        clearErrorMessages();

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

        if (e instanceof java.net.ConnectException) {
            displayMessage("Suggestion: Check if the server is running and accessible");
        } else if (e instanceof java.rmi.NotBoundException) {
            displayMessage("Suggestion: Server may not have the GameServer service running");
        } else if (e instanceof java.net.UnknownHostException) {
            displayMessage("Suggestion: Check the IP address format");
        }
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

                    // Use smooth transition instead of jarring scene change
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

                    // Trasferisci lo stato della connessione
                    controller.connectedServerStub = this.connectedServerStub;
                    controller.serverStub = this.connectedServerStub;
                    controller.isServerConnected = this.isServerConnected;
                    controller.serverIp = this.serverIp;

                    // Aggiorna le informazioni del server
                    if (controller.connectedServerStub != null) {
                        try {
                            Set<String> activeGames = controller.connectedServerStub.getActiveGames();
                            controller.updateServerInfo(controller.serverIp, activeGames.size());
                        } catch (Exception e) {
                            controller.displayError("Error updating server info: " + e.getMessage());
                        }
                    }

                    // Use smooth transition instead of jarring scene change
                    GUIView.transitionToScene(root, "Galaxy Trucker - Game Mode");
                } catch (IOException e) {
                    displayError("Error loading mode selection screen: " + e.getMessage());
                }
            });
        }
    }
    // ESKERE

    @FXML
    public void initialize() {
        try {
            setupToggleButtonGroups();
            setupGameComboBoxListener();

            // Inizializza gli stati di connessione se siamo nella schermata principale
            if (connectionStatusLabel != null) {
                connectionStatusLabel.setVisible(false); // Nascondi il label di stato inizialmente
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

            uncoveredComponents = new ArrayList<>(); // Initialize the list

        } catch (Exception e) {
            displayError("Failed to initialize GUI: " + e.getMessage());
        }
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

    public Stage getPrimaryStage() {
        return this.primaryStage;
    }

    private void setupToggleButtonGroups() {
        if (level1Button != null) {
            level1Button.setOnAction(e -> {
                level2Button.setSelected(false);
            });
        }
        if (level2Button != null) {
            level2Button.setOnAction(e -> {
                level1Button.setSelected(false);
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

    public void showMainMenu() {
        stopAutoRefresh();

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    // Use slide transition for returning to main menu (more elegant)
                    transitionWithType(root, "Galaxy Trucker - Main Menu", "slide_right");
                } catch (IOException e) {
                    displayError("Error loading main menu: " + e.getMessage());
                }
            });
        }
    }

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

                    // Use slide transition for going to create game (forward navigation)
                    transitionWithType(root, "Galaxy Trucker", "slide_left");
                } catch (IOException e) {
                    displayError("Error creating the game" + e.getMessage());

                }
            });
        }
    }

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

                    // Use slide transition for going to join game (forward navigation)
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

    private void setupGameComboBoxListener() {
        if (gameComboBox != null) {
            gameComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null && !newValue.equals(oldValue)) {
                    refreshAvailableColors();
                }
            });
        }
    }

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

                    if (this.virtualView instanceof GUIVirtualView) {
                        GUIVirtualView guiVirtualView = (GUIVirtualView) this.virtualView;
                        guiVirtualView.updateController(controller);
                        controller.virtualView = guiVirtualView;
                    } else {
                        controller.virtualView = this.virtualView;
                    }

                    // Use slide transition for going to waiting room (forward navigation)
                    transitionWithType(root, "Galaxy Trucker - Waiting Room", "slide_up");

                    controller.updateWaitingRoomInfo();

                } catch (IOException e) {
                    displayError("Error loading waiting room: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }

    @FXML
    private void handleBackToMain() {
        stopAutoRefresh();
        showMainMenu();
    }

    @FXML
    private void handleCreateGame() {
        this.serverStub = this.connectedServerStub;
        showCreateGame();
    }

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

    @FXML
    private void handleConfirmCreate() {
        if (!validateCreateGameFields()) {
            return;
        }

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

                // RICREARE IL CLIENT SE NON ESISTE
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

            // CONFIGURA I PARAMETRI INIZIALI
            try {
                rmiClient.setInitialGameName(gameName);
                rmiClient.setInitialNickname(nickname);
                rmiClient.setInitialLevel(level);
                rmiClient.setInitialPlayersNumber(players);

                displayMessage("Starting client connection...");

                // AVVIA LA CONNESSIONE IN BACKGROUND
                Thread clientThread = new Thread(() -> {
                    try {
                        // IMPORTANTE: Questo chiamerà connect() sul server!
                        rmiClient.run();
                    } catch (Exception e) {
                        e.printStackTrace();
                        Platform.runLater(() -> displayError("Client connection error: " + e.getMessage()));
                    }
                });
                clientThread.setDaemon(true);
                clientThread.start();

                // VAI ALLA WAITING ROOM DOPO UN DELAY
                Platform.runLater(() -> {
                    new Thread(() -> {
                        try {
                            Thread.sleep(2000); // Aspetta la connessione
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

        } catch (Exception e) {
            displayError("Error creating game: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // Aggiungi questo metodo helper se non esiste:
    private Registry getRegistry() throws Exception {
        String serverHost = getServerIp();
        if (serverHost == null || serverHost.trim().isEmpty()) {
            serverHost = "localhost";
        }
        return LocateRegistry.getRegistry(serverHost, 1099);
    }

    @FXML
    private void handleConfirmJoin() {
        if (!validateJoinGameFields()) {
            return;
        }

        try {
            // Ottieni il nome del gioco dalla ComboBox
            String gameName = gameComboBox.getValue().trim();
            String nickname = nicknameField.getText().trim();
            String color = getSelectedColor();

            // Cache dei valori
            SELECTED_COLOR_CACHE = color;
            setSelectedColor(color);
            currentGameName = gameName;
            currentNickname = nickname;
            setCurrentGameName(gameName);
            setCurrentNickname(nickname);

            displayMessage("Joining game: " + gameName + " as " + nickname + " (" + color + ")");

            // STESSA LOGICA DEL CREATE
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
                // NON impostare level e players per join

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

        } catch (Exception e) {
            displayError("Error joining game: " + e.getMessage());
            e.printStackTrace();
        }
    }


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

    private int getSelectedLevel() {
        if (level1Button.isSelected())
            return 1;
        else
            return 2;
    }

    private int getSelectedPlayers() {
        if (players2Button.isSelected())
            return 2;
        else if (players3Button.isSelected())
            return 3;
        else return 4;
    }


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
    }

    private void clearErrorMessages() {
        Platform.runLater(() -> {
            if (errorArea != null && errorScrollPane != null) {
                errorArea.clear();
                errorScrollPane.setVisible(false);
            }
            if (connectionStatusLabel != null) {
                connectionStatusLabel.setVisible(false);
            }
        });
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
        String propertyName = evt.getPropertyName();

        if ("gameStateSnapshot".equals(propertyName)) {
            Platform.runLater(() -> {
                GameStateSnapshot snapshot = (GameStateSnapshot) evt.getNewValue();
                if (snapshot == null) {
                    displayMessage("DEBUG: Received null snapshot");
                    return;
                }

                // Update common elements
                displayOpponentShips(snapshot.getOtherPlayersShips());

                ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                if (shipBuildingSnapshot != null) {
                    displayCardDecks(shipBuildingSnapshot);

                    displayMessage("DEBUG: Received new snapshot. Current player nickname: '" + currentNickname + "'");
                    
                    Map<String, Integer> viewingDeckMap = shipBuildingSnapshot.getPlayerViewingDeck();
                    if (viewingDeckMap != null && viewingDeckMap.containsKey(currentNickname)) {
                        Integer deckIndex = viewingDeckMap.get(currentNickname);
                        displayMessage("DEBUG: CONDITION MET: Player '" + currentNickname + "' is viewing deck " + deckIndex);
                        
                        Map<String, List<String>> deckViewMap = shipBuildingSnapshot.getPlayerDeckView();
                        if (deckIndex != null && deckViewMap != null && deckViewMap.containsKey(currentNickname)) {
                            List<String> cardNames = deckViewMap.get(currentNickname);
                            showDeckCardsModal(deckIndex, cardNames);
                        } else {
                            displayMessage("DEBUG: Error: Deck content not available for player " + currentNickname);
                        }
                    }
                }
            });
            return; 
        }

        if (!isInitialized) return;

        try {
            switch (propertyName) {
                case "gameState":
                    if (game != null && game.getCurrState() != null) {
                        String newState = game.getCurrState().stateToString();
                        displayMessage("Game state changed to: " + newState);

                        if (newState.toLowerCase().contains("ship") && newState.toLowerCase().contains("building")) {
                            Platform.runLater(() -> {
                                if (!isShipBuildingInitialized) {
                                    showShipBuilding();
                                }
                            });
                        }
                    }
                    updateGameView();
                    break;

                case "tuiMessage":
                    String message = "" + evt.getNewValue();
                    displayMessage(message);

                    // Check if this is a card-related message
                    if (message.startsWith("Card: ")) {
                        displayMessage("DEBUG: Card message received: " + message);
                        // This indicates we're viewing a deck, so we should show the modal
                        // We'll need to collect the card names and show them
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
                                            Platform.runLater(() -> {
                                                if (!isShipBuildingInitialized) {
                                                    showShipBuilding();
                                                }
                                            });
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

    private List<String> cardMessages = new ArrayList<>();
    private Timer cardCollectionTimer;

    private void handleCardMessage(String message) {
        // Extract card name from "Card: CardName" format
        if (message.startsWith("Card: ")) {
            String cardName = message.substring(6); // Remove "Card: " prefix
            cardMessages.add(cardName);
            displayMessage("DEBUG: Added card: " + cardName + " (total: " + cardMessages.size() + ")");
            
            // Start a timer to show the modal after collecting all cards
            if (cardCollectionTimer != null) {
                cardCollectionTimer.cancel();
            }
            
            cardCollectionTimer = new Timer();
            cardCollectionTimer.schedule(new java.util.TimerTask() {
                @Override
                public void run() {
                    Platform.runLater(() -> {
                        if (!cardMessages.isEmpty()) {
                            displayMessage("DEBUG: Showing modal with " + cardMessages.size() + " cards");
                            showDeckCardsModal(1, new ArrayList<>(cardMessages)); // Use deck index 1 for now
                            cardMessages.clear();
                        }
                    });
                }
            }, 500); // Wait 500ms to collect all cards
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
            
            // Refresh opponent ships when any ship is updated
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

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    tempColorCache = this.selectedColorCache;
                    tempGameName = this.currentGameName;
                    tempNickname = this.currentNickname;

                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/ShipBuilding.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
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

                    // Use sophisticated transition for ship building (special game phase)
                    transitionWithType(root, "Galaxy Trucker - Ship Building", "sophisticated");

                    controller.initializeShipBuildingGrid();
                    controller.startShipBuildingAutoRefresh();

                    displayMessage("Entering ship building phase...");

                } catch (IOException e) {
                    displayError("Error loading ship building screen: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }



    /**
     * Inizializza la griglia interattiva della nave
     */
    private void initializeShipGrid() {
        if (shipGridPane == null) {
            displayError("Ship grid not found in FXML");
            return;
        }

        try {
            shipGridPane.getChildren().clear();

            // IMPORTANTE: Configura la griglia per coprire TUTTA l'area 4-10 x 5-9
            // Ma crea celle solo dove sono valide

            for (int gameRow = 5; gameRow <= 9; gameRow++) {
                for (int gameCol = 4; gameCol <= 10; gameCol++) {

                    if (isValidShipPosition(gameRow, gameCol)) {
                        StackPane shipCell = createShipCell(gameRow, gameCol);

                        // Posizionamento:
                        // gameCol 4-10 -> gridCol 0-6
                        // gameRow 5-9 -> gridRow 0-4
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

    /**
     * Verifica se una posizione è valida per la nave (forma CORRETTA dall'immagine)
     */
    private boolean isValidShipPosition(int row, int col) {
        switch (row) {
            case 5: // Prima riga: solo colonna 7
                return col == 7;
            case 6: // Seconda riga: colonne 6, 7, 8
                return col >= 6 && col <= 8;
            case 7: // Terza riga: colonne 5, 6, 7, 8, 9
                return col >= 5 && col <= 9;
            case 8: // Quarta riga: colonne 5, 6, 7, 8, 9
                return col >= 5 && col <= 9;
            case 9: // Ultima riga: 5, 6 - spazio - 8, 9 (NO colonna 7!)
                return (col >= 5 && col <= 6) || (col >= 8 && col <= 9);
            default:
                return false;
        }
    }

    /**
     * Crea una singola cella della nave
     */
    private StackPane createShipCell(int gameRow, int gameCol) {
        StackPane cell = new StackPane();

        cell.setPrefSize(52, 52);
        cell.setMinSize(52, 52);
        cell.setMaxSize(52, 52);

        cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                      "-fx-border-color: rgba(255,255,255,0.2); " +
                      "-fx-border-width: 1;");

        // Special handling for central cabin position [7][7]
        if (gameRow == 7 && gameCol == 7) {
            // Central cabin is not interactive - no drag/drop or click handlers
            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                          "-fx-border-color: rgba(255,255,255,0.5); " +
                          "-fx-border-width: 2;");
            return cell;
        }

        cell.setOnDragOver(event -> {
            if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                event.acceptTransferModes(javafx.scene.input.TransferMode.MOVE);
            }
            event.consume();
        });

        cell.setOnDragDropped(event -> {
            boolean success = false;
            if (event.getDragboard().hasString() && "component_in_hand".equals(event.getDragboard().getString())) {
                success = handleComponentDrop(gameRow, gameCol);
            }
            event.setDropCompleted(success);
            event.consume();
        });

        cell.setOnMouseClicked(event -> {
            // If clicking on the pending component, rotate it
            if (pendingComponent != null && pendingRow == gameRow && pendingCol == gameCol) {
                rotatePendingComponent();
            } 
            // If holding a component, place it
            else if (componentInHand != null) {
                handleComponentDrop(gameRow, gameCol);
            }
        });

        return cell;
    }

    /**
     * Gestisce il drop di un componente sulla nave
     */
    private boolean handleComponentDrop(int gameRow, int gameCol) {
        if (componentInHand == null) {
            displayMessage("No component in hand to drop.");
            return false;
        }

        // Check if the target position on the grid is already occupied
        if (currentShipGrid != null && currentShipGrid[gameRow][gameCol] != null) {
            int id = currentShipGrid[gameRow][gameCol].getId();
            // ID > 0 indicates a real component is already there
            if (id >= 0) {
                displayError("This position is already occupied by another component!");
                return false; // Prevent placement
            }
        }

        // Adjacency placement rule check
        if (isBoardEffectivelyEmpty()) {
            // This is the first component. It must be adjacent to the central cabin at [7][7].
            if (!isAdjacentTo(gameRow, gameCol, 7, 7)) {
                displayError("The first component must be placed next to the central cabin!");
                return false;
            }
        } else {
            // Subsequent components must be adjacent to any existing component.
            if (!hasAdjacentComponent(gameRow, gameCol)) {
                displayError("You can only place a component adjacent to another one!");
                return false;
            }
        }

        try {
            // Place component in pending state instead of calling server immediately
            this.pendingComponent = this.componentInHand;
            this.pendingRow = gameRow;
            this.pendingCol = gameCol;
            this.pendingRotationCount = 0; // Reset rotation count
            this.componentInHand = null;

            displayMessage("Component placed temporarily. Click on it to rotate. Take another component to confirm.");

            // Refresh the display to show the pending component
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
                    // Found a player-placed component (ID > 0), so the board is not empty.
                    return false;
                }
            }
        }
        return true; // No components other than the central cabin (or empty cells) found.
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
        // Check Up, Down, Left, Right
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

    /**
     * Gestisce il posizionamento tramite click (modalità seleziona-e-clicca)
     */
    private void handleComponentPlacement(int gameRow, int gameCol) {
        if (selectedComponent == null || selectedComponentIndex == -1) {
            displayMessage("No component selected. Click on a component first, then click on the ship.");
            return;
        }

        handleComponentDrop(gameRow, gameCol);
    }

    /**
     * Modifica il metodo esistente per supportare la selezione
     */
    private void handleUncoveredComponentClick(int componentIndex) {
        if (currentNickname == null || currentGameName == null) return;
        
        // Confirm any pending component before taking a new one
        confirmPendingComponent();
        
        if (componentInHand != null) {
            try {
                serverStub.leaveComponent(currentGameName, currentNickname);
            } catch (Exception e) {
                displayError("Error leaving previous component: " + e.getMessage());
            }
        }

        try {
            displayMessage("DEBUG: Taking uncovered component at index " + componentIndex + "...");
            serverStub.takeUncoveredComponent(currentGameName, currentNickname, componentIndex);
            // Don't refresh immediately - let the auto-refresh timer handle it
            // This prevents overwriting any pending component state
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

    private void handleGridCellClick(int row, int col) {
        displayMessage("Clicked cell at row " + row + ", column " + col);
    }

    /**
     * Sincronizza i componenti uncovered dal server
     */
    private void syncUncoveredComponentsFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            // Ottieni i componenti uncovered dal server
            List<ComponentData> serverComponents = serverStub.getUncoveredComponents(currentGameName);

            Platform.runLater(() -> {
                this.uncoveredComponents = serverComponents;
                refreshComponentGrid();
            });

        } catch (Exception e) {
            Platform.runLater(() -> {
                displayError("Error syncing components from server: " + e.getMessage());
            });
            System.err.println("Error in syncUncoveredComponentsFromServer: " + e.getMessage());
        }
    }

    /**
     * Sincronizza tutti i componenti (stack iniziale) dal server
     */
    private void syncAllComponentsFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }

        try {
            // NOTE: getUncoveredComponents actually returns the initial stack (allTheComponents)
            // This is a naming confusion in the server implementation
            List<ComponentData> serverComponents = serverStub.getUncoveredComponents(currentGameName);

            Platform.runLater(() -> {
                this.allComponents = serverComponents;
                refreshComponentGrid(); // This will now display both grids
            });

        } catch (Exception e) {
            Platform.runLater(() -> {
                displayError("Error syncing all components from server: " + e.getMessage());
            });
            System.err.println("Error in syncAllComponentsFromServer: " + e.getMessage());
        }
    }

    /**
     * Aggiorna la griglia dei componenti uncovered
     */
    private void refreshComponentGrid() {
        if (gridPane == null) {
            return;
        }
        gridPane.getChildren().clear();

        displayInitialTileGrid();
        displayUncoveredComponents();
    }

    /**
     * Visualizza la griglia iniziale dei componenti coperti (tile grid)
     */
    private void displayInitialTileGrid() {
        if (allComponents == null || allComponents.isEmpty()) {
            return;
        }
        
        // Filter out the central cabin (ID 0) from the component grid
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

    /**
     * Visualizza un tile coperto nella cella
     */
    private void displayCoveredTileInCell(int row, int col) {
        StackPane cellContainer = new StackPane();
        cellContainer.setPrefSize(40, 40);
        cellContainer.setStyle("-fx-background-color: #8B4513; -fx-border-color: #654321; -fx-border-width: 2; -fx-background-radius: 4;");
        
        // Add a tooltip to covered tiles
        Tooltip.install(cellContainer, new Tooltip("Covered Component\nClick to take"));

        cellContainer.setOnMouseClicked(e -> handleCoveredTileClick());
        gridPane.add(cellContainer, col, row);
    }

    /**
     * Gestisce il click su un tile coperto (takeComponent logic)
     */
    private void handleCoveredTileClick() {
        if (currentNickname == null || currentGameName == null) return;
        
        // Confirm any pending component before taking a new one
        confirmPendingComponent();
        
        if (componentInHand != null) {
            try {
                 serverStub.leaveComponent(currentGameName, currentNickname);
            } catch (Exception e) {
                displayError("Error leaving previous component: " + e.getMessage());
            }
        }
        
        try {
            displayMessage("DEBUG: Taking component from stack...");
            serverStub.takeComponent(currentGameName, currentNickname);
            // Don't refresh immediately - let the auto-refresh timer handle it
            // This prevents overwriting any pending component state
        } catch (Exception e) {
            displayError("Error taking component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Visualizza i componenti uncovered nella griglia
     */
    private void displayUncoveredComponents() {
        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            return;
        }
        
        // Filter out the central cabin (ID 0) from the uncovered components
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
        componentInHandPane.getChildren().clear();
        if (componentInHand != null) {
            ImageView componentImage = ComponentImageManager.getImageForComponent(componentInHand, 50, 50);
            if (componentImage != null) {
                componentInHandPane.getChildren().add(componentImage);
                componentInHandPane.setOnDragDetected(event -> {
                    displayMessage("DEBUG: Drag detected for component in hand");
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
        leaveComponentButton.setDisable(componentInHand == null);
    }
    
    private void startShipBuildingAutoRefresh() {
        if (shipBuildingRefreshTimer != null) {
            shipBuildingRefreshTimer.cancel();
        }
        shipBuildingRefreshTimer = new Timer(true);
        shipBuildingRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                // To avoid issues with concurrent modifications or server calls,
                // we check if the user is currently interacting or if there's a pending component
                if (!userIsInteracting && pendingComponent == null) {
                    refreshFullStateFromServer();
                }
            }
        }, 2000, 3500); // Start after 2s, repeat every 3.5s
    }
    
    private void refreshFullStateFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            return;
        }
        try {
            displayMessage("DEBUG: Requesting game snapshot from server...");
            final GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            // This server call is misnamed, it returns the main stack of components
            final List<ComponentData> mainStack = serverStub.getUncoveredComponents(currentGameName); 
            
            Platform.runLater(() -> {
                if (snapshot == null) {
                    displayMessage("DEBUG: Received null snapshot from server");
                    return;
                }
                displayMessage("DEBUG: Received snapshot from server");
                this.currentSnapshot = snapshot;
                
                this.allComponents = mainStack;
                this.uncoveredComponents = snapshot.getUncoveredComponents();
                this.componentInHand = snapshot.getTookComponent();
                if(snapshot.getPlayerShip() != null) {
                    this.currentShipGrid = snapshot.getPlayerShip().getShipGrid();
                    displayMessage("DEBUG: Ship grid received, size: " + currentShipGrid.length + "x" + (currentShipGrid[0] != null ? currentShipGrid[0].length : "null"));
                    
                    // Check if central cabin is already placed, if not place it
                    if (currentShipGrid[7][7] == null || currentShipGrid[7][7].getId() != 0) {
                        displayMessage("DEBUG: Placing central cabin...");
                        placeCentralCabin();
                    } else {
                        displayMessage("DEBUG: Central cabin already present at [7][7]");
                    }
                    
                    // Count components in the ship grid
                    int componentCount = 0;
                    for (int i = 0; i < currentShipGrid.length; i++) {
                        if (currentShipGrid[i] != null) {
                            for (int j = 0; j < currentShipGrid[i].length; j++) {
                                if (currentShipGrid[i][j] != null) {
                                    componentCount++;
                                    displayMessage("DEBUG: Found component at [" + i + "," + j + "]: " + currentShipGrid[i][j].getType() + " ID:" + currentShipGrid[i][j].getId());
                                }
                            }
                        }
                    }
                    displayMessage("DEBUG: Total components in ship grid: " + componentCount);
                } else {
                    displayMessage("DEBUG: No player ship data in snapshot");
                }

                refreshComponentGrid();
                if(this.currentShipGrid != null) {
                    displayShipGrid(this.currentShipGrid);
                }
                displayComponentInHand();
                displayOpponentShips(snapshot.getOtherPlayersShips());
                displayCardDecks(snapshot.getShipBuildingStateSnapshot());
                
                // Add this line to display booked components
                if (snapshot.getPlayerShip() != null) {
                    displayBookedComponents(snapshot.getPlayerShip().getBookedComponents());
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
            // Check if component is an engine (engines can't rotate)
            String type = pendingComponent.getType().toLowerCase();
            if (type.contains("engine")) {
                displayError("Engines cannot be rotated!");
                return;
            }

            // Call the server's shiftComponent method to rotate the component on the server
            serverStub.shiftComponent(currentGameName, currentNickname);
            
            // Rotate the pending component locally
            // We'll simulate the rotation by updating the connection strings
            String temp = pendingComponent.getFrontConnection();
            pendingComponent.setFrontConnection(pendingComponent.getLeftConnection());
            pendingComponent.setLeftConnection(pendingComponent.getBackConnection());
            pendingComponent.setBackConnection(pendingComponent.getRightConnection());
            pendingComponent.setRightConnection(temp);
            
            // Track the rotation count
            pendingRotationCount = (pendingRotationCount + 1) % 4;
            
            displayMessage("Component rotated 90° clockwise. (Rotation " + pendingRotationCount + "/4)");
            
            // Refresh the display to show the rotation
            displayShipGrid(this.currentShipGrid);
            
        } catch (Exception e) {
            displayError("Error rotating component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void confirmPendingComponent() {
        if (pendingComponent == null) {
            return; // No pending component to confirm
        }

        try {
            displayMessage("DEBUG: Starting confirmation process...");
            displayMessage("DEBUG: Component ID: " + pendingComponent.getId() + ", Type: " + pendingComponent.getType());
            displayMessage("DEBUG: Position: (" + pendingRow + "," + pendingCol + "), Rotations: " + pendingRotationCount);
            
            // Store the rotation count for this component
            componentRotations.put(pendingComponent.getId(), pendingRotationCount);
            displayMessage("DEBUG: Stored rotation count " + pendingRotationCount + " for component ID " + pendingComponent.getId());
            
            // Instead of re-taking the component and re-applying rotations,
            // we'll directly place the component with its current rotation state.
            // The server should already have the component with the correct rotation
            // from our previous shiftComponent calls.
            
            displayMessage("DEBUG: Calling server putComponent...");
            serverStub.putComponent(currentGameName, currentNickname, pendingRow, pendingCol);
            displayMessage("DEBUG: Server putComponent call completed successfully");
            
            // Clear pending state
            pendingComponent = null;
            pendingRow = -1;
            pendingCol = -1;
            pendingRotationCount = 0;
            
            displayMessage("Component placed successfully!");
            
            // Refresh the state from server to show the placed component
            displayMessage("DEBUG: Refreshing state from server...");
            refreshFullStateFromServer();
            
        } catch (Exception e) {
            displayError("Error confirming component placement: " + e.getMessage());
        }
    }

    private void forceRefreshFromServer() {
        // Temporarily allow refresh even with pending component
        ComponentData tempPending = pendingComponent;
        pendingComponent = null;
        refreshFullStateFromServer();
        pendingComponent = tempPending;
    }

    @FXML
    private void handleLeaveComponent() {
        confirmPendingComponent(); // Confirm any pending placement first
        if (componentInHand != null) {
            try {
                serverStub.leaveComponent(currentGameName, currentNickname);
                componentInHand = null;
                displayComponentInHand();
                displayMessage("You have left the component.");
            } catch (Exception e) {
                displayError("Error leaving component: " + e.getMessage());
            }
        } else {
            displayMessage("You don't have any component in hand to leave.");
        }
    }

    // Metodo per aggiornare la nave graficamente
    private void refreshShipGridFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot refresh ship grid: missing server connection or player info");
            return;
        }
        try {
            displayMessage("DEBUG: Requesting ship data from server...");
            // Recupera lo snapshot del gioco dal server
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            if (snapshot == null) {
                displayError("Received null snapshot from server");
                return;
            }
            PlayerShipData shipData = snapshot.getPlayerShip();
            if (shipData == null) {
                displayError("Received null ship data from server");
                return;
            }
            currentShipGrid = shipData.getShipGrid();
            if (currentShipGrid == null) {
                displayError("Received null ship grid from server");
                return;
            }

            displayMessage("DEBUG: Received ship grid from server, size: " + currentShipGrid.length + "x" + (currentShipGrid[0] != null ? currentShipGrid[0].length : "null"));

            // Conta i componenti nella nave
            int componentCount = 0;
            for (int i = 0; i < currentShipGrid.length; i++) {
                if (currentShipGrid[i] != null) {
                    for (int j = 0; j < currentShipGrid[i].length; j++) {
                        if (currentShipGrid[i][j] != null) {
                            componentCount++;
                            displayMessage("DEBUG: Found component at [" + i + "," + j + "]: " + currentShipGrid[i][j].getType() + " ID:" + currentShipGrid[i][j].getId());
                        }
                    }
                }
            }
            displayMessage("DEBUG: Total components in ship: " + componentCount);

            Platform.runLater(() -> {
                this.currentShipGrid = shipData.getShipGrid();
                displayShipGrid(shipData.getShipGrid());
                // Add this line:
                displayBookedComponents(shipData.getBookedComponents());
            });
            
            // Also refresh opponent ships
            refreshOpponentShipsFromServer();
            
            // Also refresh card decks
            refreshCardDecksFromServer();
            
            // After updating the main grid, also update the booked components display
            if (shipData != null) {
                displayBookedComponents(shipData.getBookedComponents());
            }

        } catch (Exception e) {
            Platform.runLater(() -> displayError("Error refreshing ship grid: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    /**
     * Calculates the rotation of a component based on its connection strings
     * Returns the number of 90-degree clockwise rotations applied
     */
    private int calculateRotationFromConnections(ComponentData component) {
        if (component == null) {
            return 0;
        }
        
        // Since the server doesn't send rotation information and the connection patterns
        // are too complex to reliably detect, we'll use a simpler approach.
        // For now, we'll just return 0 for all components and let the pending component
        // rotation handle the visual rotation.
        
        // Debug output to see what we're getting
        displayMessage("DEBUG: Component " + component.getId() + " (" + component.getType() + ") connections: F=" + component.getFrontConnection() + " R=" + component.getRightConnection() + " B=" + component.getBackConnection() + " L=" + component.getLeftConnection());
        
        // For now, return 0 - we'll handle rotation differently
        return 0;
    }

    private void displayShipGrid(ComponentData[][] shipGrid) {
        if (shipGridPane == null) {
            return;
        }
        shipGridPane.getChildren().clear();

        ComponentData[][] displayGrid = (shipGrid != null) ? shipGrid : new ComponentData[12][12];

        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                if (isValidShipPosition(gameRow, gameCol)) {
                    StackPane cell = createShipCell(gameRow, gameCol);
                    int gridCol = gameCol - 4;
                    int gridRow = gameRow - 5;

                    ComponentData comp = null;
                    boolean isPending = false;
                    
                    // Check if this is the pending component position
                    if (pendingComponent != null && gameRow == pendingRow && gameCol == pendingCol) {
                        comp = pendingComponent;
                        isPending = true;
                    } else if (gameRow < displayGrid.length && gameCol < displayGrid[gameRow].length) {
                        comp = displayGrid[gameRow][gameCol];
                    }

                    if (comp != null) {
                        // Calculate rotation for the component
                        int rotationDegrees = 0;
                        if (isPending) {
                            rotationDegrees = pendingRotationCount * 90; // 90 degrees per rotation
                        } else {
                            // For placed components, get rotation from our local storage
                            Integer storedRotation = componentRotations.get(comp.getId());
                            if (storedRotation != null) {
                                rotationDegrees = storedRotation * 90;
                                displayMessage("DEBUG: Using stored rotation " + storedRotation + " for component ID " + comp.getId());
                            } else {
                                // If no stored rotation, try to calculate from connections (fallback)
                                rotationDegrees = calculateRotationFromConnections(comp) * 90;
                            }
                        }

                        ImageView img;
                        if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
                            img = ComponentImageManager.getImageForComponent(comp, 48, 48, rotationDegrees, getSelectedColor());
                        } else {
                            img = ComponentImageManager.getImageForComponent(comp, 48, 48, rotationDegrees);
                        }
                        
                        // Special styling for central cabin
                        if (comp.getId() == 0 && comp.getType().equals("Cabine")) {
                            // Add a colored border to indicate player ownership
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
                            // Yellow border for pending components
                            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                                          "-fx-border-color: #FFFF00;" +
                                          "-fx-border-width: 3;" +
                                          "-fx-border-radius: 4;");
                        } else {
                            // Normal styling
                            cell.setStyle("-fx-background-color: rgba(0,0,0,0.0);" +
                                          "-fx-border-color: rgba(255,255,255,0.2);" +
                                          "-fx-border-width: 1;");
                        }

                        if (img != null) {
                            cell.getChildren().add(img);
                            if (isPending) {
                                // Add visual indicator for pending component
                                cell.setStyle("-fx-border-color: yellow; -fx-border-width: 2; -fx-background-color: rgba(255,255,0,0.1);");
                                Tooltip.install(cell, new Tooltip("Pending: " + comp.getType() + "\nClick to rotate"));
                            }
                        }
                    }
                    shipGridPane.add(cell, gridCol, gridRow);
                }
            }
        }
    }

    /**
     * Fetches and displays opponent ships from the server
     */
    private void refreshOpponentShipsFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayMessage("DEBUG: Cannot refresh opponent ships: missing server connection or player info");
            return;
        }

        try {
            displayMessage("DEBUG: Requesting opponent ships data from server...");
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            
            if (snapshot == null) {
                displayMessage("DEBUG: Received null snapshot for opponent ships");
                return;
            }

            Map<String, PlayerShipData> otherPlayersShips = snapshot.getOtherPlayersShips();
            if (otherPlayersShips == null || otherPlayersShips.isEmpty()) {
                displayMessage("DEBUG: No opponent ships data available");
                Platform.runLater(() -> clearOpponentShipsDisplay());
                return;
            }

            displayMessage("DEBUG: Found " + otherPlayersShips.size() + " opponent ships");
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

            for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
                String playerName = entry.getKey();
                PlayerShipData shipData = entry.getValue();

                VBox shipContainer = new VBox(5);
                shipContainer.setAlignment(Pos.CENTER);

                Label nameLabel = new Label(playerName);
                nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");

                if (shipData != null) {
                    GridPane shipGrid = createOpponentShipGrid(shipData);
                    shipContainer.getChildren().addAll(nameLabel, shipGrid);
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
        displayMessage("DEBUG: Opponent ships display cleared");
    }

    /**
     * Fetches and displays the card decks from the server
     */
    private void refreshCardDecksFromServer() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayMessage("DEBUG: Cannot refresh card decks: missing server connection or player info");
            return;
        }

        try {
            displayMessage("DEBUG: Requesting card decks data from server...");
            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
            
            if (snapshot == null) {
                displayMessage("DEBUG: Received null snapshot for card decks");
                return;
            }

            // Get the number of small decks
            ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
            if (shipBuildingSnapshot == null) {
                displayMessage("DEBUG: No ship building snapshot for card decks");
                return;
            }

            List<Integer> smallDecksCount = shipBuildingSnapshot.getSmallDecksCount();
            if (smallDecksCount == null) {
                displayMessage("DEBUG: No small decks count in snapshot");
                return;
            }

            displayMessage("DEBUG: Found " + smallDecksCount.size() + " small decks");
            
            // Update the card decks display on the JavaFX Application Thread
            Platform.runLater(() -> displayCardDecks(smallDecksCount.size(), shipBuildingSnapshot.getDeckOwners()));
            
        } catch (Exception e) {
            Platform.runLater(() -> displayError("Error refreshing card decks: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    /**
     * Displays the card decks in the bottom section
     */
    private void displayCardDecks(int deckCount, Map<Integer, String> deckOwners) {
        if (cardDecksContainer == null) {
            displayMessage("DEBUG: Card decks container is null");
            return;
        }

        cardDecksContainer.getChildren().clear();

        for (int i = 0; i < deckCount; i++) {
            VBox deckContainer = createDeckContainer(i, deckOwners != null && deckOwners.containsKey(i) ? deckOwners.get(i) : null);
            cardDecksContainer.getChildren().add(deckContainer);
        }

        displayMessage("DEBUG: Card decks display updated with " + deckCount + " decks");
    }

    /**
     * Creates a container for a single deck
     */
    private VBox createDeckContainer(int deckIndex, String ownerNickname) {
        VBox container = new VBox(5);
        container.setAlignment(Pos.CENTER);
        container.setStyle("-fx-background-color: rgba(0, 0, 0, 0.3); -fx-padding: 10; -fx-border-color: white; -fx-border-width: 1;");

        // Create the deck image
        ImageView deckImage = new ImageView();
        deckImage.setFitHeight(120);
        deckImage.setFitWidth(80);
        deckImage.setPreserveRatio(true);
        deckImage.setPickOnBounds(true);

        // Set the deck image based on level
        String imagePath = getDeckImagePath(deckIndex);
        try {
            Image image = new Image(getClass().getResourceAsStream(imagePath));
            deckImage.setImage(image);
        } catch (Exception e) {
            // Use a default card back image
            try {
                Image defaultImage = new Image(getClass().getResourceAsStream("/images/GT-cards_I_IT_0121.jpg"));
                deckImage.setImage(defaultImage);
            } catch (Exception ex) {
                displayMessage("DEBUG: Could not load deck image for deck " + deckIndex);
            }
        }

        // Create deck label
        Label deckLabel = new Label("Deck " + deckIndex);
        deckLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");

        // Create owner label if deck is occupied
        if (ownerNickname != null) {
            Label ownerLabel = new Label("Occupied by " + ownerNickname);
            ownerLabel.setStyle("-fx-text-fill: red; -fx-font-size: 10px;");
            container.getChildren().addAll(deckImage, deckLabel, ownerLabel);
        } else {
            container.getChildren().addAll(deckImage, deckLabel);
        }

        // Add click handler for deck inspection
        deckImage.setOnMouseClicked(event -> handleDeckClick(deckIndex, ownerNickname));

        return container;
    }

    /**
     * Gets the image path for a deck based on its index
     */
    private String getDeckImagePath(int deckIndex) {
        // For now, use a default card back image
        // In the future, this could be customized based on deck contents or level
        return "/images/GT-cards_I_IT_0121.jpg";
    }

    /**
     * Shows a modal overlay with the cards in the selected deck
     */
    private void showDeckCardsModal(int deckIndex, List<String> cardNames) {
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

        for (String cardName : cardNames) {
            VBox cardContainer = new VBox(5);
            cardContainer.setAlignment(Pos.CENTER);
            cardContainer.setStyle("-fx-background-color: #333; -fx-padding: 10; -fx-border-color: white; -fx-border-width: 1;");

            Integer cardId = org.example.GameStartHelpers.CardLoader.getCardIdByName(cardName);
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
                    Label fallback = new Label(cardName + " (err)");
                    fallback.setStyle("-fx-text-fill: red;");
                    cardContainer.getChildren().add(fallback);
                    System.err.println("Failed to load image for card: " + cardName + " from path: " + imagePath);
                }
            } else {
                Label fallback = new Label(cardName);
                fallback.setStyle("-fx-text-fill: white;");
                cardContainer.getChildren().add(fallback);
                 System.err.println("Could not find ID for card name: " + cardName);
            }
            
            Label nameLabel = new Label(cardName);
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
            // Player is already viewing this deck. Just show the cards.
            if (currentSnapshot != null && currentSnapshot.getShipBuildingStateSnapshot() != null) {
                Map<String, List<String>> playerDeckView = currentSnapshot.getShipBuildingStateSnapshot().getPlayerDeckView();
                if (playerDeckView != null && playerDeckView.containsKey(currentNickname)) {
                    List<String> cardNames = playerDeckView.get(currentNickname);
                    showDeckCardsModal(deckIndex, cardNames);
                }
            }
        } else {
            // Player wants to view this deck.
            pickDeck(deckIndex);
        }
    }

    /**
     * Requests to view a specific deck
     */
    private void pickDeck(int deckIndex) {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot pick deck: missing server connection or player info");
            return;
        }

        try {
            displayMessage("Requesting to view deck " + deckIndex + "...");
            
            // First, let's check the current state
            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                if (snapshot != null && snapshot.getShipBuildingStateSnapshot() != null) {
                    ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                    Map<String, Integer> viewingDeckMap = shipBuildingSnapshot.getPlayerViewingDeck();
                    if (viewingDeckMap != null && viewingDeckMap.containsKey(currentNickname)) {
                        Integer currentDeck = viewingDeckMap.get(currentNickname);
                        displayMessage("DEBUG: Server says you're already viewing deck " + currentDeck);
                        
                        // If we're already viewing a deck, try to show the modal with existing data
                        Map<String, List<String>> deckViewMap = shipBuildingSnapshot.getPlayerDeckView();
                        if (deckViewMap != null && deckViewMap.containsKey(currentNickname)) {
                            List<String> cardNames = deckViewMap.get(currentNickname);
                            displayMessage("DEBUG: Found existing deck data with " + cardNames.size() + " cards");
                            showDeckCardsModal(currentDeck, cardNames);
                            return;
                        }
                    } else {
                        displayMessage("DEBUG: Server says you're not viewing any deck");
                    }
                }
            } catch (Exception e) {
                displayMessage("DEBUG: Error checking current state: " + e.getMessage());
            }
            
            serverStub.createNewRequest(currentGameName, new PickSmallDeckRequest(currentNickname, deckIndex));
        } catch (Exception e) {
            displayError("Error picking deck: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Leaves the current deck view
     */
    private void leaveDeck() {
        if (serverStub == null || currentGameName == null || currentNickname == null) {
            displayError("Cannot leave deck: missing server connection or player info");
            return;
        }

        try {
            displayMessage("Leaving deck view...");
            
            // Check current state before leaving
            try {
                GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
                if (snapshot != null && snapshot.getShipBuildingStateSnapshot() != null) {
                    ShipBuildingStateSnapshot shipBuildingSnapshot = snapshot.getShipBuildingStateSnapshot();
                    Map<String, Integer> viewingDeckMap = shipBuildingSnapshot.getPlayerViewingDeck();
                    if (viewingDeckMap != null && viewingDeckMap.containsKey(currentNickname)) {
                        Integer currentDeck = viewingDeckMap.get(currentNickname);
                        displayMessage("DEBUG: Currently viewing deck " + currentDeck + ", leaving it...");
                    } else {
                        displayMessage("DEBUG: Not currently viewing any deck");
                    }
                }
            } catch (Exception e) {
                displayMessage("DEBUG: Error checking state before leaving: " + e.getMessage());
            }
            
            serverStub.createNewRequest(currentGameName, new LeaveDeckRequest(currentNickname));
            
            // Clear any pending card messages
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

    /**
     * Public method to leave deck (can be called from UI)
     */
    public void handleLeaveDeck() {
        leaveDeck();
    }

    private void log(String message) {
        System.out.println("GUI Message: " + message);
    }

    private void log(String message, boolean debug) {
        if (debug) {
            System.out.println("GUI Message:DEBUG: " + message);
        } else {
            log(message);
        }
    }

    private void displayCardDecks(ShipBuildingStateSnapshot shipBuildingSnapshot) {
        if (cardDecksContainer == null) {
            displayMessage("DEBUG: Card decks container is null");
            return;
        }

        cardDecksContainer.getChildren().clear();

        if (shipBuildingSnapshot == null) {
            displayMessage("DEBUG: No ship building snapshot available for card decks.");
            return;
        }

        List<Integer> smallDecksCount = shipBuildingSnapshot.getSmallDecksCount();
        if (smallDecksCount == null) {
            displayMessage("DEBUG: No small decks count in snapshot");
            return;
        }
        
        Map<Integer, String> deckOwners = shipBuildingSnapshot.getDeckOwners();

        for (int i = 0; i < smallDecksCount.size(); i++) {
            VBox deckContainer = createDeckContainer(i, deckOwners != null && deckOwners.containsKey(i) ? deckOwners.get(i) : null);
            cardDecksContainer.getChildren().add(deckContainer);
        }

        displayMessage("DEBUG: Card decks display updated with " + smallDecksCount.size() + " decks");
    }

    /**
     * Creates and places the central cabin in the center of the ship grid
     * This cabin should match the player's color and be automatically placed
     */
    private void placeCentralCabin() {
        if (currentShipGrid == null) {
            displayMessage("DEBUG: Cannot place central cabin - ship grid is null");
            return;
        }
        
        try {
            // Create the central cabin component
            CabineData centralCabin = new CabineData();
            centralCabin.setId(0); // Central cabin always has ID 0
            centralCabin.setType("Cabine");
            centralCabin.setName("Cabine");
            centralCabin.setDiscovered(true);
            centralCabin.setCentral(true); // This is the central cabin
            centralCabin.setNumAstronauts(0);
            centralCabin.setHasPurpleAlien(false);
            centralCabin.setHasBrownAlien(false);
            
            // Set the connections (UNIVERSAL on all sides as per ShipOne/ShipTwo)
            centralCabin.setFrontConnection("UNIVERSAL");
            centralCabin.setRightConnection("UNIVERSAL");
            centralCabin.setBackConnection("UNIVERSAL");
            centralCabin.setLeftConnection("UNIVERSAL");
            
            // Place it in the center of the ship grid (position [7][7])
            currentShipGrid[7][7] = centralCabin;
            
            // Store rotation information (central cabin has no rotation)
            componentRotations.put(0, 0);
            
            displayMessage("DEBUG: Central cabin placed at position [7][7] for player color: " + getSelectedColor());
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
        if (componentInHand == null) {
            displayError("You must have a component in hand to book it.");
            return;
        }

        try {
            serverStub.createNewRequest(currentGameName, new BookComponentRequest(currentNickname));
            displayMessage("Component booked successfully!");
            componentInHand = null; // Clear component from hand after booking
            displayComponentInHand();
            
            // Immediately refresh the booked components display
            // We'll do a quick refresh to show the newly booked component
            new Thread(() -> {
                try {
                    Thread.sleep(500); // Small delay to let the server process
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
            displayMessage("DEBUG: Booked component panes are null");
            return;
        }
        
        displayMessage("DEBUG: Displaying booked components. Count: " + (bookedComponents != null ? bookedComponents.size() : 0));
        
        Platform.runLater(() -> {
            bookedComponentPane1.getChildren().clear();
            bookedComponentPane2.getChildren().clear();
            
            if (bookedComponents != null && !bookedComponents.isEmpty()) {
                displayMessage("DEBUG: Found " + bookedComponents.size() + " booked components to display");
                
                // Display the first booked component
                if (bookedComponents.size() > 0 && bookedComponents.get(0) != null) {
                    ComponentData comp1 = bookedComponents.get(0);
                    displayMessage("DEBUG: Displaying first booked component: " + comp1.getType() + " (ID: " + comp1.getId() + ")");
                    ImageView img1 = ComponentImageManager.getImageForComponent(comp1, 45, 45);
                    img1.setOnMouseClicked(e -> handleBookedComponentClick(0)); // Pass index 0
                    bookedComponentPane1.getChildren().add(img1);
                }
                
                // Display the second booked component
                if (bookedComponents.size() > 1 && bookedComponents.get(1) != null) {
                    ComponentData comp2 = bookedComponents.get(1);
                    displayMessage("DEBUG: Displaying second booked component: " + comp2.getType() + " (ID: " + comp2.getId() + ")");
                    ImageView img2 = ComponentImageManager.getImageForComponent(comp2, 45, 45);
                    img2.setOnMouseClicked(e -> handleBookedComponentClick(1)); // Pass index 1
                    bookedComponentPane2.getChildren().add(img2);
                }
            } else {
                displayMessage("DEBUG: No booked components to display");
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

    /**
     * Chooses the appropriate transition type based on the navigation context
     * @param newRoot The new FXML root to transition to
     * @param title The new window title
     * @param transitionType The type of transition to use
     */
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
}