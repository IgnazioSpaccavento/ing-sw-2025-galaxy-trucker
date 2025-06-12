package org.example.View.GUI;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.example.View.ViewController;

import java.net.URL;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;

public class GUIController implements ViewController, Initializable {

    // Componenti del setup player (dal tuo FXML esistente)
    @FXML private VBox inputBox;
    @FXML private TextField nicknameField;
    @FXML private ComboBox<String> colorCombo;
    @FXML private ComboBox<String> levelCombo;
    @FXML private Label levelLabel;
    @FXML private ImageView background;
    @FXML private Button createGameButton;
    @FXML private Button joinGameButton;
    @FXML private Button confirmButton;

    private Stage stage;
    private boolean creatingGame = false;
    private final List<String> allColors = List.of("RED", "BLUE", "GREEN", "YELLOW");

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Configurazione iniziale dei componenti del player setup
        if (colorCombo != null) {
            colorCombo.setItems(FXCollections.observableArrayList(allColors));
        }
        if (levelCombo != null) {
            levelCombo.setItems(FXCollections.observableArrayList("1", "2", "Test flight"));
        }

        // Configurazione del background per essere responsive
        if (background != null && inputBox != null) {
            Platform.runLater(() -> {
                Stage currentStage = (Stage) inputBox.getScene().getWindow();
                background.fitWidthProperty().bind(currentStage.widthProperty());
                background.fitHeightProperty().bind(currentStage.heightProperty());
            });
        }
    }

    // Metodo per settare il riferimento al Stage
    public void setStage(Stage stage) {
        this.stage = stage;
    }

    // === GESTIONE EVENTI FXML (dal tuo controller precedente) ===

    @FXML
    private void handleCreateGame() {
        creatingGame = true;
        if (inputBox != null) inputBox.setVisible(true);
        if (levelCombo != null) levelCombo.setVisible(true);
        if (levelLabel != null) levelLabel.setVisible(true);
    }

    @FXML
    private void handleJoinGame() {
        creatingGame = false;
        if (inputBox != null) inputBox.setVisible(true);
        if (levelCombo != null) levelCombo.setVisible(false);
        if (levelLabel != null) levelLabel.setVisible(false);
    }

    @FXML
    private void handleConfirm() {
        String nickname = nicknameField != null ? nicknameField.getText() : "";
        String color = colorCombo != null ? colorCombo.getValue() : "";
        String level = creatingGame && levelCombo != null ? levelCombo.getValue() : null;

        System.out.println("Nickname: " + nickname);
        System.out.println("Color: " + color);
        if (creatingGame) System.out.println("Level: " + level);

        // TODO: prosegui alla schermata successiva
        // Qui puoi chiamare metodi per continuare il flusso del gioco
    }

    // === IMPLEMENTAZIONE VIEWCONTROLLER (per compatibilità con il tuo sistema) ===

    @Override
    public void displayMessage(String message) {
        Platform.runLater(() -> {
            // Mostra il messaggio in un alert temporaneo
            // Oppure potresti aggiungere un'area di testo nell'FXML per i messaggi
            System.out.println("GUI Message: " + message);

            // Opzionale: mostra un toast o notifica
            showTemporaryAlert("Messaggio", message, AlertType.INFORMATION);
        });
    }

    @Override
    public void displayError(String error) {
        Platform.runLater(() -> {
            System.err.println("GUI Error: " + error);

            Alert alert = new Alert(AlertType.ERROR);
            alert.setTitle("Errore");
            alert.setHeaderText("Si è verificato un errore:");
            alert.setContentText(error);
            if (stage != null) {
                alert.initOwner(stage);
            }
            alert.showAndWait();
        });
    }

    @Override
    public String getUserInput(String prompt) {
        // Se non siamo nel thread JavaFX, eseguiamo nel thread JavaFX e aspettiamo il risultato
        if (!Platform.isFxApplicationThread()) {
            final String[] result = new String[1];
            final boolean[] completed = new boolean[1];

            Platform.runLater(() -> {
                try {
                    result[0] = getUserInputOnFXThread(prompt);
                } finally {
                    synchronized (completed) {
                        completed[0] = true;
                        completed.notify();
                    }
                }
            });

            // Aspetta che il dialog sia completato
            synchronized (completed) {
                while (!completed[0]) {
                    try {
                        completed.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return "";
                    }
                }
            }

            return result[0] != null ? result[0] : "";
        } else {
            return getUserInputOnFXThread(prompt);
        }
    }

    private String getUserInputOnFXThread(String prompt) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Input Richiesto");
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        if (stage != null) {
            dialog.initOwner(stage);
        }

        Optional<String> result = dialog.showAndWait();
        return result.orElse("").trim();
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        // Se non siamo nel thread JavaFX, eseguiamo nel thread JavaFX e aspettiamo il risultato
        if (!Platform.isFxApplicationThread()) {
            final int[] result = new int[1];
            final boolean[] completed = new boolean[1];

            Platform.runLater(() -> {
                try {
                    result[0] = selectFromOptionsOnFXThread(prompt, options);
                } finally {
                    synchronized (completed) {
                        completed[0] = true;
                        completed.notify();
                    }
                }
            });

            // Aspetta che il dialog sia completato
            synchronized (completed) {
                while (!completed[0]) {
                    try {
                        completed.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return 0;
                    }
                }
            }

            return result[0];
        } else {
            return selectFromOptionsOnFXThread(prompt, options);
        }
    }

    private int selectFromOptionsOnFXThread(String prompt, List<String> options) {
        ChoiceDialog<String> dialog = new ChoiceDialog<>(options.get(0), options);
        dialog.setTitle("Selezione Opzione");
        dialog.setHeaderText(null);
        dialog.setContentText(prompt);

        if (stage != null) {
            dialog.initOwner(stage);
        }

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            return options.indexOf(result.get());
        }
        return 0; // Ritorna 0 se cancellato
    }

    @Override
    public int getIntInput(String prompt) {
        // Se non siamo nel thread JavaFX, eseguiamo nel thread JavaFX e aspettiamo il risultato
        if (!Platform.isFxApplicationThread()) {
            final int[] result = new int[1];
            final boolean[] completed = new boolean[1];

            Platform.runLater(() -> {
                try {
                    result[0] = getIntInputOnFXThread(prompt);
                } finally {
                    synchronized (completed) {
                        completed[0] = true;
                        completed.notify();
                    }
                }
            });

            // Aspetta che il dialog sia completato
            synchronized (completed) {
                while (!completed[0]) {
                    try {
                        completed.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return 0;
                    }
                }
            }

            return result[0];
        } else {
            return getIntInputOnFXThread(prompt);
        }
    }

    private int getIntInputOnFXThread(String prompt) {
        String input;
        int result;
        do {
            input = getUserInputOnFXThread(prompt);
            if (input.isEmpty()) {
                return 0; // Utente ha cancellato
            }
            try {
                result = Integer.parseInt(input);
                return result;
            } catch (NumberFormatException e) {
                displayError("Input non valido. Inserisci un numero.");
            }
        } while (true);
    }

    // === METODI UTILI ===

    private void showTemporaryAlert(String title, String message, AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        if (stage != null) {
            alert.initOwner(stage);
        }

        // Mostra l'alert per un breve periodo
        alert.show();

        // Chiudi automaticamente dopo 3 secondi (opzionale)
        Platform.runLater(() -> {
            try {
                Thread.sleep(3000);
                alert.close();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
    }

    // Metodi pubblici per interagire con l'interfaccia dall'esterno
    public void setNickname(String nickname) {
        Platform.runLater(() -> {
            if (nicknameField != null) {
                nicknameField.setText(nickname);
            }
        });
    }

    public void setColor(String color) {
        Platform.runLater(() -> {
            if (colorCombo != null) {
                colorCombo.setValue(color);
            }
        });
    }

    public String getNickname() {
        return nicknameField != null ? nicknameField.getText() : "";
    }

    public String getSelectedColor() {
        return colorCombo != null ? colorCombo.getValue() : "";
    }

    public String getSelectedLevel() {
        return levelCombo != null ? levelCombo.getValue() : "";
    }

    public boolean isCreatingGame() {
        return creatingGame;
    }
}