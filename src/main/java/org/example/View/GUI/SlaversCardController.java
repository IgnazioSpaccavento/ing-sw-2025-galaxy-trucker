package org.example.View.GUI;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class SlaversCardController {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    
    @FXML private Button passButton;
    @FXML private Button readyButton;
    @FXML private Button chooseBatteryButton;
    @FXML private Button declareCannonButton;
    @FXML private Button removeAstronautButton;
    @FXML private Button addAstronautButton;
    @FXML private Button quitButton;
    
    @FXML private Label messageLabel;

    // Context variables
    private GUIController mainController;
    private VirtualServer serverStub;
    private String currentGameName;
    private String serverIp;
    private RMIClient rmiClient;
    private TCPClient tcpClient;
    private VirtualView virtualView;
    private String selectedColorCache;
    private Game game;
    private Player player;
    private GameStateSnapshot currentSnapshot;

    // State management
    private enum SlaversPhase {
        NONE, CHOOSE_ATTACK, DECLARE_CANNON, DEFEAT, VICTORY
    }
    private SlaversPhase slaversPhase = SlaversPhase.NONE;
    private final List<Point> selectedCannons = new ArrayList<>();
    private final List<Point> selectedBatteries = new ArrayList<>();
    private boolean cannonSelectionMode = false;
    private boolean batterySelectionMode = false;
    private Point pendingDoubleCannon = null;

    // Component rotation tracking
    private final java.util.Map<Integer, Integer> componentRotations = new java.util.HashMap<>();

    public void setMainController(GUIController controller) {
        this.mainController = controller;
    }

    public void updateServerContext(VirtualServer serverStub, String currentGameName, String serverIp) {
        this.serverStub = serverStub;
        this.currentGameName = currentGameName;
        this.serverIp = serverIp;
    }

    public void updateClientContext(RMIClient rmiClient, TCPClient tcpClient, VirtualView virtualView) {
        this.rmiClient = rmiClient;
        this.tcpClient = tcpClient;
        this.virtualView = virtualView;
    }

    public void updatePlayerContext(String selectedColorCache) {
        this.selectedColorCache = selectedColorCache;
    }

    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.currentSnapshot = snapshot;
        
        if (snapshot != null) {
            updateSlaversCardView();
        }
    }

    private void setMessage(String msg) {
        if (messageLabel != null) {
            messageLabel.setText(msg);
        }
    }

    private void disableAllCardButtons() {
        if (declareCannonButton != null) declareCannonButton.setDisable(true);
        if (chooseBatteryButton != null) chooseBatteryButton.setDisable(true);
        if (readyButton != null) readyButton.setDisable(true);
        if (passButton != null) passButton.setDisable(true);
        if (removeAstronautButton != null) removeAstronautButton.setDisable(true);
        if (addAstronautButton != null) addAstronautButton.setDisable(true);
        if (quitButton != null) quitButton.setDisable(true);
    }

    @FXML
    public void onDeclareCannon(ActionEvent event) {
        if (slaversPhase == SlaversPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("declareCannon");
        } else if (slaversPhase == SlaversPhase.DECLARE_CANNON) {
            sendCannonSelectionToServer();
        }
    }

    @FXML
    public void onChooseBattery(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DECLARE_CANNON) {
            batterySelectionMode = true;
            setMessage("Click a battery to assign to a double cannon.");
        }
    }

    @FXML
    public void onReady(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT || slaversPhase == SlaversPhase.VICTORY) {
            sendPlayerActionToServer("ready");
        }
    }

    @FXML
    public void onPass(ActionEvent event) {
        if (slaversPhase == SlaversPhase.CHOOSE_ATTACK) {
            sendPlayerActionToServer("pass");
        }
    }

    @FXML
    public void onRemoveAstronaut(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT) {
            sendPlayerActionToServer("removeAstronaut");
        }
    }

    @FXML
    public void onAddAstronaut(ActionEvent event) {
        if (slaversPhase == SlaversPhase.DEFEAT) {
            sendPlayerActionToServer("addAstronaut");
        }
    }

    @FXML
    public void onQuit(ActionEvent event) {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    private void sendPlayerActionToServer(String action) {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send action to server: " + action);
                // Here you would implement the actual server communication
                // For now, just refresh the state
                refreshSlaversState();
            }
        } catch (Exception e) {
            setMessage("Error sending action: " + action + ", " + e.getMessage());
        }
    }

    private void sendCannonSelectionToServer() {
        try {
            if (serverStub != null && currentGameName != null && player != null) {
                System.out.println("Would send cannon selection to server: " + selectedCannons + ", batteries: " + selectedBatteries);
                refreshSlaversState();
            }
        } catch (Exception e) {
            setMessage("Error sending cannon selection: " + e.getMessage());
        }
    }

    private void refreshSlaversState() {
        // This would typically fetch the latest state from the server
        if (currentSnapshot != null) {
            updateSlaversCardView();
        }
    }

    private void updateSlaversCardView() {
        if (currentSnapshot == null) return;

        String state = currentSnapshot.getStateName();
        disableAllCardButtons();
        cannonSelectionMode = false;
        batterySelectionMode = false;
        pendingDoubleCannon = null;

        String stateLower = state.toLowerCase();
        if (stateLower.contains("choose") && stateLower.contains("attack")) {
            slaversPhase = SlaversPhase.CHOOSE_ATTACK;
            declareCannonButton.setDisable(false);
            passButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Choose to fight the Slavers or pass.");
        } else if (stateLower.contains("declare") && stateLower.contains("cannon")) {
            slaversPhase = SlaversPhase.DECLARE_CANNON;
            declareCannonButton.setDisable(false);
            chooseBatteryButton.setDisable(false);
            quitButton.setDisable(false);
            cannonSelectionMode = true;
            setMessage("Select cannons to use. For double cannons, select a battery.");
        } else if (stateLower.contains("defeat")) {
            slaversPhase = SlaversPhase.DEFEAT;
            removeAstronautButton.setDisable(false);
            addAstronautButton.setDisable(false);
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Remove astronauts as penalty for losing to Slavers.");
        } else if (stateLower.contains("victory")) {
            slaversPhase = SlaversPhase.VICTORY;
            readyButton.setDisable(false);
            quitButton.setDisable(false);
            setMessage("Victory over Slavers! You can proceed.");
        } else {
            slaversPhase = SlaversPhase.NONE;
            setMessage("");
        }

        displayPlayerShip();
        displayOpponentShips();
    }

    private void displayPlayerShip() {
        if (playerShipGrid == null || currentSnapshot == null || currentSnapshot.getPlayerShip() == null) return;

        playerShipGrid.getChildren().clear();
        ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();

        if (shipGrid != null) {
            for (int row = 0; row < shipGrid.length; row++) {
                for (int col = 0; col < shipGrid[row].length; col++) {
                    final int rowFinal = row;
                    final int colFinal = col;
                    ComponentData comp = shipGrid[row][col];
                    
                    if (comp != null && comp.getId() >= 0) {
                        StackPane cell = new StackPane();
                        cell.setPrefSize(36, 36);
                        cell.setMinSize(36, 36);
                        cell.setMaxSize(36, 36);
                        
                        Node componentNode = ComponentImageManager.getImageForComponent(comp, 36, 36);
                        if (componentNode != null) {
                            cell.getChildren().add(componentNode);
                        }

                        // Handle cannon selection highlighting
                        if ("SingleCannon".equals(comp.getType()) || "DoubleCannon".equals(comp.getType())) {
                            Point p = new Point(rowFinal, colFinal);
                            if (selectedCannons.contains(p)) {
                                cell.setStyle("-fx-border-color: yellow; -fx-border-width: 3;");
                            } else if (cannonSelectionMode) {
                                cell.setOnMouseClicked(e -> handleCannonSelection(rowFinal, colFinal, comp));
                                cell.setStyle("-fx-border-color: orange; -fx-border-width: 2;");
                            }
                        }

                        // Handle battery selection highlighting
                        if ("BatteryComponent".equals(comp.getType()) && batterySelectionMode) {
                            cell.setOnMouseClicked(e -> handleBatterySelection(rowFinal, colFinal));
                            cell.setStyle("-fx-border-color: #00ffff; -fx-border-width: 2;");
                        }

                        playerShipGrid.add(cell, col, row);
                    }
                }
            }
        }
    }

    private void handleCannonSelection(int row, int col, ComponentData cannon) {
        Point p = new Point(row, col);
        if (selectedCannons.contains(p)) {
            selectedCannons.remove(p);
        } else {
            selectedCannons.add(p);
            if ("DoubleCannon".equals(cannon.getType())) {
                pendingDoubleCannon = p;
                batterySelectionMode = true;
                setMessage("Select a battery for the double cannon at (" + row + "," + col + ")");
            }
        }
        displayPlayerShip();
    }

    private void handleBatterySelection(int row, int col) {
        if (pendingDoubleCannon != null) {
            Point batteryPoint = new Point(row, col);
            selectedBatteries.add(batteryPoint);
            setMessage("Battery selected for double cannon at (" + pendingDoubleCannon.x + "," + pendingDoubleCannon.y + ")");
            batterySelectionMode = false;
            pendingDoubleCannon = null;
            displayPlayerShip();
        }
    }

    private void displayOpponentShips() {
        if (opponentShipsContainer == null || currentSnapshot == null || currentSnapshot.getOtherPlayersShips() == null) return;

        opponentShipsContainer.getChildren().clear();
        currentSnapshot.getOtherPlayersShips().forEach((playerName, shipData) -> {
            VBox shipContainer = new VBox(5);
            shipContainer.setAlignment(Pos.CENTER);
            
            Label nameLabel = new Label(playerName);
            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: white; -fx-font-weight: bold;");
            
            GridPane grid = new GridPane();
            ComponentData[][] gridData = shipData.getShipGrid();
            
            if (gridData != null) {
                for (int row = 0; row < gridData.length; row++) {
                    for (int col = 0; col < gridData[row].length; col++) {
                        ComponentData comp = gridData[row][col];
                        if (comp != null && comp.getId() >= 0) {
                            Node node = ComponentImageManager.getImageForComponent(comp, 18, 18);
                            if (node != null) {
                                grid.add(node, col, row);
                            }
                        }
                    }
                }
            }
            
            grid.setHgap(1);
            grid.setVgap(1);
            grid.setAlignment(Pos.CENTER);
            shipContainer.getChildren().addAll(nameLabel, grid);
            opponentShipsContainer.getChildren().add(shipContainer);
        });
    }
}
