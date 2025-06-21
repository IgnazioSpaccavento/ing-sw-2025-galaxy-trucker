package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.stage.Stage;

/**
 * Controller principale per la GUI di Galaxy Trucker
 * Gestisce tutte le schermate e la comunicazione con il server
 * Implementa ViewController per essere compatibile con l'architettura esistente
 */
public class GUIController implements ViewController, PropertyChangeListener {
    
    // ==================== FXML ELEMENTS ====================
    
    // Main Menu elements
    @FXML private TextField serverIpField;
    @FXML private Button createGameButton;
    @FXML private Button joinGameButton;
    @FXML private TextArea messageArea;
    
    // Create Game elements
    @FXML public TextField gameNameField;
    @FXML public TextField nicknameField;
    @FXML public ToggleButton level1Button, level2Button;
    @FXML public ToggleButton players2Button, players3Button, players4Button;
    @FXML public ToggleButton redButton, blueButton, greenButton, yellowButton;
    @FXML private Button confirmButton, backButton;
    
    // Join Game elements
    @FXML public ComboBox<String> gameComboBox;
    @FXML private Button refreshButton;
    
    // Waiting Room elements
    @FXML private Label gameNameLabel, playerCountLabel;
    @FXML private ListView<String> playersListView;
    @FXML private TextArea chatArea;
    @FXML private TextField chatInputField;
    @FXML private Button sendChatButton, startGameButton;
    
    // ==================== STATE VARIABLES ====================
    
    private Stage primaryStage;
    
    // Game state
    private Game game;
    private Player player;
    private String serverIp = "localhost";
    private String currentGameName;
    private String currentNickname;
    private boolean isRemoteClient = false;
    private boolean isInitialized = false;
    private String currentInputRequest = ""; // Aggiungo stato per la richiesta
    public int selectedMode = 0; // 0 = join, 1 = create
    
    // Server communication
    public org.example.Network.Server.VirtualServer serverStub;
    public org.example.Network.Client.VirtualView virtualView;
    public org.example.Network.Client.RMIClient rmiClient;
    public org.example.Network.Client.TCPClient tcpClient;
    
    // ==================== INITIALIZATION ====================
    
    /**
     * Metodo di inizializzazione chiamato automaticamente da JavaFX
     * Configura i controlli e mostra messaggio di benvenuto
     */
    @FXML
    public void initialize() {
        try {
            setupToggleButtonGroups();
            displayMessage("GUI initialized successfully");
        } catch (Exception e) {
            displayError("Failed to initialize GUI: " + e.getMessage());
        }
    }
    
    /**
     * Imposta il primary stage per il controller
     */
    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }
    
    /**
     * Configura i gruppi di ToggleButton per assicurarsi che solo uno sia selezionato per gruppo
     */
    private void setupToggleButtonGroups() {
        // Level buttons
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
        
        // Players buttons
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
        
        // Color buttons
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
    
    // ==================== SCENE MANAGEMENT ====================
    
    /**
     * Mostra la schermata principale
     */
    public void showMainMenu() {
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
    
    /**
     * Mostra la schermata di creazione gioco
     */
    public void showCreateGame() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/create_game.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);
                    
                    // Passa i riferimenti al nuovo controller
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
    
    /**
     * Mostra la schermata di join gioco
     */
    public void showJoinGame() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/join_game.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);
                    
                    // Passa i riferimenti al nuovo controller
                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;
                    controller.setCurrentGameName(this.currentGameName);
                    
                    Scene scene = new Scene(root, 600, 500);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Join Game");
                    
                    // Aggiorna la lista dei giochi disponibili
                    controller.refreshAvailableGames();
                } catch (IOException e) {
                    displayError("Error loading join game: " + e.getMessage());
                }
            });
        }
    }
    
    /**
     * Mostra la schermata di attesa
     */
    public void showWaitingRoom() {
        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/waiting_room.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);
                    controller.currentGameName = this.currentGameName;
                    
                    // Passa i riferimenti al nuovo controller
                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;
                    
                    Scene scene = new Scene(root, 600, 700);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Waiting Room");
                    
                    controller.updateWaitingRoomInfo();
                } catch (IOException e) {
                    displayError("Error loading waiting room: " + e.getMessage());
                }
            });
        }
    }
    
    // ==================== EVENT HANDLERS ====================
    
    /**
     * Gestisce il click sul bottone Back
     */
    @FXML
    private void handleBackToMain() {
        showMainMenu();
    }
    
    /**
     * Gestisce il click sul bottone Create Game
     */
    @FXML
    private void handleCreateGame() {
        try {
            // Ottieni l'IP del server dal campo
            if (serverIpField != null) {
                serverIp = serverIpField.getText().trim();
                if (serverIp.isEmpty()) {
                    serverIp = "localhost";
                }
            }
            
            // Imposta la modalità per la creazione
            selectedMode = 1;
            
            displayMessage("Opening create game form...");
            // Mostra la schermata di creazione gioco
            showCreateGame();
        } catch (Exception e) {
            displayError("Error opening create game form: " + e.getMessage());
        }
    }
    
    /**
     * Gestisce il click sul bottone Join Game
     */
    @FXML
    private void handleJoinGame() {
        try {
            // Ottieni l'IP del server dal campo
            if (serverIpField != null) {
                serverIp = serverIpField.getText().trim();
                if (serverIp.isEmpty()) {
                    serverIp = "localhost";
                }
            }
            
            // Imposta la modalità per il join
            selectedMode = 0;
            
            displayMessage("Opening join game form...");
            // Mostra la schermata di join gioco
            showJoinGame();
        } catch (Exception e) {
            displayError("Error opening join game form: " + e.getMessage());
        }
    }
    
    /**
     * Gestisce il click sul bottone Refresh
     */
    @FXML
    private void handleRefreshGames() {
        refreshAvailableGames();
    }
    
    /**
     * Gestisce il click sul bottone Start Game
     */
    @FXML
    private void handleStartGame() {
        try {
            // TODO: Implementare l'avvio del gioco
            displayMessage("Starting game...");
            
            // Per ora, mostra un messaggio
            displayMessage("Game started! (Game view will be implemented next)");
            
        } catch (Exception e) {
            displayError("Error starting game: " + e.getMessage());
        }
    }
    
    /**
     * Gestisce l'invio di messaggi chat
     */
    @FXML
    private void handleSendChat() {
        try {
            String message = chatInputField.getText().trim();
            if (!message.isEmpty()) {
                // TODO: Implementare l'invio del messaggio al server
                displayMessage("Chat: " + message);
                chatInputField.clear();
            }
        } catch (Exception e) {
            displayError("Error sending chat message: " + e.getMessage());
        }
    }
    
    // ==================== INPUT HANDLING ====================
    
    // ==================== VALIDATION METHODS ====================
    
    /**
     * Valida i campi per la creazione del gioco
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
     * Valida i campi per il join del gioco
     */
    private boolean validateJoinGameFields() {
        if (gameComboBox.getValue() == null) {
            displayError("Please select a game");
            return false;
        }
        
        if (nicknameField.getText().trim().isEmpty()) {
            displayError("Please enter a nickname");
            return false;
        }
        
        if (getSelectedColor() == null) {
            displayError("Please select a color");
            return false;
        }
        
        return true;
    }
    
    /**
     * Gestisce la conferma del form di creazione gioco
     */
    @FXML
    private void handleConfirmCreate() {
        System.out.println("DEBUG: handleConfirmCreate() called");
        if (validateCreateGameFields()) {
            System.out.println("DEBUG: Validation passed, proceeding with game creation");
            try {
                // Ottieni i dati dal form
                String gameName = gameNameField.getText().trim();
                String nickname = nicknameField.getText().trim();
                int level = getSelectedLevel();
                int players = getSelectedPlayers();
                String color = getSelectedColor();
                
                // Salva i dati per l'uso futuro
                currentGameName = gameName;
                currentNickname = nickname;
                setCurrentGameName(gameName);
                setCurrentNickname(nickname);
                if (rmiClient != null) {
                    rmiClient.setInitialGameName(gameName);
                    rmiClient.setInitialNickname(nickname);
                }
                
                displayMessage("Creating game: " + gameName + " with " + players + " players, level " + level);
                displayMessage("Connecting to server...");
                
                // Avvia la connessione RMI se disponibile
                System.out.println("DEBUG: rmiClient is " + (rmiClient != null ? "not null" : "null"));
                if (rmiClient != null) {
                    System.out.println("DEBUG: Starting RMIClient thread...");
                    Thread clientThread = new Thread(() -> {
                        try {
                            System.out.println("DEBUG: RMIClient.run() called");
                            rmiClient.run();
                            System.out.println("DEBUG: RMIClient.run() completed");
                        } catch (Exception e) {
                            System.err.println("DEBUG: RMIClient error: " + e.getMessage());
                            e.printStackTrace();
                            displayError("Client error: " + e.getMessage());
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                    System.out.println("DEBUG: RMIClient thread started");
                } else if (tcpClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            tcpClient.run();
                        } catch (Exception e) {
                            displayError("Client error: " + e.getMessage());
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                }
                
                // Mostra la waiting room
                showWaitingRoom();
                
            } catch (Exception e) {
                displayError("Error creating game: " + e.getMessage());
            }
        }
    }
    
    /**
     * Gestisce la conferma del form di join gioco
     */
    @FXML
    private void handleConfirmJoin() {
        if (validateJoinGameFields()) {
            try {
                // Ottieni i dati dal form
                String selectedGame = gameComboBox.getValue();
                String nickname = nicknameField.getText().trim();
                String color = getSelectedColor();
                
                // Salva i dati per l'uso futuro
                currentGameName = selectedGame;
                
                displayMessage("Joining game: " + selectedGame + " as " + nickname);
                displayMessage("Connecting to server...");
                
                // Avvia la connessione RMI se disponibile
                if (rmiClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            rmiClient.run();
                        } catch (Exception e) {
                            displayError("Client error: " + e.getMessage());
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                } else if (tcpClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            tcpClient.run();
                        } catch (Exception e) {
                            displayError("Client error: " + e.getMessage());
                        }
                    });
                    clientThread.setDaemon(true);
                    clientThread.start();
                }
                
                // Mostra la waiting room
                showWaitingRoom();
                
            } catch (Exception e) {
                displayError("Error joining game: " + e.getMessage());
            }
        }
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Ottiene il livello selezionato
     */
    private int getSelectedLevel() {
        if (level1Button != null && level1Button.isSelected()) return 1;
        if (level2Button != null && level2Button.isSelected()) return 2;
        return -1;
    }
    
    /**
     * Ottiene il numero di giocatori selezionato
     */
    private int getSelectedPlayers() {
        if (players2Button != null && players2Button.isSelected()) return 2;
        if (players3Button != null && players3Button.isSelected()) return 3;
        if (players4Button != null && players4Button.isSelected()) return 4;
        return -1;
    }
    
    /**
     * Ottiene il colore selezionato
     */
    private String getSelectedColor() {
        if (redButton != null && redButton.isSelected()) return "red";
        if (blueButton != null && blueButton.isSelected()) return "blue";
        if (greenButton != null && greenButton.isSelected()) return "green";
        if (yellowButton != null && yellowButton.isSelected()) return "yellow";
        return null;
    }
    
    /**
     * Aggiorna la lista dei giochi disponibili
     */
    public void refreshAvailableGames() {
        if (gameComboBox != null) {
            gameComboBox.getItems().clear();
            
            if (serverStub != null) {
                try {
                    java.util.Set<String> activeGames = serverStub.getActiveGames();
                    gameComboBox.getItems().addAll(activeGames);
                    displayMessage("Found " + activeGames.size() + " active games");
                } catch (Exception e) {
                    displayError("Failed to get active games: " + e.getMessage());
                }
            } else {
                displayMessage("Server not connected - cannot refresh games");
            }
        }
    }
    
    /**
     * Aggiorna le informazioni nella waiting room
     */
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
    
    // ==================== ViewController IMPLEMENTATION ====================
    
    @Override
    public void setGameContext(Object game, Object player) {
        try {
            this.game = (Game) game;
            this.player = (Player) player;
            
            if (this.game != null && this.player != null) {
                // Aggiungi listener per i cambiamenti del gioco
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
        // Analizza il messaggio per capire il contesto della prossima richiesta di input
        if (message.toLowerCase().contains("select number of players")) {
            currentInputRequest = "num_players";
        } else if (message.toLowerCase().contains("select level")) {
            currentInputRequest = "level";
        } else {
            currentInputRequest = ""; // Resetta per altre richieste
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
        // Determina quale campo utilizzare in base al prompt
        if (prompt.toLowerCase().contains("server") || prompt.toLowerCase().contains("ip")) {
            // Usa il campo server IP dal main menu
            if (serverIpField != null) {
                String value = serverIpField.getText().trim();
                return value.isEmpty() ? "localhost" : value;
            }
            return serverIp; // Se il campo non è disponibile, restituisci il valore salvato
        } else if (prompt.toLowerCase().contains("game name")) {
            if (gameNameField != null) {
                return gameNameField.getText().trim();
            }
            return "NewGame"; // Default
        } else if (prompt.toLowerCase().contains("nickname")) {
            if (nicknameField != null) {
                return nicknameField.getText().trim();
            }
            return "Player"; // Default
        }
        
        // Se nessun campo corrisponde, restituisci un default invece di un popup
        displayError("Unhandled input prompt: " + prompt);
        return "default";
    }
    
    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        // Determina quale tipo di selezione utilizzare in base al prompt
        if (prompt.toLowerCase().contains("level")) {
            int level = getSelectedLevel();
            return (level != -1) ? level - 1 : 0; // Default a 0
        } else if (prompt.toLowerCase().contains("player") && prompt.toLowerCase().contains("number")) {
            int players = getSelectedPlayers();
            return (players != -1) ? players - 2 : 0; // Default a 0 (2 giocatori)
        } else if (prompt.toLowerCase().contains("color")) {
            String color = getSelectedColor();
            if (color != null) {
                return options.indexOf(color);
            }
            return 0; // Default a 0 (primo colore)
        } else if (prompt.toLowerCase().contains("game")) {
            if (gameComboBox != null && gameComboBox.getValue() != null) {
                String selectedGame = gameComboBox.getValue();
                int index = options.indexOf(selectedGame);
                return (index >= 0) ? index : 0;
            }
            return 0; // Default a 0 (primo gioco)
        } else if (prompt.toLowerCase().contains("mode")) {
            // Per la selezione della modalità, usa il valore dalla GUI
            // 0 = Join existing game, 1 = Create new game
            return selectedMode;
        }
        
        // Se nessun controllo corrisponde, restituisci 0 invece di un popup
        displayError("Unhandled selection prompt: " + prompt);
        return 0;
    }
    
    @Override
    public int getIntInput(String prompt) {
        String request = !currentInputRequest.isEmpty() ? currentInputRequest : prompt;
        
        if (request.toLowerCase().contains("level")) {
            int level = getSelectedLevel();
            return (level != -1) ? level : 1; // Default a 1
        } else if (request.toLowerCase().contains("num_players") || request.toLowerCase().contains("player")) {
            int players = getSelectedPlayers();
            return (players != -1) ? players : 2; // Default a 2
        }
        
        // Se nessun controllo corrisponde, restituisci 1 invece di un popup
        displayError("Unhandled integer input prompt: " + prompt);
        return 1;
    }
    
    @Override
    public void updateGameView() {
        // TODO: Implementare aggiornamento vista gioco
        displayMessage("Game view updated");
    }
    
    // ==================== PropertyChangeListener IMPLEMENTATION ====================
    
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!isInitialized) return;
        
        String propertyName = evt.getPropertyName();
        
        try {
            switch (propertyName) {
                case "gameState":
                    if (game != null && game.getCurrState() != null) {
                        displayMessage("Game state changed to: " + game.getCurrState().stateToString());
                    }
                    updateGameView(); // Aggiorna la vista generale
                    break;
                case "tuiMessage":
                    displayMessage("" + evt.getNewValue());
                    break;
                case "playerAction":
                    handlePlayerAction(evt);
                    updateWaitingRoomInfo(); // Aggiorna la lista giocatori
                    break;
                case "shipUpdated":
                    handleShipUpdated(evt);
                    break;
                case "componentsUpdated":
                    displayMessage("Available components updated");
                    break;
                default:
                    // Per sicurezza, aggiorniamo la waiting room per ogni altro evento
                    updateWaitingRoomInfo();
                    break;
            }
        } catch (Exception e) {
            displayError("Error handling property change event: " + e.getMessage());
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
    
    // ==================== STATIC METHODS ====================
    
    /**
     * Metodo statico per ottenere il controller principale
     * Usato dal ClientFactory
     */
    public static GUIController getController() {
        try {
            FXMLLoader loader = new FXMLLoader(GUIController.class.getResource("/main_menu.fxml"));
            Parent root = loader.load();
            return loader.getController();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load GUI controller", e);
        }
    }
    
    /**
     * Ottiene l'IP del server
     */
    public String getServerIp() {
        return serverIp;
    }
    
    /**
     * Ottiene il nome del gioco corrente
     */
    public String getCurrentGameName() {
        return currentGameName;
    }
    
    /**
     * Imposta il server stub per la comunicazione
     */
    public void setServerStub(org.example.Network.Server.VirtualServer stub) {
        this.serverStub = stub;
    }
    
    /**
     * Imposta la virtual view per la comunicazione
     */
    public void setVirtualView(org.example.Network.Client.VirtualView view) {
        this.virtualView = view;
    }
    
    /**
     * Imposta il client RMI per la comunicazione
     */
    public void setRMIClient(org.example.Network.Client.RMIClient client) {
        this.rmiClient = client;
    }
    
    /**
     * Imposta il client TCP per la comunicazione
     */
    public void setTCPClient(org.example.Network.Client.TCPClient client) {
        this.tcpClient = client;
    }
    
    /**
     * Imposta il nome del gioco corrente
     */
    public void setCurrentGameName(String gameName) {
        this.currentGameName = gameName;
    }
    
    /**
     * Ottiene il nickname corrente
     */
    public String getCurrentNickname() {
        return currentNickname;
    }
    
    /**
     * Imposta il nickname corrente
     */
    public void setCurrentNickname(String nickname) {
        this.currentNickname = nickname;
    }
}
