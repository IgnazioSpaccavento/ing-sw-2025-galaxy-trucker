package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Timer;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Network.RequestHandlers.LeaveDeckRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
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
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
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
    private List<ComponentData> uncoveredComponents;
    private GameStateSnapshot currentSnapshot;
    private boolean isShipBuildingInitialized = false;
    private Timer shipBuildingRefreshTimer;
    private GridPane uncoveredComponentsGrid; // Per i componenti uncovered separati dalla nave
    public static String SELECTED_COLOR_CACHE = null;
    String selectedColorCache = null;

    Timer autoRefreshTimer;

    @FXML private Button leaveComponentButton;

    private ComponentData[][] currentShipGrid = null;

    @FXML private HBox opponentShipsContainer;

    @FXML private HBox cardDecksContainer;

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

                    Scene scene = new Scene(root, 600, 500);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Server Connection");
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

                    Scene scene = new Scene(root, 600, 700);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Game Mode");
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

        } catch (Exception e) {
            displayError("Failed to initialize GUI: " + e.getMessage());
        }
    }

    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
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

                    Scene scene = new Scene(root, 600, 500);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Main Menu");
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

                    Scene scene = new Scene(root, 600, 700);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker");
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

                    Scene scene = new Scene(root, 600, 500);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Join Game");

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

                    Scene scene = new Scene(root, 600, 700);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Waiting Room");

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
        if (message.toLowerCase().contains("select number of players")) {
            currentInputRequest = "num_players";
        } else if (message.toLowerCase().contains("select level")) {
            currentInputRequest = "level";
        } else {
            currentInputRequest = "";
        }

        Platform.runLater(() -> {
            if (messageArea != null) {
                if (messageScrollPane != null && !messageScrollPane.isVisible()) {
                    messageScrollPane.setVisible(true);
                }
                messageArea.setVisible(true);
                messageArea.appendText(message + "\n");
                messageArea.setScrollTop(Double.MAX_VALUE);
            }
        });
        System.out.println("GUI Message:" + message);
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
        Platform.runLater(() -> {
            if (errorArea != null) {
                if (errorScrollPane != null && !errorScrollPane.isVisible()) {
                    errorScrollPane.setVisible(true);
                }
                errorArea.setVisible(true);
                errorArea.appendText(error + "\n");
                errorArea.setScrollTop(Double.MAX_VALUE);
            }
        });
        System.err.println(error);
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
                    displayCardDecks(shipBuildingSnapshot.getSmallDecksCount().size(), shipBuildingSnapshot.getDeckOwners());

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
                        syncUncoveredComponentsFromServer();
                        refreshShipGridFromServer();
                        refreshOpponentShipsFromServer();
                    }
                    displayMessage("Available components updated");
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

                    Scene scene = new Scene(root, 1200, 800);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Ship Building");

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

        // Dimensioni più precise - da aggiustare in base alla tua immagine
        cell.setPrefSize(52, 52);
        cell.setMinSize(52, 52);
        cell.setMaxSize(52, 52);

        // Stile più visibile per debug (rimuovi l'opacity quando funziona)
        cell.setStyle("-fx-background-color: rgba(255,0,0,0.2); " +
                "-fx-border-color: rgba(255,255,255,0.5); " +
                "-fx-border-width: 1;");

        // Gestione del drop (quando rilasci un componente)
        cell.setOnDragOver(event -> {
            if (event.getGestureSource() != cell && event.getDragboard().hasString()) {
                event.acceptTransferModes(javafx.scene.input.TransferMode.MOVE);
            }
            event.consume();
        });

        cell.setOnDragDropped(event -> {
            displayMessage("DEBUG: Drop detected at (" + gameRow + "," + gameCol + ")");
            boolean success = false;
            if (event.getDragboard().hasString()) {
                try {
                    // Leggi l'indice del componente dal dragboard
                    String componentIndexStr = event.getDragboard().getString();
                    int componentIndex = Integer.parseInt(componentIndexStr);

                    displayMessage("Dropping component " + componentIndex + " at (" + gameRow + "," + gameCol + ")");

                    // Posiziona il componente nella nave
                    success = handleComponentDrop(gameRow, gameCol);
                    displayMessage("DEBUG: handleComponentDrop returned: " + success);
                } catch (Exception e) {
                    displayError("Error dropping component: " + e.getMessage());
                }
            } else {
                displayMessage("DEBUG: No string data in dragboard");
            }
            event.setDropCompleted(success);
            event.consume();
        });

        // Gestione del click per posizionare componenti (alternativa al drag&drop)
        cell.setOnMouseClicked(event -> {
            if (draggedComponent != null) {
                try {
                    handleComponentPlacement(gameRow, gameCol);
                } catch (Exception e) {
                    displayError("Error placing component: " + e.getMessage());
                }
            }
        });

        return cell;
    }

    /**
     * Gestisce il drop di un componente sulla nave
     */
    private boolean handleComponentDrop(int gameRow, int gameCol) {
        if (draggedComponent == null || draggedComponentIndex == -1) {
            displayMessage("No component selected for drop");
            return false;
        }

        try {
            displayMessage("DEBUG: Attempting to drop component " + draggedComponentIndex + " at (" + gameRow + "," + gameCol + ")");
            displayMessage("DEBUG: Component type: " + draggedComponent.getType() + ", ID: " + draggedComponent.getId());

            // PRIMA: Prendi il componente dallo stack (non dalla lista uncovered)
            displayMessage("DEBUG: Taking component from stack...");
            try {
                serverStub.takeComponent(currentGameName, currentNickname);
                displayMessage("DEBUG: takeComponent call completed successfully");
            } catch (Exception e) {
                displayError("Failed to take component: " + e.getMessage());
                return false;
            }

            // SECONDA: Posiziona il componente
            displayMessage("DEBUG: Placing component...");
            try {
                serverStub.putComponent(currentGameName, currentNickname, gameRow, gameCol);
                displayMessage("DEBUG: putComponent call completed successfully");
            } catch (Exception e) {
                displayError("Failed to place component: " + e.getMessage());
                return false;
            }

            // Reset stato locale
            draggedComponent = null;
            draggedComponentIndex = -1;

            // Aggiorna la view dopo la risposta del server
            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    displayMessage("DEBUG: Starting refresh after component drop...");
                    syncUncoveredComponentsFromServer();
                    refreshShipGridFromServer();
                } catch (Exception e) {
                    displayError("Error during refresh: " + e.getMessage());
                }
            }).start();

            return true;

        } catch (Exception e) {
            displayError("Error during component drop: " + e.getMessage());
            return false;
        }
    }

    /**
     * Gestisce il posizionamento tramite click (modalità seleziona-e-clicca)
     */
    private void handleComponentPlacement(int gameRow, int gameCol) {
        if (draggedComponent == null || draggedComponentIndex == -1) {
            displayMessage("No component selected. Click on a component first, then click on the ship.");
            return;
        }

        handleComponentDrop(gameRow, gameCol);
    }

    /**
     * Modifica il metodo esistente per supportare la selezione
     */
    private void handleUncoveredComponentClick(int componentIndex) {
        if (currentNickname == null || currentGameName == null) {
            displayError("Player information not available");
            return;
        }

        try {
            // Modalità 1: Prendi immediatamente il componente (comportamento originale)
            displayMessage("DEBUG: Taking uncovered component at index " + componentIndex + "...");

            // Verifica che il componente esista
            if (uncoveredComponents != null && componentIndex < uncoveredComponents.size()) {
                ComponentData component = uncoveredComponents.get(componentIndex);
                displayMessage("DEBUG: Component to take: " + component.getType() + " ID:" + component.getId());
            } else {
                displayMessage("DEBUG: Component index " + componentIndex + " not found in uncovered components");
            }

            serverStub.takeUncoveredComponent(currentGameName, currentNickname, componentIndex);

            displayMessage("DEBUG: takeUncoveredComponent call completed successfully");

            // Refresh
            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    displayMessage("DEBUG: Starting refresh after taking component...");
                    syncUncoveredComponentsFromServer();
                    refreshShipGridFromServer();
                } catch (Exception e) {
                    Platform.runLater(() -> displayError("Error refreshing after taking component: " + e.getMessage()));
                }
            }).start();

        } catch (Exception e) {
            displayError("Error taking component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public void initializeShipBuildingGrid() {
        if (gridPane != null) {
            try {
                displayMessage("Initializing ship building grid...");

                // Pulisci la griglia dei componenti
                gridPane.getChildren().clear();
                initializeShipGrid();

                // AGGIUNGI SOLO QUESTA RIGA:
                initializeShipGrid();

                // Il resto rimane uguale al tuo codice esistente
                syncUncoveredComponentsFromServer();
                refreshShipGridFromServer();
                refreshOpponentShipsFromServer();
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
                refreshUncoveredComponentsGrid();
            });

        } catch (Exception e) {
            Platform.runLater(() -> {
                displayError("Error syncing components from server: " + e.getMessage());
            });
            System.err.println("Error in syncUncoveredComponentsFromServer: " + e.getMessage());
        }
    }

    /**
     * Aggiorna la griglia dei componenti uncovered
     */
    private void refreshUncoveredComponentsGrid() {
        if (gridPane == null) {
            return;
        }

        try {
            // Pulisci SOLO la griglia dei componenti uncovered
            gridPane.getChildren().clear();

            // Aggiungi SOLO i componenti uncovered (nessuna griglia nave)
            if (uncoveredComponents != null && !uncoveredComponents.isEmpty()) {
                displayUncoveredComponents();
            }

            if (leaveComponentButton != null) {
                leaveComponentButton.setDisable(draggedComponent == null);
            }

        } catch (Exception e) {
            displayError("Error refreshing uncovered components grid: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Visualizza i componenti uncovered nella griglia
     */
    private void displayUncoveredComponents() {
        if (uncoveredComponents == null || uncoveredComponents.isEmpty()) {
            displayMessage("DEBUG: No uncovered components to display");
            return;
        }

        displayMessage("DEBUG: Displaying " + uncoveredComponents.size() + " uncovered components");

        int maxComponentsPerRow = 13;
        int maxRows = 12; // 156 componenti / 13 per riga = 12 righe
        int maxDisplayable = maxRows * maxComponentsPerRow; // = 156

        displayMessage("DEBUG: Grid can display up to " + maxDisplayable + " components");

        for (int i = 0; i < uncoveredComponents.size() && i < maxDisplayable; i++) {
            ComponentData component = uncoveredComponents.get(i);

            int row = i / maxComponentsPerRow;
            int col = i % maxComponentsPerRow;

            // Usa tutte le righe necessarie per i componenti uncovered
            displayUncoveredComponentInCell(row, col, component, i); // <-- Ora chiama il metodo rinominato
        }

        if (uncoveredComponents.size() > maxDisplayable) {
            displayMessage("WARNING: " + (uncoveredComponents.size() - maxDisplayable) +
                    " components not displayed due to grid size limitations");
        }
    }

    private void displayUncoveredComponentInCell(int row, int col, ComponentData component, int componentIndex) {
        if (component == null) {
            return;
        }

        try {
            StackPane cellContainer = new StackPane();
            cellContainer.setPrefSize(40, 40);
            cellContainer.setStyle("-fx-background-color: lightyellow; -fx-border-color: orange; -fx-border-width: 1;");

            // Carica l'immagine del componente
            ImageView componentImage = ComponentImageManager.getImageForComponent(component, 38, 38);

            if (componentImage != null) {
                cellContainer.getChildren().add(componentImage);
            } else {
                // Fallback: usa il simbolo testuale
                javafx.scene.control.Label symbolLabel = new javafx.scene.control.Label(
                        ComponentImageManager.getComponentSymbol(component)
                );
                symbolLabel.setStyle("-fx-font-size: 16px;");
                cellContainer.getChildren().add(symbolLabel);
            }

            // Tooltip
            javafx.scene.control.Tooltip tooltip = new javafx.scene.control.Tooltip(
                    "Component " + componentIndex + ": " + component.getType() +
                            "\nID: " + component.getId() +
                            "\nDrag to ship or click to take"
            );
            javafx.scene.control.Tooltip.install(cellContainer, tooltip);

            // AGGIUNGI QUESTA SEZIONE PER IL DRAG & DROP:
            cellContainer.setOnDragDetected(event -> {
                displayMessage("DEBUG: Drag detected for component " + componentIndex);
                javafx.scene.input.Dragboard dragboard = cellContainer.startDragAndDrop(javafx.scene.input.TransferMode.MOVE);
                javafx.scene.input.ClipboardContent content = new javafx.scene.input.ClipboardContent();
                content.putString(String.valueOf(componentIndex));
                dragboard.setContent(content);

                // Salva il componente che si sta trascinando
                draggedComponent = component;
                draggedComponentIndex = componentIndex;

                displayMessage("Dragging component " + componentIndex + "...");

                event.consume();
            });

            // Gestisci il click per prendere il componente (solo se NON è un drag)
            final int finalComponentIndex = componentIndex;
            cellContainer.setOnMouseClicked(e -> {
                if (!e.isDragDetect()) { // Solo se non è un drag
                    handleUncoveredComponentClick(finalComponentIndex);
                }
            });

            gridPane.add(cellContainer, col, row);

        } catch (Exception e) {
            displayError("Error displaying component in cell (" + row + "," + col + "): " + e.getMessage());
            e.printStackTrace();
        }
    }



    /**
     * Gestisce il click su una cella della nave (per piazzare componenti)
     */
    private void handleShipCellClick(int row, int col) {
        if (currentNickname == null || currentGameName == null) {
            displayError("Player information not available");
            return;
        }

        try {
            displayMessage("Attempting to place component at position (" + row + "," + col + ")...");

            // Chiama il server per piazzare il componente
            serverStub.putComponent(currentGameName, currentNickname, row, col);

            // Programma un refresh immediato
            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    syncUncoveredComponentsFromServer();
                    refreshShipGridFromServer();
                } catch (Exception e) {
                    Platform.runLater(() -> displayError("Error refreshing after placing component: " + e.getMessage()));
                }
            }).start();

        } catch (Exception e) {
            displayError("Error placing component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Avvia il refresh automatico durante ship building
     */
    private void startShipBuildingAutoRefresh() {
        if (shipBuildingRefreshTimer != null) {
            shipBuildingRefreshTimer.cancel();
        }

        shipBuildingRefreshTimer = new Timer(true);
        shipBuildingRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                syncUncoveredComponentsFromServer();
                refreshShipGridFromServer();
                refreshOpponentShipsFromServer();
                refreshCardDecksFromServer();
            }
        }, 1000, 3000); // Primo refresh dopo 1 secondo, poi ogni 3 secondi
    }

    /**
     * Ferma il refresh automatico
     */
    private void stopShipBuildingAutoRefresh() {
        if (shipBuildingRefreshTimer != null) {
            shipBuildingRefreshTimer.cancel();
            shipBuildingRefreshTimer = null;
        }
    }

    @FXML
    private void handleLeaveComponent() {
        if (draggedComponent == null) {
            displayMessage("Nessun componente da lasciare.");
            return;
        }
        try {
            serverStub.leaveComponent(currentGameName, currentNickname);
            // Reset stato locale
            draggedComponent = null;
            draggedComponentIndex = -1;
            // Aggiorna la view dopo la risposta del server
            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    syncUncoveredComponentsFromServer();
                    refreshShipGridFromServer();
                } catch (Exception e) {
                    Platform.runLater(() -> displayError("Error refreshing after leave: " + e.getMessage()));
                }
            }).start();
        } catch (Exception e) {
            displayError("Errore nel lasciare il componente: " + e.getMessage());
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

            Platform.runLater(() -> displayShipGrid(currentShipGrid));
            
            // Also refresh opponent ships
            refreshOpponentShipsFromServer();
            
            // Also refresh card decks
            refreshCardDecksFromServer();
        } catch (Exception e) {
            Platform.runLater(() -> displayError("Errore nel recupero della nave: " + e.getMessage()));
            e.printStackTrace();
        }
    }

    // Metodo per visualizzare la nave
    private void displayShipGrid(ComponentData[][] shipGrid) {
        if (shipGridPane == null) {
            displayError("shipGridPane is null!");
            return;
        }

        displayMessage("DEBUG: Refreshing ship grid...");
        shipGridPane.getChildren().clear();

        if (shipGrid == null) {
            displayMessage("DEBUG: shipGrid is null, creating empty grid");
            shipGrid = new ComponentData[12][12];
        }

        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                if (isValidShipPosition(gameRow, gameCol)) {
                    StackPane cell = createShipCell(gameRow, gameCol);
                    int gridCol = gameCol - 4;
                    int gridRow = gameRow - 5;

                    // Ottieni il componente dalla matrice della nave
                    ComponentData comp = null;
                    if (gameRow < shipGrid.length && gameCol < shipGrid[gameRow].length) {
                        comp = shipGrid[gameRow][gameCol];
                    }

                    if (comp != null) {
                        displayMessage("DEBUG: Found component at (" + gameRow + "," + gameCol + "): " + comp.getType() + " ID:" + comp.getId());
                        ImageView img = ComponentImageManager.getImageForComponent(comp, 48, 48);
                        if (img != null) {
                            cell.getChildren().add(img);
                            displayMessage("DEBUG: Added component image to cell (" + gridRow + "," + gridCol + ")");
                        } else {
                            displayMessage("DEBUG: No image found for component " + comp.getType() + " ID:" + comp.getId());
                        }
                    } else {
                        displayMessage("DEBUG: No component at (" + gameRow + "," + gameCol + ")");
                    }

                    shipGridPane.add(cell, gridCol, gridRow);
                }
            }
        }
        displayMessage("DEBUG: Ship grid refresh completed");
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

    /**
     * Displays opponent ships in the GUI
     */
    private void displayOpponentShips(Map<String, PlayerShipData> otherPlayersShips) {
        if (opponentShipsContainer == null) {
            displayError("Opponent ships container not found");
            return;
        }

        try {
            opponentShipsContainer.getChildren().clear();

            for (Map.Entry<String, PlayerShipData> entry : otherPlayersShips.entrySet()) {
                String playerNickname = entry.getKey();
                PlayerShipData shipData = entry.getValue();

                if (shipData != null) {
                    VBox shipContainer = createOpponentShipContainer(playerNickname, shipData);
                    opponentShipsContainer.getChildren().add(shipContainer);
                }
            }

            if (opponentShipsContainer.getChildren().isEmpty()) {
                displayMessage("DEBUG: No opponent ships to display");
            } else {
                displayMessage("DEBUG: Displayed " + opponentShipsContainer.getChildren().size() + " opponent ships");
            }

        } catch (Exception e) {
            displayError("Error displaying opponent ships: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Creates a container for a single opponent ship
     */
    private VBox createOpponentShipContainer(String playerNickname, PlayerShipData shipData) {
        VBox container = new VBox(5);
        container.setAlignment(javafx.geometry.Pos.CENTER);
        container.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); " +
                          "-fx-border-color: rgba(255, 255, 255, 0.3); " +
                          "-fx-border-width: 1; " +
                          "-fx-padding: 5;");

        // Player name label
        Label nameLabel = new Label(playerNickname);
        nameLabel.setStyle("-fx-font-weight: bold; -fx-text-fill: white; -fx-font-size: 12px;");
        container.getChildren().add(nameLabel);

        // Ship grid
        GridPane shipGrid = createCompactOpponentShipGrid(shipData);
        container.getChildren().add(shipGrid);

        return container;
    }

    /**
     * Creates a compact grid representation of an opponent ship (same as TUI)
     */
    private GridPane createCompactOpponentShipGrid(PlayerShipData shipData) {
        GridPane grid = new GridPane();
        grid.setHgap(1);
        grid.setVgap(1);
        grid.setAlignment(javafx.geometry.Pos.CENTER);

        ComponentData[][] shipGrid = shipData.getShipGrid();
        if (shipGrid == null) {
            shipGrid = new ComponentData[12][12];
        }

        // Create compact ship display (5x7 grid like TUI)
        for (int gameRow = 5; gameRow <= 9; gameRow++) {
            for (int gameCol = 4; gameCol <= 10; gameCol++) {
                if (isValidShipPosition(gameRow, gameCol)) {
                    StackPane cell = createCompactShipCell(gameRow, gameCol, shipGrid);
                    
                    // Convert game coordinates to grid coordinates
                    int gridCol = gameCol - 4;
                    int gridRow = gameRow - 5;
                    
                    grid.add(cell, gridCol, gridRow);
                }
            }
        }

        return grid;
    }

    /**
     * Creates a compact cell for opponent ship display
     */
    private StackPane createCompactShipCell(int gameRow, int gameCol, ComponentData[][] shipGrid) {
        StackPane cell = new StackPane();
        cell.setPrefSize(15, 15);
        cell.setMinSize(15, 15);
        cell.setMaxSize(15, 15);
        cell.setStyle("-fx-background-color: rgba(255, 255, 255, 0.1); " +
                     "-fx-border-color: rgba(255, 255, 255, 0.2); " +
                     "-fx-border-width: 0.5;");

        // Get component from ship grid
        ComponentData component = null;
        if (gameRow < shipGrid.length && gameCol < shipGrid[gameRow].length) {
            component = shipGrid[gameRow][gameCol];
        }

        if (component != null) {
            // Create a small label with component symbol
            Label componentLabel = new Label(getCompactComponentSymbol(component));
            componentLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: white;");
            cell.getChildren().add(componentLabel);
        }

        return cell;
    }

    /**
     * Gets the compact symbol for a component (same as TUI)
     */
    private String getCompactComponentSymbol(ComponentData component) {
        if (component == null) return "◻️";

        String type = component.getType();
        if (type == null) return "◻️";

        return switch (type) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡";
            case "StructuralModules" -> "⚙";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            case "Empty" -> "📦";
            case "NotPlaceble" -> "◻️";
            default -> " ";
        };
    }

    /**
     * Clears the opponent ships display
     */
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
}