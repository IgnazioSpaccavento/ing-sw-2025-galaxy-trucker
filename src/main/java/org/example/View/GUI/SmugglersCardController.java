package org.example.View.GUI;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;

/**
 * Controller for the Smugglers card GUI (c_36/c_37).
 * Handles all stateful logic and UI for the Smugglers card.
 */
public class SmugglersCardController {
    // --- FXML fields ---
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    @FXML private Button passButton;
    @FXML private Button readyButton;
    @FXML private Button chooseBatteryButton;
    @FXML private Button declareCannonButton;
    @FXML private Button removeCargoButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeBatteryButton;
    @FXML private Button addBatteryButton;
    @FXML private Button quitButton;
    @FXML private Label messageLabel;

    // --- Game context ---
    private Game game;
    private Player player;
    private GameStateSnapshot snapshot;
    private ComponentData[][] currentShipGrid;
    private String currentNickname;

    // --- Smugglers state ---
    private enum SmugglersPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    private SmugglersPhase smugglersPhase = SmugglersPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final List<Point> selectedBatteries = new ArrayList<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    // --- Public context setters ---
    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.snapshot = snapshot;
        if (player != null) this.currentNickname = player.getNickname();
        if (snapshot != null && snapshot.getPlayerShip() != null)
            this.currentShipGrid = snapshot.getPlayerShip().getShipGrid();
    }

    @FXML
    public void initialize() {
        // Called automatically after FXML load
        Platform.runLater(this::updateSmugglersCardView);
    }

    private void updateSmugglersCardView() {
        String state = (game != null && game.getCurrState() != null) ? game.getCurrState().stateToString() : "";
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;
        switch (state) {
            case "ChooseToAttackState":
                smugglersPhase = SmugglersPhase.CHOOSE_ATTACK;
                declareCannonButton.setDisable(false);
                passButton.setDisable(false);
                quitButton.setDisable(false);
                setMessage("Choose to fight the Smugglers or pass.");
                break;
            case "DeclareCannonPowerState":
                smugglersPhase = SmugglersPhase.DECLARE_CANNON;
                declareCannonButton.setDisable(false);
                chooseBatteryButton.setDisable(false);
                quitButton.setDisable(false);
                cannonSelectionMode = true;
                setMessage("Select cannons to use. For double cannons, select a battery.");
                enableCannonSelection();
                break;
            case "DefeatSmugglersState":
                smugglersPhase = SmugglersPhase.DEFEAT;
                removeCargoButton.setDisable(false);
                removeBatteryButton.setDisable(false);
                readyButton.setDisable(false);
                quitButton.setDisable(false);
                setMessage("Remove cargo or batteries as penalty.");
                enableCargoBatteryRemoval();
                break;
            case "VictorySmugglersState":
                smugglersPhase = SmugglersPhase.VICTORY;
                addCargoButton.setDisable(false);
                readyButton.setDisable(false);
                quitButton.setDisable(false);
                setMessage("Add cargo from Smugglers as reward.");
                enableCargoAddition();
                break;
            default:
                smugglersPhase = SmugglersPhase.NONE;
                setMessage("");
                break;
        }
        // TODO: Display player ship and opponent ships
    }

    private void disableAllCardButtons() {
        passButton.setDisable(true);
        readyButton.setDisable(true);
        chooseBatteryButton.setDisable(true);
        declareCannonButton.setDisable(true);
        removeCargoButton.setDisable(true);
        addCargoButton.setDisable(true);
        removeBatteryButton.setDisable(true);
        addBatteryButton.setDisable(true);
        quitButton.setDisable(true);
    }

    private void setMessage(String msg) {
        if (messageLabel != null) messageLabel.setText(msg);
    }

    private void enableCannonSelection() {
        // TODO: Make playerShipGrid interactive for cannon selection
    }
    private void enableCargoBatteryRemoval() {
        // TODO: Make playerShipGrid interactive for cargo/battery removal
    }
    private void enableCargoAddition() {
        // TODO: Make playerShipGrid interactive for cargo addition
    }

    // --- Button Handlers ---
    @FXML
    public void onDeclareCannon(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("declareCannon");
        } else if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }
    @FXML
    public void onChooseBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
        }
    }
    @FXML
    public void onReady(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT || smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("ready");
        }
    }
    @FXML
    public void onPass(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        }
    }
    @FXML
    public void onAddCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("addCargo");
        }
    }
    @FXML
    public void onRemoveCargo(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            sendPlayerActionToServer("removeCargo");
        }
    }
    @FXML
    public void onAddBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.VICTORY) {
            sendPlayerActionToServer("addBattery");
        }
    }
    @FXML
    public void onRemoveBattery(ActionEvent event) {
        if (smugglersPhase == SmugglersPhase.DEFEAT) {
            sendPlayerActionToServer("removeBattery");
        }
    }
    @FXML
    public void onQuit(ActionEvent event) {
        // TODO: Implement navigation back to main menu or previous screen
    }

    // --- Server Communication Helpers ---
    private void sendPlayerActionToServer(String action) {
        // TODO: Replace with your actual request class for each action
        System.out.println("Would send action to server: " + action);
    }
    private void sendCannonSelectionToServer() {
        // TODO: Replace with your actual request class for cannon selection
        System.out.println("Would send cannon selection to server: " + selectedCannons + ", batteries: " + selectedBatteries);
    }
}