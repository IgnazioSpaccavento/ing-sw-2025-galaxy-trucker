//package org.example.View.GUI;
//
//import javafx.application.Platform;
//import javafx.fxml.FXML;
//import javafx.scene.control.Label;
//import javafx.scene.image.ImageView;
//import javafx.scene.layout.GridPane;
//import javafx.scene.layout.HBox;
//import javafx.scene.layout.VBox;
//import javafx.stage.Stage;
//import javafx.scene.layout.StackPane;
//
//import org.example.Game;
//import org.example.Player;
//import org.example.Network.Server.VirtualServer;
//import org.example.Network.Client.VirtualView;
//import org.example.Network.DTO.GameStateSnapshot;
//import org.example.Network.DTO.Component.ComponentData;
//import org.example.Network.DTO.PlayerShipData;
//
//import java.beans.PropertyChangeEvent;
//import java.beans.PropertyChangeListener;
//import java.util.Map;
//import java.util.Timer;
//import java.util.TimerTask;
//
//public class DrawCardController implements PropertyChangeListener {
//    @FXML private GridPane playerShipGrid;
//    @FXML private ImageView deckImage;
//    @FXML private HBox opponentShipsContainer;
//
//    private Stage primaryStage;
//    private VirtualServer serverStub;
//    private String currentGameName;
//    private String currentNickname;
//    private Game game;
//    private Player player;
//    private ComponentData[][] currentShipGrid;
//    private GameStateSnapshot currentSnapshot;
//    private VirtualView virtualView;
//    private Timer refreshTimer;
//
//    public void setPrimaryStage(Stage stage) {
//        this.primaryStage = stage;
//    }
//
//    // Metodi setter per ricevere i dati dal GUIController
//    public void setServerStub(VirtualServer serverStub) {
//        this.serverStub = serverStub;
//    }
//
//    public void setCurrentGameName(String gameName) {
//        this.currentGameName = gameName;
//    }
//
//    public void setCurrentNickname(String nickname) {
//        this.currentNickname = nickname;
//    }
//
//    public void setGame(Game game) {
//        this.game = game;
//        // Registra questo controller per ricevere eventi di PropertyChange
//        if (this.game != null) {
//            this.game.addPropertyChangeListener(this);
//        }
//    }
//
//    public void setPlayer(Player player) {
//        this.player = player;
//    }
//
//    public void setCurrentShipGrid(ComponentData[][] shipGrid) {
//        this.currentShipGrid = shipGrid;
//    }
//
//    public void setCurrentSnapshot(GameStateSnapshot snapshot) {
//        this.currentSnapshot = snapshot;
//    }
//
//    public void setVirtualView(VirtualView virtualView) {
//        this.virtualView = virtualView;
//    }
//
//    @FXML
//    public void initialize() {
//        System.out.println("DEBUG: DrawCardController initialized");
//    }
//
//    // Metodo chiamato dopo aver impostato tutti i dati
//    public void initializeWithData() {
//        System.out.println("DEBUG: DrawCardController initializeWithData called");
//
//        // Visualizza la nave del giocatore
//        if (currentShipGrid != null) {
//            displayPlayerShip();
//        }
//
//        // Visualizza le navi degli avversari
//        if (currentSnapshot != null && currentSnapshot.getOtherPlayersShips() != null) {
//            displayOpponentShips(currentSnapshot.getOtherPlayersShips());
//        }
//
//        // Avvia il refresh automatico per rimanere aggiornato
//        startAutoRefresh();
//
//        System.out.println("DEBUG: DrawCardController fully initialized with game data");
//    }
//
//    private void displayPlayerShip() {
//        if (playerShipGrid == null || currentShipGrid == null) {
//            return;
//        }
//
//        Platform.runLater(() -> {
//            playerShipGrid.getChildren().clear();
//
//            // Visualizza solo le posizioni valide della nave
//            for (int gameRow = 5; gameRow <= 9; gameRow++) {
//                for (int gameCol = 4; gameCol <= 10; gameCol++) {
//                    if (isValidShipPosition(gameRow, gameCol)) {
//                        ComponentData comp = currentShipGrid[gameRow][gameCol];
//
//                        if (comp != null && comp.getId() != -1) {
//                            ImageView img = ComponentImageManager.getImageForComponent(comp, 25, 25);
//                            if (img != null) {
//                                int gridCol = gameCol - 4;
//                                int gridRow = gameRow - 5;
//                                playerShipGrid.add(img, gridCol, gridRow);
//                            }
//                        }
//                    }
//                }
//            }
//        });
//    }
//
//    private void displayOpponentShips(Map<String, PlayerShipData> opponentShips) {
//        if (opponentShipsContainer == null || opponentShips == null) {
//            return;
//        }
//
//        Platform.runLater(() -> {
//            opponentShipsContainer.getChildren().clear();
//
//            for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
//                String playerName = entry.getKey();
//                PlayerShipData shipData = entry.getValue();
//
//                // Crea container per ogni giocatore
//                VBox shipContainer = new VBox(5);
//                shipContainer.setAlignment(javafx.geometry.Pos.CENTER);
//
//                Label nameLabel = new Label(playerName);
//                nameLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: white; -fx-font-weight: bold;");
//
//                if (shipData != null) {
//                    GridPane shipGrid = createMiniShipGrid(shipData);
//                    shipContainer.getChildren().addAll(nameLabel, shipGrid);
//                } else {
//                    shipContainer.getChildren().add(nameLabel);
//                }
//
//                opponentShipsContainer.getChildren().add(shipContainer);
//            }
//        });
//    }
//
//    private GridPane createMiniShipGrid(PlayerShipData shipData) {
//        GridPane miniGrid = new GridPane();
//        ComponentData[][] gridData = shipData.getShipGrid();
//        String playerColor = shipData.getPlayerColor();
//
//        if (gridData != null) {
//            for (int row = 0; row < gridData.length; row++) {
//                for (int col = 0; col < gridData[row].length; col++) {
//                    ComponentData comp = gridData[row][col];
//                    if (comp != null && comp.getId() != -1) {
//                        ImageView img;
//                        if (comp.getId() == 0 && "Cabine".equals(comp.getType())) {
//                            img = ComponentImageManager.getImageForComponent(comp, 15, 15, 0, playerColor);
//                        } else {
//                            img = ComponentImageManager.getImageForComponent(comp, 15, 15);
//                        }
//
//                        if (img != null) {
//                            miniGrid.add(img, col, row);
//                        }
//                    }
//                }
//            }
//        }
//        return miniGrid;
//    }
//
//    private boolean isValidShipPosition(int row, int col) {
//        switch (row) {
//            case 5: return col == 7;
//            case 6: return col >= 6 && col <= 8;
//            case 7: return col >= 5 && col <= 9;
//            case 8: return col >= 5 && col <= 9;
//            case 9: return (col >= 5 && col <= 6) || (col >= 8 && col <= 9);
//            default: return false;
//        }
//    }
//
//    private void startAutoRefresh() {
//        if (refreshTimer != null) {
//            refreshTimer.cancel();
//        }
//
//        refreshTimer = new Timer(true);
//        refreshTimer.scheduleAtFixedRate(new TimerTask() {
//            @Override
//            public void run() {
//                refreshGameState();
//            }
//        }, 1000, 2000); // Refresh ogni 2 secondi
//    }
//
//    private void refreshGameState() {
//        if (serverStub == null || currentGameName == null || currentNickname == null) {
//            return;
//        }
//
//        try {
//            GameStateSnapshot snapshot = serverStub.getGameSnapshot(currentGameName, currentNickname);
//            if (snapshot != null) {
//                Platform.runLater(() -> {
//                    currentSnapshot = snapshot;
//
//                    // Aggiorna la visualizzazione
//                    if (snapshot.getPlayerShip() != null) {
//                        currentShipGrid = snapshot.getPlayerShip().getShipGrid();
//                        displayPlayerShip();
//                    }
//
//                    if (snapshot.getOtherPlayersShips() != null) {
//                        displayOpponentShips(snapshot.getOtherPlayersShips());
//                    }
//                });
//            }
//        } catch (Exception e) {
//            System.err.println("Error refreshing game state in DrawCard: " + e.getMessage());
//        }
//    }
//
//    @Override
//    public void propertyChange(PropertyChangeEvent evt) {
//        System.out.println("DEBUG: DrawCardController received property change: " + evt.getPropertyName());
//
//        // Gestisci i cambiamenti di stato del gioco
//        Platform.runLater(() -> {
//            switch (evt.getPropertyName()) {
//                case "gameStateSnapshot":
//                    GameStateSnapshot snapshot = (GameStateSnapshot) evt.getNewValue();
//                    if (snapshot != null) {
//                        currentSnapshot = snapshot;
//
//                        // Aggiorna la visualizzazione
//                        if (snapshot.getPlayerShip() != null) {
//                            currentShipGrid = snapshot.getPlayerShip().getShipGrid();
//                            displayPlayerShip();
//                        }
//
//                        if (snapshot.getOtherPlayersShips() != null) {
//                            displayOpponentShips(snapshot.getOtherPlayersShips());
//                        }
//                    }
//                    break;
//
//                case "gameState":
//                    // Gestisci eventuali cambiamenti di stato
//                    if (game != null && game.getCurrState() != null) {
//                        String newState = game.getCurrState().stateToString();
//                        System.out.println("DEBUG: DrawCard state changed to: " + newState);
//                    }
//                    break;
//            }
//        });
//    }
//
//    public void cleanup() {
//        if (refreshTimer != null) {
//            refreshTimer.cancel();
//            refreshTimer = null;
//        }
//
//        if (game != null) {
//            game.removePropertyChangeListener(this);
//        }
//    }
//}