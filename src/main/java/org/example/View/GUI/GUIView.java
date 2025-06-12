package org.example.View.GUI;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import org.example.Game;
import org.example.Player;

public class GUIView extends Application {

    private static GUIController controller;
    private static final Object controllerLock = new Object();
    private static boolean guiReady = false;

    // Variabili per il gioco (come TUIView)
    private Game game;
    private Player player;

    public static void launchGUI() {
        launch();
    }

    public static GUIController getController() {
        synchronized (controllerLock) {
            while (!guiReady) {
                try {
                    controllerLock.wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return null;
                }
            }
        }
        return controller;
    }

    @Override
    public void start(Stage stage) throws Exception {
        try {
            // Prova diversi percorsi per il file FXML
            FXMLLoader loader = null;
            String[] possiblePaths = {
                    "/org/example/View/GUI/PlayerSetupGUIView.fxml",
                    "/PlayerSetupGUIView.fxml",
                    "PlayerSetupGUIView.fxml",
                    "/View/GUI/PlayerSetupGUIView.fxml"
            };

            for (String path : possiblePaths) {
                try {
                    var resource = getClass().getResource(path);
                    System.out.println("Trying path: " + path + " -> " + (resource != null ? "FOUND" : "NOT FOUND"));
                    if (resource != null) {
                        loader = new FXMLLoader(resource);
                        System.out.println("Loading FXML from: " + path);
                        break;
                    }
                } catch (Exception e) {
                    System.out.println("Error with path " + path + ": " + e.getMessage());
                }
            }

            if (loader == null) {
                System.err.println("FXML file not found in any location!");
                throw new RuntimeException("File FXML PlayerSetupGUIView.fxml non trovato in nessun percorso");
            }

            Parent root = loader.load();
            System.out.println("FXML loaded successfully");

            controller = loader.getController();
            System.out.println("Controller obtained: " + (controller != null ? "SUCCESS" : "NULL"));

            if (controller != null) {
                controller.setStage(stage);
                System.out.println("Stage set on controller");
            }

            Scene scene = new Scene(root, 800, 600);
            stage.setTitle("Galaxy Trucker");
            stage.setScene(scene);
            stage.setResizable(true);

            stage.setOnCloseRequest(event -> System.exit(0));
            stage.show();
            System.out.println("Stage shown successfully");

            synchronized (controllerLock) {
                guiReady = true;
                controllerLock.notifyAll();
            }

        } catch (Exception e) {
            System.err.println("Errore nel caricamento dell'interfaccia GUI: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }

    // === METODI COME TUIVIEW (per il collegamento con il model) ===

    public void setGame(Game game) {
        this.game = game;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void renderGame() {
        Platform.runLater(() -> {
            // TODO: Aggiorna la GUI con le informazioni del gioco
            if (controller != null) {
                controller.displayMessage("Game state updated");
            }
        });
    }

    public void renderState(String stateName) {
        Platform.runLater(() -> {
            if (controller != null) {
                controller.displayMessage("Current State: " + stateName);
            }
        });
    }
}