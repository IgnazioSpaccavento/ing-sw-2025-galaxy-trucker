package org.example.View.GUI;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.TCPClient;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.ChoosePlanetRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

public class PlanetsCardController implements PropertyChangeListener {
    @FXML private ImageView cardImageView;
    @FXML private GridPane playerShipGrid;
    @FXML private HBox opponentShipsContainer;
    @FXML private VBox planetsListVBox;
    
    @FXML private Button choosePlanetButton;
    @FXML private Button addCargoButton;
    @FXML private Button removeCargoButton;
    @FXML private Button readyButton;
    @FXML private Button passButton;
    @FXML private Button quitButton;
    @FXML private Label messageLabel;

    private GUIController mainController;
    private VirtualServer serverStub;
    private String currentGameName;
    private String serverIp;
    private RMIClient rmiClient;
    private TCPClient tcpClient;
    private VirtualView virtualView;
    private String playerColor;
    private Game game;
    private Player player;
    private GameStateSnapshot currentSnapshot;

    private enum PlanetsPhase {
        NONE, LAND_PLANET, PLANET_CARGO
    }
    private PlanetsPhase currentPhase = PlanetsPhase.NONE;

    // Selection state
    private Integer selectedPlanetIndex = null;
    private Point selectedCargoHoldPosition = null;
    private String selectedCargoColor = null;

    public void setMainController(GUIController mainController) {
        this.mainController = mainController;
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

    public void updatePlayerContext(String playerColor) {
        this.playerColor = playerColor;
    }

    public void setGameContext(Game game, Player player, GameStateSnapshot snapshot) {
        this.game = game;
        this.player = player;
        this.currentSnapshot = snapshot;
        
        // Registra questo controller come listener del game per ricevere aggiornamenti
        if (this.game != null) {
            this.game.addPropertyChangeListener(this);
            System.out.println("[DEBUG] PlanetsCardController - Registered as PropertyChangeListener");
        }
        
        if (snapshot != null) {
            updatePhaseFromSnapshot(snapshot);
            updateUI();
        }
    }

    private void updatePhaseFromSnapshot(GameStateSnapshot snapshot) {
        String stateName = snapshot.getStateName();
        System.out.println("[DEBUG] PlanetsCardController - State name: " + stateName);
        if (stateName != null) {
            if (stateName.toLowerCase().contains("land planet")) {
                currentPhase = PlanetsPhase.LAND_PLANET;
                System.out.println("[DEBUG] PlanetsCardController - Phase set to LAND_PLANET");
            } else if (stateName.toLowerCase().contains("planet cargo")) {
                currentPhase = PlanetsPhase.PLANET_CARGO;
                System.out.println("[DEBUG] PlanetsCardController - Phase set to PLANET_CARGO");
            } else {
                currentPhase = PlanetsPhase.NONE;
                System.out.println("[DEBUG] PlanetsCardController - Phase set to NONE");
            }
        }
        // Aggiorna anche selectedPlanetIndex dalle scelte del giocatore
        Map<Player, Integer> choices = snapshot.getChoices();
        if (choices != null && choices.containsKey(player)) {
            selectedPlanetIndex = choices.get(player);
            System.out.println("[DEBUG] PlanetsCardController - Selected planet index: " + selectedPlanetIndex);
        }
    }

    private void updateUI() {
        if (currentSnapshot == null) return;
        System.out.println("[DEBUG] PlanetsCardController - Updating UI, phase: " + currentPhase);
        Platform.runLater(() -> {
            updateCardDisplay();
            updatePlanetsList();
            updatePlayerShip();
            updateOpponentShips();
            updateButtonStates();
            updateMessage();
        });
    }

    private void updateCardDisplay() {
        if (currentSnapshot.getPlanetsCard() != null) {
            var cardData = currentSnapshot.getPlanetsCard();
            Integer cardId = cardData.getId();
            if (cardId != null) {
                String imagePath = "/images/c_" + cardId + ".jpg";
                try {
                    Image image = new Image(getClass().getResourceAsStream(imagePath));
                    cardImageView.setImage(image);
                    cardImageView.setOnMouseClicked(null);
                    cardImageView.setStyle("");
                } catch (Exception e) {
                    System.err.println("Error loading Planets card image: " + e.getMessage());
                }
            }
        }
    }

    private void updatePlanetsList() {
        if (planetsListVBox == null) return;
        planetsListVBox.getChildren().clear();
        if (currentSnapshot.getPlanetsCard() == null) return;
        var cardData = currentSnapshot.getPlanetsCard();
        List<Map<Color, Integer>> cargoPlanet = cardData.getCargoPlanet();
        if (cargoPlanet == null || cargoPlanet.isEmpty()) return;
        Map<Player, Integer> choices = currentSnapshot.getChoices();
        for (int i = 0; i < cargoPlanet.size(); i++) {
            Map<Color, Integer> planetCargo = cargoPlanet.get(i);
            StringBuilder desc = new StringBuilder("Pianeta " + (i + 1) + ": ");
            for (Map.Entry<Color, Integer> entry : planetCargo.entrySet()) {
                if (entry.getValue() > 0) desc.append(getColorName(entry.getKey())).append("(").append(entry.getValue()).append(") ");
            }
            HBox row = new HBox(10);
            Label label = new Label(desc.toString());
            Button selectBtn = new Button("Scegli");
            selectBtn.setDisable(false);
            if (choices != null) {
                if (choices.containsKey(player) && choices.get(player) == i) {
                    selectBtn.setText("Scelto");
                    selectBtn.setDisable(true);
                } else if (choices.values().contains(i)) {
                    selectBtn.setText("Occupato");
                    selectBtn.setDisable(true);
                }
            }
            int planetIdx = i;
            selectBtn.setOnAction(e -> {
                choosePlanet(planetIdx);
            });
            row.getChildren().addAll(label, selectBtn);
            planetsListVBox.getChildren().add(row);
        }
    }

    private void updatePlayerShip() {
        if (currentSnapshot.getPlayerShip() != null) {
            ComponentData[][] shipGrid = currentSnapshot.getPlayerShip().getShipGrid();
            if (shipGrid != null) {
                displayShipGrid(playerShipGrid, shipGrid, playerColor);
            }
        }
    }

    private void updateOpponentShips() {
        if (currentSnapshot.getOtherPlayersShips() != null) {
            displayOpponentShips(currentSnapshot.getOtherPlayersShips());
        }
    }

    private void displayShipGrid(GridPane grid, ComponentData[][] shipGrid, String playerColor) {
        grid.getChildren().clear();
        System.out.println("[DEBUG] PlanetsCardController - Displaying ship grid, phase: " + currentPhase);
        for (int row = 0; row < shipGrid.length; row++) {
            for (int col = 0; col < shipGrid[row].length; col++) {
                final int rowFinal = row;
                final int colFinal = col;
                ComponentData comp = shipGrid[row][col];
                if (comp != null && comp.getId() >= 0) {
                    StackPane cell = new StackPane();
                    cell.setPrefSize(30, 30);
                    javafx.scene.Node node = ComponentImageManager.getImageForComponent(comp, 30, 30);
                    if (node != null) {
                        cell.getChildren().add(node);
                    }
                    // CargoHold: bordo giallo se cliccabile, rosso se non cliccabile
                    if ("CargoHold".equals(comp.getType())) {
                        if (currentPhase == PlanetsPhase.PLANET_CARGO) {
                            System.out.println("[DEBUG] PlanetsCardController - Making CargoHold clickable at (" + rowFinal + "," + colFinal + ")");
                            cell.setOnMouseClicked(event -> handleCargoHoldClick(rowFinal, colFinal, comp));
                            cell.setStyle("-fx-cursor: hand; -fx-border-color: yellow; -fx-border-width: 2px;");
                        } else {
                            cell.setStyle("-fx-border-color: red; -fx-border-width: 2px;");
                        }
                    }
                    grid.add(cell, col, row);
                }
            }
        }
    }

    private void handleCargoHoldClick(int row, int col, ComponentData cargoHold) {
        System.out.println("[DEBUG] PlanetsCardController - CargoHold clicked at (" + row + "," + col + ")");
        if (currentPhase != PlanetsPhase.PLANET_CARGO) {
            System.out.println("[DEBUG] PlanetsCardController - Wrong phase: " + currentPhase);
            return;
        }
        if (selectedPlanetIndex == null) {
            System.out.println("[DEBUG] PlanetsCardController - No planet selected");
            return;
        }
        // Prendi il primo cargo disponibile sul pianeta scelto
        var cardData = currentSnapshot.getPlanetsCard();
        List<Map<Color, Integer>> cargoPlanet = cardData.getCargoPlanet();
        if (selectedPlanetIndex >= cargoPlanet.size()) return;
        Map<Color, Integer> planetCargo = cargoPlanet.get(selectedPlanetIndex);
        String cargoColor = null;
        for (Map.Entry<Color, Integer> entry : planetCargo.entrySet()) {
            if (entry.getValue() > 0) {
                cargoColor = getColorName(entry.getKey());
                break;
            }
        }
        if (cargoColor == null) return; // Nessun cargo disponibile
        System.out.println("[DEBUG] PlanetsCardController - Adding cargo " + cargoColor + " at (" + row + "," + col + ")");
        try {
            serverStub.createNewRequest(currentGameName, new AddCargoRequest(player.getNickname(), cargoColor, row, col));
        } catch (Exception e) {
            System.err.println("Error adding cargo: " + e.getMessage());
        }
    }

    private void choosePlanet(int planetIndex) {
        System.out.println("[DEBUG] PlanetsCardController - Choosing planet " + planetIndex);
        try {
            serverStub.createNewRequest(currentGameName, new ChoosePlanetRequest(player.getNickname(), planetIndex));
            selectedPlanetIndex = planetIndex;
            updatePlanetsList();
            updateMessage();
            updatePlayerShip(); // Forza refresh nave subito dopo scelta pianeta
        } catch (Exception e) {
            System.err.println("Error choosing planet: " + e.getMessage());
        }
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "RED";
        if (color.equals(Color.BLUE)) return "BLUE";
        if (color.equals(Color.GREEN)) return "GREEN";
        if (color.equals(Color.YELLOW)) return "YELLOW";
        return "UNKNOWN";
    }

    private void displayOpponentShips(Map<String, PlayerShipData> opponentShips) {
        if (opponentShipsContainer == null) return;
        
        opponentShipsContainer.getChildren().clear();
        
        for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
            String playerName = entry.getKey();
            PlayerShipData shipData = entry.getValue();
            
            VBox shipContainer = new VBox(5);
            shipContainer.setAlignment(javafx.geometry.Pos.CENTER);
            
            Label nameLabel = new Label(playerName);
            nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");
            
            GridPane grid = new GridPane();
            if (shipData != null && shipData.getShipGrid() != null) {
                displayShipGrid(grid, shipData.getShipGrid(), shipData.getPlayerColor());
            }
            
            shipContainer.getChildren().addAll(nameLabel, grid);
            opponentShipsContainer.getChildren().add(shipContainer);
        }
    }

    private void updateButtonStates() {
        if (readyButton == null || passButton == null) return;
        
        switch (currentPhase) {
            case LAND_PLANET:
                readyButton.setDisable(false);
                passButton.setDisable(false);
                break;
            case PLANET_CARGO:
                readyButton.setDisable(false);
                passButton.setDisable(false);
                break;
            default:
                readyButton.setDisable(true);
                passButton.setDisable(true);
                break;
        }
    }

    private void updateMessage() {
        if (messageLabel == null) return;
        final String message;
        String debug = " [Fase: " + currentPhase + ", Pianeta: " + selectedPlanetIndex + "]";
        switch (currentPhase) {
            case LAND_PLANET:
                message = "🌍 Fase: Scegli Pianeta - Clicca su un pianeta per atterrare" + debug;
                break;
            case PLANET_CARGO:
                if (selectedPlanetIndex != null) {
                    message = "📦 Fase: Carica Cargo - Clicca sui CargoHold per caricare cargo dal pianeta " + (selectedPlanetIndex + 1) + debug;
                } else {
                    message = "📦 Fase: Carica Cargo - Aspetta che tutti scelgano un pianeta" + debug;
                }
                break;
            default:
                message = "🌍 Carta Pianeti" + debug;
                break;
        }
        Platform.runLater(() -> {
            messageLabel.setText(message);
        });
    }

    @FXML
    private void onChoosePlanet() {
        // Metodo rimosso: nessuna azione qui, la selezione avviene tramite i bottoni nella lista pianeti
    }

    @FXML
    private void onReady() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send ready: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending ready request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new ReadyRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error sending ready: " + e.getMessage());
        }
    }

    @FXML
    private void onPass() {
        if (serverStub == null || currentGameName == null || player == null) {
            System.err.println("Cannot send pass: missing server connection or player info");
            return;
        }

        try {
            System.out.println("[SERVER] Sending pass request for player: " + player.getNickname());
            serverStub.createNewRequest(currentGameName, new PassRequest(player.getNickname()));
        } catch (Exception e) {
            System.err.println("Error sending pass: " + e.getMessage());
        }
    }

    @FXML
    private void onQuit() {
        if (mainController != null) {
            mainController.showMainMenu();
        }
    }

    public void refreshFromSnapshot(GameStateSnapshot snapshot) {
        System.out.println("[DEBUG] PlanetsCardController - Refreshing from snapshot");
        this.currentSnapshot = snapshot;
        updatePhaseFromSnapshot(snapshot);
        updateUI();
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        System.out.println("[DEBUG] PlanetsCardController - Property change: " + evt.getPropertyName());
        if ("gameState".equals(evt.getPropertyName()) && evt.getNewValue() instanceof GameStateSnapshot) {
            refreshFromSnapshot((GameStateSnapshot) evt.getNewValue());
        }
    }
}
