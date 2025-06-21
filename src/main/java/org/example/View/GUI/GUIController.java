package org.example.View.GUI;

import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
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
    @FXML private TextField gameNameField;
    @FXML private TextField nicknameField;
    @FXML private ToggleButton level1Button, level2Button;
    @FXML private ToggleButton players2Button, players3Button, players4Button;
    @FXML private ToggleButton redButton, blueButton, greenButton, yellowButton;
    @FXML private Button confirmButton, backButton;
    
    // Join Game elements
    @FXML private ComboBox<String> gameComboBox;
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
    private boolean isRemoteClient = false;
    private boolean isInitialized = false;
    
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
            displayMessage("Starting game creation process...");
            // La comunicazione con il server verrà gestita attraverso i metodi di input
            // quando il server li chiamerà
        } catch (Exception e) {
            displayError("Error starting game creation: " + e.getMessage());
        }
    }
    
    /**
     * Gestisce il click sul bottone Join Game
     */
    @FXML
    private void handleJoinGame() {
        try {
            displayMessage("Starting game join process...");
            // La comunicazione con il server verrà gestita attraverso i metodi di input
            // quando il server li chiamerà
        } catch (Exception e) {
            displayError("Error starting game join: " + e.getMessage());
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
        // TODO: Implementare la richiesta al server per ottenere i giochi disponibili
        if (gameComboBox != null) {
            gameComboBox.getItems().clear();
            gameComboBox.getItems().addAll("Game1", "Game2", "Game3"); // Placeholder
        }
    }
    
    /**
     * Aggiorna le informazioni nella waiting room
     */
    public void updateWaitingRoomInfo() {
        if (gameNameLabel != null && currentGameName != null) {
            gameNameLabel.setText("Game: " + currentGameName);
        }
        
        if (playerCountLabel != null) {
            playerCountLabel.setText("Players: 1/4"); // Placeholder
        }
        
        if (playersListView != null) {
            playersListView.getItems().clear();
            playersListView.getItems().addAll("Player1 (Red)", "Player2 (Blue)"); // Placeholder
        }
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
            
            // Mostra anche un alert
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText(error);
            alert.showAndWait();
        });
    }
    
    @Override
    public String getUserInput(String prompt) {
        // Implementa input reale dall'utente tramite dialog
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<String> result = new AtomicReference<>("localhost");
        
        Platform.runLater(() -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Input Required");
            dialog.setHeaderText(null);
            dialog.setContentText(prompt);
            
            Optional<String> input = dialog.showAndWait();
            result.set(input.orElse("localhost"));
            latch.countDown();
        });
        
        // Attendi che l'utente inserisca l'input
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "localhost";
        }
        
        return result.get();
    }
    
    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        // Implementa selezione reale dall'utente tramite dialog
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Integer> result = new AtomicReference<>(0);
        
        Platform.runLater(() -> {
            ChoiceDialog<String> dialog = new ChoiceDialog<>(options.get(0), options);
            dialog.setTitle("Selection Required");
            dialog.setHeaderText(null);
            dialog.setContentText(prompt);
            
            Optional<String> choice = dialog.showAndWait();
            if (choice.isPresent()) {
                result.set(options.indexOf(choice.get()));
            } else {
                result.set(0); // Default al primo
            }
            latch.countDown();
        });
        
        // Attendi che l'utente faccia la selezione
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 0;
        }
        
        return result.get();
    }
    
    @Override
    public int getIntInput(String prompt) {
        // Implementa input numerico reale dall'utente tramite dialog
        CountDownLatch latch = new CountDownLatch(1);
        AtomicReference<Integer> result = new AtomicReference<>(1);
        
        Platform.runLater(() -> {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Numeric Input Required");
            dialog.setHeaderText(null);
            dialog.setContentText(prompt);
            
            Optional<String> input = dialog.showAndWait();
            if (input.isPresent()) {
                try {
                    result.set(Integer.parseInt(input.get()));
                } catch (NumberFormatException e) {
                    result.set(1); // Default
                }
            } else {
                result.set(1); // Default
            }
            latch.countDown();
        });
        
        // Attendi che l'utente inserisca l'input
        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return 1;
        }
        
        return result.get();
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
                    break;
                case "tuiMessage":
                    displayMessage("" + evt.getNewValue());
                    break;
                case "playerAction":
                    handlePlayerAction(evt);
                    break;
                case "shipUpdated":
                    handleShipUpdated(evt);
                    break;
                case "componentsUpdated":
                    displayMessage("Available components updated");
                    break;
                default:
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
}
