package org.example.View.GUI;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class StartGameGUIController {

    @FXML private StackPane rootPane;
    @FXML private ImageView background;

    @FXML
    private void initialize() {
        rootPane.widthProperty().addListener((obs, oldVal, newVal) ->
                background.setFitWidth(newVal.doubleValue())
        );
        rootPane.heightProperty().addListener((obs, oldVal, newVal) ->
                background.setFitHeight(newVal.doubleValue())
        );
    }

    @FXML
    private void handleStartGame() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/View/GUI/PlayerSetupView.fxml"));
            Parent playerSetupView = loader.load();

            rootPane.getChildren().setAll(playerSetupView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
