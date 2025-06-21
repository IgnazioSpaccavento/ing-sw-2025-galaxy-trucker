package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;

import org.example.Components.Component;
import org.example.Game;
import org.example.GameStartHelpers.ComponentLoader;
import org.example.GameStartHelpers.SetGame;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.Tooltip;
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

    private Stage primaryStage;

    private Game game;
    private Player player;
    private String serverIp = "localhost";
    private String currentGameName;
    private String currentNickname;
    private boolean isInitialized = false;
    private String currentInputRequest = "";
    public int selectedMode = 0;

    public org.example.Network.Server.VirtualServer serverStub;
    public org.example.Network.Client.VirtualView virtualView;
    public org.example.Network.Client.RMIClient rmiClient;
    public org.example.Network.Client.TCPClient tcpClient;
    private boolean userIsInteracting = false;
    private long lastUserInteractionTime = 0;
    private static final long USER_INTERACTION_COOLDOWN = 3000;

    private static String tempColorCache = null;
    private static String tempGameName = null;
    private static String tempNickname = null;

    public static String SELECTED_COLOR_CACHE = null;
    String selectedColorCache = null;

    java.util.Timer autoRefreshTimer;

    private SetGame setGame;
    private List<Component> availableComponents;

    @FXML
    public void initialize() {
        try {
            setupToggleButtonGroups();
            setupGameComboBoxListener();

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
            displayMessage("GUI initialized successfully");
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
                    primaryStage.setTitle("Galaxy Trucker - Create Game");
                } catch (IOException e) {
                    displayError("Error loading create game: " + e.getMessage());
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
                            java.rmi.registry.Registry registry = java.rmi.registry.LocateRegistry.getRegistry(serverIp, 1099);
                            serverStub = (org.example.Network.Server.VirtualServer) registry.lookup("GameServer");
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
            updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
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
                java.util.Set<String> availableColors = serverStub.getAvailableColors(selectedGame);

                updateAvailableColors(availableColors);

                if (availableColors.size() < 4) {
                    int usedColors = 4 - availableColors.size();
                    displayMessage("Some colors are already taken (" + usedColors + " unavailable)");
                }
            } else {
                updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
            }

        } catch (Exception e) {
            System.err.println("Error refreshing available colors: " + e.getMessage());
            e.printStackTrace();
            updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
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
        try {
            if (serverIpField != null) {
                serverIp = serverIpField.getText().trim();
                if (serverIp.isEmpty()) {
                    serverIp = "localhost";
                }
            }
            selectedMode = 1;

            displayMessage("Opening create game form...");
            showCreateGame();
        } catch (Exception e) {
            displayError("Error opening create game form: " + e.getMessage());
        }
    }

    @FXML
    private void handleJoinGame() {
        try {
            if (serverIpField != null) {
                serverIp = serverIpField.getText().trim();
                if (serverIp.isEmpty()) {
                    serverIp = "localhost";
                }
            }

            selectedMode = 0;

            displayMessage("Opening join game form...");
            showJoinGame();
        } catch (Exception e) {
            displayError("Error opening join game form: " + e.getMessage());
        }
    }

    @FXML
    private void handleRefreshGames() {
        refreshAvailableGames();
    }

    @FXML
    private void handleStartGame() {
        try {
            displayMessage("Starting game...");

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
        String selectedGame = null;

        if (gameComboBox != null) {
            selectedGame = gameComboBox.getValue();

            if (selectedGame == null) {
                selectedGame = gameComboBox.getSelectionModel().getSelectedItem();
            }

            if (selectedGame == null && gameComboBox.getItems().size() == 1) {
                selectedGame = gameComboBox.getItems().get(0);
                gameComboBox.setValue(selectedGame);
            }
        }

        if (selectedGame == null || selectedGame.trim().isEmpty()) {
            displayError("Please select a game from the dropdown list");

            if (gameComboBox != null && !gameComboBox.getItems().isEmpty()) {
                displayMessage("Available games: " + gameComboBox.getItems());
                displayMessage("Please click on the dropdown and select a game");
            }
            return false;
        }

        if (nicknameField == null || nicknameField.getText().trim().isEmpty()) {
            displayError("Please enter a nickname");
            return false;
        }

        if (getSelectedColor() == null) {
            displayError("Please select a color");
            return false;
        }
        return true;
    }

    @FXML
    private void handleConfirmCreate() {
        if (validateCreateGameFields()) {
            try {
                String gameName = gameNameField.getText().trim();
                String nickname = nicknameField.getText().trim();
                int level = getSelectedLevel();
                int players = getSelectedPlayers();
                String color = getSelectedColor();

                SELECTED_COLOR_CACHE = color;
                setSelectedColor(color);

                try {
                    if (serverStub != null) {
                        java.util.Set<String> activeGames = serverStub.getActiveGames();
                        if (activeGames != null && activeGames.contains(gameName)) {
                            displayError("Game name '" + gameName + "' is already taken! Please choose a different name.");
                            return;
                        }
                    }
                } catch (Exception e) {
                    displayError("Error checking game name availability: " + e.getMessage());
                    return;
                }

                currentGameName = gameName;
                currentNickname = nickname;
                setCurrentGameName(gameName);
                setCurrentNickname(nickname);
                if (rmiClient != null) {
                    rmiClient.setInitialGameName(gameName);
                    rmiClient.setInitialNickname(nickname);
                }

                displayMessage("Creating game: " + gameName + " with " + players + " players, level " + level + ", color: " + color);
                displayMessage("Connecting to server...");

                if (rmiClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            rmiClient.run();
                        } catch (Exception e) {
                            e.printStackTrace();
                            Platform.runLater(() -> displayError("Client error: " + e.getMessage()));
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                } else if (tcpClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            tcpClient.run();
                        } catch (Exception e) {
                            Platform.runLater(() -> displayError("Client error: " + e.getMessage()));
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                }
                showWaitingRoom();

            } catch (Exception e) {
                displayError("Error creating game: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleConfirmJoin() {

        if (validateJoinGameFields()) {
            try {
                String selectedGame = getSelectedGameSafe();
                String nickname = nicknameField.getText().trim();
                currentGameName = selectedGame;
                setCurrentGameName(selectedGame);
                currentNickname = nickname;
                setCurrentNickname(nickname);

                if (rmiClient != null) {
                    rmiClient.setInitialGameName(selectedGame);
                    rmiClient.setInitialNickname(nickname);
                }

                try {
                    if (serverStub != null) {
                        java.util.Set<String> activeGames = serverStub.getActiveGames();
                        if (activeGames == null || !activeGames.contains(selectedGame)) {
                            displayError("Game '" + selectedGame + "' no longer exists!");
                            return;
                        }
                    }
                } catch (Exception e) {
                    displayError("Error verifying game existence: " + e.getMessage());
                    return;
                }

                displayMessage("Joining game: " + selectedGame + " as " + nickname);

                if (rmiClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            rmiClient.run();
                        } catch (Exception e) {
                            Platform.runLater(() -> displayError("Client error: " + e.getMessage()));
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                }

            } catch (Exception e) {
                displayError("Error joining game: " + e.getMessage());
            }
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
        if (level1Button != null && level1Button.isSelected()) return 1;
        if (level2Button != null && level2Button.isSelected()) return 2;
        return -1;
    }

    private int getSelectedPlayers() {
        if (players2Button != null && players2Button.isSelected()) return 2;
        if (players3Button != null && players3Button.isSelected()) return 3;
        if (players4Button != null && players4Button.isSelected()) return 4;
        return -1;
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
                    java.util.Set<String> activeGames = serverStub.getActiveGames();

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
                        updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
                    }
                } else {
                    displayError("No connection to server");
                    updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
                }
            } catch (Exception e) {
                e.printStackTrace();
                displayError("Error refreshing games list: " + e.getMessage());
                updateAvailableColors(java.util.Set.of("r", "g", "b", "y"));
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
                messageArea.setVisible(true);
                messageArea.appendText(message + "\n");
            }
            System.out.println("GUI Message: " + message);
        });
    }

    @Override
    public void displayError(String error) {
        Platform.runLater(() -> {
            if (messageArea != null) {
                messageArea.setVisible(true);
                messageArea.appendText("ERROR: " + error + "\n");
            }
            System.err.println("GUI Error: " + error);
        });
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

    public void setServerStub(org.example.Network.Server.VirtualServer stub) {
        this.serverStub = stub;
    }

    public void setVirtualView(org.example.Network.Client.VirtualView view) {
        this.virtualView = view;
    }

    public void setRMIClient(org.example.Network.Client.RMIClient client) {
        this.rmiClient = client;
    }

    public void setTCPClient(org.example.Network.Client.TCPClient client) {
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

    public void updateAvailableColors(java.util.Set<String> availableColors) {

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
                    for (javafx.scene.Node node : gridPane.getChildren()) {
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