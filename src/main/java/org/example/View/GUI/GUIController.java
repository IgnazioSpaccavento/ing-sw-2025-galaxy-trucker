package org.example.View.GUI;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.View.ViewController;

import java.beans.PropertyChangeEvent;
import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class GUIController implements ViewController, Initializable {

    // Componenti FXML
    @FXML private HBox modeSelectionBox;
    @FXML private VBox createGameBox;
    @FXML private VBox joinGameBox;
    @FXML private VBox gameDetailsBox;
    @FXML private TextField gameNameField;
    @FXML private ComboBox<String> numPlayersCombo;
    @FXML private TextField nicknameField;
    @FXML private ComboBox<String> colorCombo;
    @FXML private ComboBox<String> levelCombo;
    @FXML private ComboBox<String> availableGamesCombo;
    @FXML private Label gameDetailsLabel;
    @FXML private TextField joinNicknameField;
    @FXML private ComboBox<String> joinColorCombo;
    @FXML private TextField serverIpField; // Aggiunto il campo IP
    @FXML private ImageView background;
    @FXML private Label statusLabel;

    private Stage stage;
    private final List<String> allColors = List.of("RED", "BLUE", "GREEN", "YELLOW");

    // Variabili per salvare i dati dall'interfaccia FXML
    private volatile String savedNickname;
    private volatile String savedColor;
    private volatile String savedLevel;
    private volatile String savedGameName;
    private volatile String savedNumPlayers;
    private volatile String savedServerIp; // Aggiunta variabile per IP
    private volatile boolean creatingGame = false;
    private volatile boolean setupComplete = false;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        System.out.println("=== initialize() called on controller: " + this.hashCode() + " ===");

        if (colorCombo != null) {
            colorCombo.setItems(FXCollections.observableArrayList(allColors));
        }
        if (joinColorCombo != null) {
            joinColorCombo.setItems(FXCollections.observableArrayList(allColors));
        }
        if (levelCombo != null) {
            levelCombo.setItems(FXCollections.observableArrayList("1", "2", "Test flight"));
        }
        if (numPlayersCombo != null) {
            numPlayersCombo.setItems(FXCollections.observableArrayList("2", "3", "4"));
            numPlayersCombo.setValue("2");
        }
        // Imposta un valore di default per il server IP
        if (serverIpField != null) {
            serverIpField.setText("localhost");
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    // === IMPLEMENTAZIONE VIEWCONTROLLER (come il controller originale) ===

    @Override
    public void displayMessage(String message) {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(message);
                statusLabel.setVisible(true);
            }
        });
    }

    @Override
    public void displayError(String error) {
        Platform.runLater(() -> {
            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("ERROR: " + error);
            if (stage != null) {
                alert.initOwner(stage);
            }
            alert.show();
        });
    }

    @Override
    public String getUserInput(String prompt) {
        System.out.println("getUserInput: " + prompt);

        // Se è per il server IP, prendi il valore dal campo di testo
        if (prompt.toLowerCase().contains("server") || prompt.toLowerCase().contains("ip")) {
            String serverIp = getFieldValue(serverIpField);
            if (serverIp.isEmpty()) {
                serverIp = "localhost"; // Valore di default
            }
            savedServerIp = serverIp;
            System.out.println("Returning server IP from field: " + serverIp);
            return serverIp;
        }

        // Se è per il nickname e abbiamo il dato dalla GUI
        if (prompt.toLowerCase().contains("nickname") && savedNickname != null && !savedNickname.isEmpty()) {
            System.out.println("Returning saved nickname: " + savedNickname);
            return savedNickname;
        }

        // Se è per il nome del gioco
        if (prompt.toLowerCase().contains("game") && prompt.toLowerCase().contains("name") && savedGameName != null) {
            System.out.println("Returning saved game name: " + savedGameName);
            return savedGameName;
        }

        // Se è per il numero di giocatori
        if ((prompt.toLowerCase().contains("player") || prompt.toLowerCase().contains("number")) && savedNumPlayers != null) {
            System.out.println("Returning saved num players: " + savedNumPlayers);
            return savedNumPlayers;
        }

        // Se è per il livello
        if (prompt.toLowerCase().contains("level") && savedLevel != null) {
            System.out.println("Returning saved level: " + savedLevel);
            return savedLevel;
        }

        // Per tutto il resto, mostra dialog
        return showInputDialog(prompt);
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        System.out.println("selectFromOptions: " + prompt + " - Options: " + options);

        // Se è per la modalità (create/join)
        if (prompt.toLowerCase().contains("mode") || prompt.toLowerCase().contains("create") || prompt.toLowerCase().contains("join")) {
            // Aspetta che l'utente scelga nell'interfaccia
            if (!setupComplete) {
                Platform.runLater(() -> displayMessage("Please choose Create or Join a game"));
                waitForSetup();
            }
            int result = creatingGame ? 1 : 0; // 1 = Create, 0 = Join
            System.out.println("Returning mode: " + (creatingGame ? "CREATE" : "JOIN"));
            return result;
        }

        // Se è per il colore e abbiamo il dato dalla GUI
        if (prompt.toLowerCase().contains("color") && savedColor != null && !savedColor.isEmpty()) {
            for (int i = 0; i < options.size(); i++) {
                if (options.get(i).equalsIgnoreCase(savedColor)) {
                    System.out.println("Returning saved color: " + savedColor + " at index " + i);
                    return i;
                }
            }
        }

        // Per tutto il resto, mostra dialog
        return showChoiceDialog(prompt, options);
    }

    private void waitForSetup() {
        System.out.println("=== waitForSetup() START ===");
        System.out.println("Controller instance: " + this.hashCode());
        System.out.println("setupComplete initial value: " + setupComplete);

        // Polling semplice invece di wait/notify
        int attempts = 0;
        while (!setupComplete) {
            try {
                Thread.sleep(100); // Aspetta 100ms
                attempts++;
                if (attempts % 10 == 0) { // Log ogni secondo
                    System.out.println("Still waiting... setupComplete = " + setupComplete + " (attempt " + attempts + ") - Controller: " + this.hashCode());
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println("=== waitForSetup() END - setupComplete = " + setupComplete + " ===");
    }

    private void notifySetupComplete() {
        System.out.println("=== notifySetupComplete() START ===");
        System.out.println("Controller instance: " + this.hashCode());
        System.out.println("setupComplete before: " + setupComplete);
        setupComplete = true;
        System.out.println("setupComplete after: " + setupComplete);
        System.out.println("=== notifySetupComplete() END ===");
    }

    @Override
    public int getIntInput(String prompt) {
        int result;
        do {
            try {
                String input = getUserInput(prompt);
                if (input.isEmpty()) {
                    return 0;
                }
                result = Integer.parseInt(input);
                return result;
            } catch (NumberFormatException e) {
                displayError("Invalid input. Please enter a number.");
            }
        } while (true);
    }

    @Override
    public void updateGameView() {

    }

    @Override
    public void setGameContext(Object game, Object player) {

    }


    @FXML
    private void handleCreateGame() {
        System.out.println("handleCreateGame called");
        creatingGame = true;
        showSection("create");
    }

    @FXML
    private void handleJoinGame() {
        System.out.println("handleJoinGame called");
        creatingGame = false;
        showSection("join");
    }

    @FXML
    private void handleBack() {
        showSection("main");
        setupComplete = false; // Reset setup
    }

    @FXML
    private void handleConfirmCreate() {
        System.out.println("handleConfirmCreate called");
        String gameName = getFieldValue(gameNameField);
        String numPlayers = numPlayersCombo != null ? numPlayersCombo.getValue() : "2";
        String nickname = getFieldValue(nicknameField);
        String color = colorCombo != null ? colorCombo.getValue() : null;
        String level = levelCombo != null ? levelCombo.getValue() : null;
        String serverIp = getFieldValue(serverIpField);

        if (gameName.isEmpty() || nickname.isEmpty() || color == null || level == null) {
            displayMessage("Please fill all fields!");
            return;
        }

        if (serverIp.isEmpty()) {
            serverIp = "localhost"; // Default value
        }

        // Salva i dati
        savedGameName = gameName;
        savedNumPlayers = numPlayers;
        savedNickname = nickname;
        savedColor = color;
        savedLevel = level;
        savedServerIp = serverIp;

        displayMessage("Setup completed! Starting game...");
        System.out.println("Data saved: Game=" + gameName + ", Players=" + numPlayers +
                ", Nick=" + nickname + ", Color=" + color + ", Level=" + level + ", Server=" + serverIp);

        // Notifica che il setup è completo
        notifySetupComplete();
    }

    @FXML
    private void handleConfirmJoin() {
        System.out.println("handleConfirmJoin called");
        String selectedGame = availableGamesCombo != null ? availableGamesCombo.getValue() : null;
        String nickname = getFieldValue(joinNicknameField);
        String color = joinColorCombo != null ? joinColorCombo.getValue() : null;
        String serverIp = getFieldValue(serverIpField);

        if (selectedGame == null || nickname.isEmpty() || color == null) {
            displayMessage("Please fill all fields!");
            return;
        }

        if (serverIp.isEmpty()) {
            serverIp = "localhost"; // Default value
        }

        // Salva i dati
        savedNickname = nickname;
        savedColor = color;
        savedServerIp = serverIp;

        displayMessage("Setup completed! Joining game...");
        System.out.println("Data saved: Game=" + selectedGame + ", Nick=" + nickname + ", Color=" + color + ", Server=" + serverIp);

        // Notifica che il setup è completo
        notifySetupComplete();
    }

    @FXML
    private void handleGameSelection() {
        String selectedGame = availableGamesCombo != null ? availableGamesCombo.getValue() : null;
        if (selectedGame != null && gameDetailsBox != null) {
            gameDetailsBox.setVisible(true);
            if (gameDetailsLabel != null) {
                gameDetailsLabel.setText("Selected: " + selectedGame);
            }
        }
    }

    @FXML
    private void handleRefreshGames() {
        displayMessage("Refreshing games...");
    }

    // === METODI PRIVATI ===

    private void showSection(String section) {
        Platform.runLater(() -> {
            if (modeSelectionBox != null) modeSelectionBox.setVisible("main".equals(section));
            if (createGameBox != null) createGameBox.setVisible("create".equals(section));
            if (joinGameBox != null) joinGameBox.setVisible("join".equals(section));
            if (gameDetailsBox != null) gameDetailsBox.setVisible(false);
        });
    }

    private String getFieldValue(TextField field) {
        return field != null ? field.getText().trim() : "";
    }

    private String showInputDialog(String prompt) {
        if (!Platform.isFxApplicationThread()) {
            final String[] result = new String[1];
            final boolean[] done = new boolean[1];

            Platform.runLater(() -> {
                TextInputDialog dialog = new TextInputDialog();
                dialog.setTitle("Input Required");
                dialog.setContentText(prompt);
                if (stage != null) dialog.initOwner(stage);

                Optional<String> input = dialog.showAndWait();
                result[0] = input.orElse("").trim();

                synchronized (done) {
                    done[0] = true;
                    done.notify();
                }
            });

            synchronized (done) {
                while (!done[0]) {
                    try {
                        done.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return "";
                    }
                }
            }

            return result[0];
        } else {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Input Required");
            dialog.setContentText(prompt);
            if (stage != null) dialog.initOwner(stage);

            Optional<String> result = dialog.showAndWait();
            return result.orElse("").trim();
        }
    }

    private int showChoiceDialog(String prompt, List<String> options) {
        if (!Platform.isFxApplicationThread()) {
            final int[] result = new int[1];
            final boolean[] done = new boolean[1];

            Platform.runLater(() -> {
                ChoiceDialog<String> dialog = new ChoiceDialog<>(options.get(0), options);
                dialog.setTitle("Select Option");
                dialog.setHeaderText(prompt);
                dialog.setContentText("Choose an option:");
                if (stage != null) dialog.initOwner(stage);

                Optional<String> choice = dialog.showAndWait();
                result[0] = choice.isPresent() ? options.indexOf(choice.get()) : 0;

                synchronized (done) {
                    done[0] = true;
                    done.notify();
                }
            });

            synchronized (done) {
                while (!done[0]) {
                    try {
                        done.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return 0;
                    }
                }
            }

            return result[0];
        } else {
            ChoiceDialog<String> dialog = new ChoiceDialog<>(options.get(0), options);
            dialog.setTitle("Select Option");
            dialog.setHeaderText(prompt);
            dialog.setContentText("Choose an option:");
            if (stage != null) dialog.initOwner(stage);

            Optional<String> result = dialog.showAndWait();
            return result.isPresent() ? options.indexOf(result.get()) : 0;
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

    }
}