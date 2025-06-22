package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.List;
import java.util.Set;
import java.util.Timer;

import javafx.scene.Node;
import javafx.scene.control.*;
import org.example.Components.Component;
import org.example.Game;
import org.example.GameStartHelpers.ComponentLoader;
import org.example.GameStartHelpers.SetGame;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.Lobby.Lobby;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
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

    public static String SELECTED_COLOR_CACHE = null;
    String selectedColorCache = null;

    Timer autoRefreshTimer;

    private SetGame setGame;
    private List<Component> availableComponents;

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
        if (!isInitialized) return;

        String propertyName = evt.getPropertyName();

        try {
            switch (propertyName) {
                case "gameState":
                    if (game != null && game.getCurrState() != null) {
                        String newState = game.getCurrState().stateToString();
                        displayMessage("Game state changed to: " + newState);

                        if (newState.toLowerCase().contains("ship") && newState.toLowerCase().contains("building")) {
                            Platform.runLater(() -> showShipBuilding());
                        }
                    }
                    updateGameView();
                    break;
                case "tuiMessage":
                    String message = "" + evt.getNewValue();
                    displayMessage(message);

                    if (message.contains("started the Game!")) {
                        Platform.runLater(() -> {
                            new Thread(() -> {
                                try {
                                    Thread.sleep(1000);
                                    if (game != null && game.getCurrState() != null) {
                                        String state = game.getCurrState().stateToString();
                                        if (state.toLowerCase().contains("ship") && state.toLowerCase().contains("building")) {
                                            Platform.runLater(() -> showShipBuilding());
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

                    displayMessage("Entering ship building phase...");

                } catch (IOException e) {
                    displayError("Error loading ship building screen: " + e.getMessage());
                    e.printStackTrace();
                }
            });
        }
    }
    public void initializeShipBuildingGrid() {
        if (gridPane != null) {
            try {
                if (setGame == null) {
                    setGame = new SetGame();
                    availableComponents = setGame.getAllComponents();
                    displayMessage("Loaded " + availableComponents.size() + " components from JSON files");
                }

                gridPane.getChildren().clear();

                for (int row = 0; row < 12; row++) {
                    for (int col = 0; col < 13; col++) {
                        StackPane cellContainer = new StackPane();
                        cellContainer.setPrefSize(40, 40);
                        cellContainer.setStyle("-fx-background-color: lightgray; -fx-border-color: black; -fx-border-width: 1;");

                        final int finalRow = row;
                        final int finalCol = col;
                        cellContainer.setOnMouseClicked(e -> handleGridCellClick(finalRow, finalCol));

                        gridPane.add(cellContainer, col, row);
                    }
                }

                populateGridWithSampleTiles();

                displayMessage("Ship building grid initialized (13x12) with " + availableComponents.size() + " available components");
            } catch (Exception e) {
                displayError("Error initializing ship building grid: " + e.getMessage());
                e.printStackTrace();
            }
        } else {
            displayError("GridPane not found - check FXML file");
        }
    }

    private void populateGridWithSampleTiles() {
        if (availableComponents == null || availableComponents.isEmpty()) {
            displayMessage("No components available to display");
            return;
        }

        try {
            int gridCols = 13;
            int numComponents = availableComponents.size();

            for (int i = 0; i < numComponents; i++) {
                Component component = availableComponents.get(i);
                int row = i / gridCols;
                int col = i % gridCols;

                if (row < 12) {
                    displayComponentInCell(row, col, component);
                } else {
                    break;
                }
            }

            displayMessage("Displayed " + Math.min(numComponents, 12 * gridCols) + " components in grid");
        } catch (Exception e) {
            displayError("Error populating grid with sample tiles: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void displayComponentInCell(int row, int col, Component component) {
        if (component == null) {
            return;
        }

        try {
            String imagePath = ComponentLoader.getComponentImagePath(component.getId());
            
            if (imagePath != null) {
                ImageView componentImage = ImageLoader.createImageView(imagePath, 38, 38);
                
                if (componentImage != null) {
                    for (Node node : gridPane.getChildren()) {
                        if (GridPane.getRowIndex(node) == row && GridPane.getColumnIndex(node) == col) {
                            if (node instanceof StackPane) {
                                StackPane cellContainer = (StackPane) node;
                                cellContainer.getChildren().clear();
                                cellContainer.getChildren().add(componentImage);

                                Tooltip tooltip = new Tooltip("Component: " + component.getClass().getSimpleName() + 
                                                           "\nID: " + component.getId());
                                Tooltip.install(cellContainer, tooltip);
                                
                                break;
                            }
                        }
                    }
                } else {
                    displayError("Failed to load image for component ID: " + component.getId());
                }
            } else {
                displayError("No image path found for component ID: " + component.getId());
            }
        } catch (Exception e) {
            displayError("Error displaying component in cell (" + row + "," + col + "): " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGridCellClick(int row, int col) {
        displayMessage("Clicked cell at row " + row + ", column " + col);
    }
}