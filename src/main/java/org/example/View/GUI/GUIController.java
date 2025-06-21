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
    private boolean userIsInteracting = false;
    private long lastUserInteractionTime = 0;
    private static final long USER_INTERACTION_COOLDOWN = 3000;

    // Auto-refresh timer for games list
    java.util.Timer autoRefreshTimer;
    private static final int AUTO_REFRESH_INTERVAL = 5000; // 5 secondi
    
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
        // Ferma l'auto-refresh quando si torna al menu principale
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
    
    /**
     * Mostra la schermata di creazione gioco
     */
    public void showCreateGame() {
        // Ferma l'auto-refresh quando si va alla creazione gioco
        stopAutoRefresh();
        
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

                    // Passa tutti i riferimenti
                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView;
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;
                    controller.serverIp = this.serverIp;
                    controller.setCurrentGameName(this.currentGameName);

                    Scene scene = new Scene(root, 600, 500);
                    primaryStage.setScene(scene);
                    primaryStage.setTitle("Galaxy Trucker - Join Game");

                    // Setup dei listener di debug
                    Platform.runLater(() -> {
                        controller.setupComboBoxDebugListeners();
                        controller.refreshAvailableGames();
                        // Non avviare l'auto-refresh per ora per evitare confusione
                        // controller.startAutoRefresh();
                    });

                } catch (IOException e) {
                    displayError("Error loading join game: " + e.getMessage());
                }
            });
        }
    }

    private void setupComboBoxDebugListeners() {
        if (gameComboBox != null) {
            // Listener per i cambiamenti di valore
            gameComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
                System.out.println("DEBUG: ComboBox value changed from '" + oldValue + "' to '" + newValue + "'");
            });

            // Listener per i cambiamenti di selezione
            gameComboBox.getSelectionModel().selectedItemProperty().addListener((observable, oldValue, newValue) -> {
                System.out.println("DEBUG: ComboBox selection changed from '" + oldValue + "' to '" + newValue + "'");
            });

            // Listener per l'azione (quando l'utente sceglie un item)
            gameComboBox.setOnAction(event -> {
                System.out.println("DEBUG: ComboBox action triggered, selected: " + gameComboBox.getValue());
            });
        }
    }
    
    /**
     * Mostra la schermata di attesa
     */
    public void showWaitingRoom() {
        stopAutoRefresh();

        System.out.println("DEBUG: showWaitingRoom called with currentGameName: " + currentGameName);

        if (primaryStage != null) {
            Platform.runLater(() -> {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/waiting_room.fxml"));
                    Parent root = loader.load();
                    GUIController controller = loader.getController();
                    controller.setPrimaryStage(primaryStage);

                    // Trasferisci TUTTI i dati necessari
                    controller.currentGameName = this.currentGameName;
                    controller.currentNickname = this.currentNickname;
                    controller.serverIp = this.serverIp;
                    controller.setCurrentGameName(this.currentGameName);
                    controller.setCurrentNickname(this.currentNickname);

                    // Passa i riferimenti di rete SENZA modificare la VirtualView
                    controller.serverStub = this.serverStub;
                    controller.virtualView = this.virtualView; // Usa la stessa VirtualView
                    controller.rmiClient = this.rmiClient;
                    controller.tcpClient = this.tcpClient;

                    System.out.println("DEBUG: Transferred to waiting room:");
                    System.out.println("DEBUG: - currentGameName: " + controller.getCurrentGameName());
                    System.out.println("DEBUG: - rmiClient initial game: " +
                            (controller.rmiClient != null ? controller.rmiClient.getInitialGameName() : "null"));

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
    
    // ==================== EVENT HANDLERS ====================
    
    /**
     * Gestisce il click sul bottone Back
     */
    @FXML
    private void handleBackToMain() {
        // Ferma l'auto-refresh quando si torna al menu principale
        stopAutoRefresh();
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
        System.out.println("DEBUG: validateJoinGameFields called");

        // Debug dettagliato del ComboBox
        if (gameComboBox != null) {
            System.out.println("DEBUG: gameComboBox items: " + gameComboBox.getItems());
            System.out.println("DEBUG: gameComboBox value: " + gameComboBox.getValue());
            System.out.println("DEBUG: gameComboBox selection model: " + gameComboBox.getSelectionModel().getSelectedItem());
            System.out.println("DEBUG: gameComboBox selected index: " + gameComboBox.getSelectionModel().getSelectedIndex());
        } else {
            System.out.println("DEBUG: gameComboBox is null!");
        }

        // Prova diversi modi per ottenere la selezione
        String selectedGame = null;

        if (gameComboBox != null) {
            // Metodo 1: getValue()
            selectedGame = gameComboBox.getValue();

            // Metodo 2: Se getValue() è null, prova getSelectedItem()
            if (selectedGame == null) {
                selectedGame = gameComboBox.getSelectionModel().getSelectedItem();
                System.out.println("DEBUG: Using selection model, got: " + selectedGame);
            }

            // Metodo 3: Se ancora null e c'è solo un gioco, selezionalo automaticamente
            if (selectedGame == null && gameComboBox.getItems().size() == 1) {
                selectedGame = gameComboBox.getItems().get(0);
                gameComboBox.setValue(selectedGame); // Imposta la selezione
                System.out.println("DEBUG: Auto-selected single game: " + selectedGame);
            }
        }

        if (selectedGame == null || selectedGame.trim().isEmpty()) {
            System.out.println("DEBUG: Game selection validation failed - no game selected");
            displayError("Please select a game from the dropdown list");

            // Se ci sono giochi disponibili, mostra un suggerimento
            if (gameComboBox != null && !gameComboBox.getItems().isEmpty()) {
                displayMessage("Available games: " + gameComboBox.getItems());
                displayMessage("Please click on the dropdown and select a game");
            }
            return false;
        }

        if (nicknameField == null || nicknameField.getText().trim().isEmpty()) {
            System.out.println("DEBUG: Nickname validation failed");
            displayError("Please enter a nickname");
            return false;
        }

        if (getSelectedColor() == null) {
            System.out.println("DEBUG: Color selection validation failed");
            displayError("Please select a color");
            return false;
        }

        System.out.println("DEBUG: All validations passed - selected game: " + selectedGame);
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
                
                // Verifica se il nome del gioco è già in uso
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
        System.out.println("DEBUG: handleConfirmJoin called");

        if (validateJoinGameFields()) {
            try {
                // Ottieni tutti i dati
                String selectedGame = getSelectedGameSafe();
                String nickname = nicknameField.getText().trim();
                String color = getSelectedColor();

                System.out.println("DEBUG: Final values - game: " + selectedGame + ", nickname: " + nickname);

                // Imposta i dati in TUTTI i posti possibili
                currentGameName = selectedGame;
                setCurrentGameName(selectedGame);
                currentNickname = nickname;
                setCurrentNickname(nickname);

                // IMPORTANTE: Imposta i dati nell'RMI client MULTIPLE volte per essere sicuri
                if (rmiClient != null) {
                    rmiClient.setInitialGameName(selectedGame);
                    rmiClient.setInitialNickname(nickname);

                    // Se RMI client ha un metodo per forzare i valori, usalo
                    System.out.println("DEBUG: RMI client initial game name: " + rmiClient.getInitialGameName());
                    System.out.println("DEBUG: RMI client initial nickname: " + rmiClient.getInitialNickname());
                }

                // Verifica che il gioco esista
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

                // NON cambiare schermata ancora - lascia che il server gestisca il flow
                // showWaitingRoom(); // Commenta questa riga temporaneamente

                // Avvia la connessione
                if (rmiClient != null) {
                    Thread clientThread = new Thread(() -> {
                        try {
                            System.out.println("DEBUG: RMI client starting with game: " + rmiClient.getInitialGameName());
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
            System.out.println("DEBUG: getSelectedGameSafe - gameComboBox is null");
            return currentGameName; // Fallback al currentGameName se ComboBox non disponibile
        }

        System.out.println("DEBUG: getSelectedGameSafe called");
        System.out.println("DEBUG: - getValue(): " + gameComboBox.getValue());
        System.out.println("DEBUG: - getSelectedItem(): " + gameComboBox.getSelectionModel().getSelectedItem());

        String selected = gameComboBox.getValue();

        if (selected == null) {
            selected = gameComboBox.getSelectionModel().getSelectedItem();
            System.out.println("DEBUG: Using selection model, got: " + selected);
        }

        if (selected == null && gameComboBox.getItems().size() == 1) {
            selected = gameComboBox.getItems().get(0);
            System.out.println("DEBUG: Using single available game: " + selected);
        }

        // Se ancora null, usa currentGameName come fallback
        if (selected == null) {
            selected = currentGameName;
            System.out.println("DEBUG: Using currentGameName as fallback: " + selected);
        }

        System.out.println("DEBUG: getSelectedGameSafe returning: " + selected);
        return selected;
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
        System.out.println("DEBUG: refreshAvailableGames called");

        if (gameComboBox != null) {
            // Salva la selezione corrente
            String currentSelection = gameComboBox.getValue();
            System.out.println("DEBUG: Current selection before refresh: " + currentSelection);

            gameComboBox.getItems().clear();

            try {
                if (serverStub != null) {
                    System.out.println("DEBUG: Calling getActiveGames()...");
                    java.util.Set<String> activeGames = serverStub.getActiveGames();
                    System.out.println("DEBUG: Got activeGames: " + activeGames);

                    if (activeGames != null && !activeGames.isEmpty()) {
                        Platform.runLater(() -> {
                            gameComboBox.getItems().addAll(activeGames);

                            // Ripristina la selezione se esiste ancora
                            if (currentSelection != null && activeGames.contains(currentSelection)) {
                                gameComboBox.setValue(currentSelection);
                                System.out.println("DEBUG: Restored selection: " + currentSelection);
                            }
                            // Se c'è solo un gioco, selezionalo automaticamente
                            else if (activeGames.size() == 1) {
                                String singleGame = activeGames.iterator().next();
                                gameComboBox.setValue(singleGame);
                                System.out.println("DEBUG: Auto-selected single game: " + singleGame);
                            }
                            // Se la selezione precedente non esiste più ma ci sono giochi, seleziona il primo
                            else if (currentSelection != null && !activeGames.contains(currentSelection)) {
                                String firstGame = activeGames.iterator().next();
                                gameComboBox.setValue(firstGame);
                                System.out.println("DEBUG: Previous selection gone, selected first available: " + firstGame);
                            }
                        });
                        displayMessage("Refreshed games list - Found " + activeGames.size() + " active games");
                    } else {
                        displayMessage("No active games found - Create a new game");
                    }
                } else {
                    System.err.println("DEBUG: serverStub is null!");
                    displayError("No connection to server");
                }
            } catch (Exception e) {
                System.err.println("DEBUG: Exception in refreshAvailableGames: " + e.getMessage());
                e.printStackTrace();
                displayError("Error refreshing games list: " + e.getMessage());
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
        System.out.println("DEBUG: getUserInput called with prompt: " + prompt);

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
            // Se non disponibile, usa currentGameName
            return currentGameName != null ? currentGameName : "NewGame";
        } else if (prompt.toLowerCase().contains("game")) {
            System.out.println("DEBUG: getUserInput for game - checking sources...");

            // Prima prova currentGameName
            if (currentGameName != null && !currentGameName.trim().isEmpty()) {
                System.out.println("DEBUG: getUserInput returning currentGameName: " + currentGameName);
                return currentGameName;
            }

            // Poi prova il ComboBox
            if (gameComboBox != null && gameComboBox.getValue() != null) {
                String selected = gameComboBox.getValue();
                System.out.println("DEBUG: getUserInput returning ComboBox value: " + selected);
                return selected;
            }

            // Se ancora niente, prova getSelectedGameSafe
            try {
                String selected = getSelectedGameSafe();
                if (selected != null && !selected.trim().isEmpty()) {
                    System.out.println("DEBUG: getUserInput returning getSelectedGameSafe: " + selected);
                    return selected;
                }
            } catch (Exception e) {
                System.err.println("Error in getUserInput calling getSelectedGameSafe: " + e.getMessage());
            }

            // IMPORTANTE: NON restituire un default fisso, ma null o empty
            System.err.println("DEBUG: getUserInput for game - no valid selection found!");
            return null; // Invece di "Game1"
        } else if (prompt.toLowerCase().contains("nickname")) {
            if (nicknameField != null) {
                return nicknameField.getText().trim();
            }
            return currentNickname != null ? currentNickname : "Player";
        }

        // Se nessun campo corrisponde, restituisci null invece di un default
        displayError("Unhandled input prompt: " + prompt);
        return null;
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
    
    /**
     * Avvia il timer di auto-refresh per la lista dei giochi
     */
    private void startAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
        }

        autoRefreshTimer = new java.util.Timer(true);
        autoRefreshTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            @Override
            public void run() {
                Platform.runLater(() -> {
                    try {
                        // Non fare refresh se l'utente sta interagendo
                        long currentTime = System.currentTimeMillis();
                        if (currentTime - lastUserInteractionTime < USER_INTERACTION_COOLDOWN) {
                            System.out.println("DEBUG: Skipping auto-refresh - user recently interacted");
                            return;
                        }

                        if (gameComboBox != null && serverStub != null && !userIsInteracting) {
                            System.out.println("DEBUG: Auto-refresh executing...");
                            refreshAvailableGames();
                        }
                    } catch (Exception e) {
                        // Ignora errori di auto-refresh per non disturbare l'utente
                        System.err.println("Auto-refresh error: " + e.getMessage());
                    }
                });
            }
        }, AUTO_REFRESH_INTERVAL, AUTO_REFRESH_INTERVAL);
    }


    /**
     * Ferma il timer di auto-refresh
     */
    private void stopAutoRefresh() {
        if (autoRefreshTimer != null) {
            autoRefreshTimer.cancel();
            autoRefreshTimer = null;
        }
    }
    
    /**
     * Metodo pubblico per fermare l'auto-refresh (usato dal GUIView)
     */
    public void cleanup() {
        stopAutoRefresh();
    }


}
