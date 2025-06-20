package org.example.View.GUI.StateViews.ShipBuildingStateGUIView;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import java.util.HashSet;
import java.util.Set;

public class ShipBuildingStateGUIController {

    @FXML
    private ImageView shipPreview;

    @FXML
    public void handleAddCabin() {
        showAlert("Cabina aggiunta!");
    }

    @FXML
    public void handleAddCannon() {
        showAlert("Cannone aggiunto!");
    }

    @FXML
    public void handleAddBattery() {
        showAlert("Batteria aggiunta!");
    }

    @FXML
    public void handleCancel() {
        showAlert("Costruzione annullata.");
    }

    @FXML
    public void handleConfirm() {
        showAlert("Nave confermata!");
    }

    private void showAlert(String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Info");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    @FXML
    public void initialize() {
        // Carica immagine della nave (opzionale)
        Image img = new Image(getClass().getResource("/images/ship.png").toString());
        shipPreview.setImage(img);
    }
}

