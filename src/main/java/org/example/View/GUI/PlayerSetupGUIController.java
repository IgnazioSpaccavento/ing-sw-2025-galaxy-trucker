package org.example.View.GUI;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class PlayerSetupGUIController {

    @FXML private VBox inputBox;
    @FXML private TextField nicknameField;
    @FXML private ComboBox<String> colorCombo;
    @FXML private ComboBox<String> levelCombo;
    @FXML private Label levelLabel;
    @FXML private ImageView background;

    private boolean creatingGame = false;
    private final List<String> allColors = List.of("RED", "BLUE", "GREEN", "YELLOW");

    @FXML
    private void initialize() {
        colorCombo.setItems(FXCollections.observableArrayList(allColors));
        levelCombo.setItems(FXCollections.observableArrayList("1", "2", "Test flight"));

            javafx.application.Platform.runLater(() -> {
            Stage stage = (Stage) inputBox.getScene().getWindow();
            background.fitWidthProperty().bind(stage.widthProperty());
            background.fitHeightProperty().bind(stage.heightProperty());
        });
    }

    @FXML
    private void handleCreateGame() {
        creatingGame = true;
        inputBox.setVisible(true);
        levelCombo.setVisible(true);
        levelLabel.setVisible(true);
    }

    @FXML
    private void handleJoinGame() {
        creatingGame = false;
        inputBox.setVisible(true);
        levelCombo.setVisible(false);
        levelLabel.setVisible(false);
    }

    @FXML
    private void handleConfirm() {
        String nickname = nicknameField.getText();
        String color = colorCombo.getValue();
        String level = creatingGame ? levelCombo.getValue() : null;

        System.out.println("Nickname: " + nickname);
        System.out.println("Color: " + color);
        if (creatingGame) System.out.println("Level: " + level);

        // TODO: prosegui alla schermata successiva
    }
}
