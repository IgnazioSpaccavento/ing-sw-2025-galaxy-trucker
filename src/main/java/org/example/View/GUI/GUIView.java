package org.example.View.GUI;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;
import org.example.Game;
import org.example.Player;
import org.example.View.ViewController; // Import ViewController for clarity

public class GUIView extends Application {

    private static GUIController controller;
    private static final Object controllerLock = new Object();
    private static boolean guiReady = false;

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
            FXMLLoader loader = null;
            String[] possiblePaths = {
                    "/org/example/View/GUI/PlayerSetupGUIView.fxml"
            };

            // === INIZIO DEBUG FXML LOADING ===
            System.out.println("--- Tentativo di caricamento FXML ---");
            for (String path : possiblePaths) {
                try {
                    var resource = getClass().getResource(path);
                    System.out.println("Tentativo percorso: " + path + " -> Risorsa: " + (resource != null ? resource.toExternalForm() : "NON TROVATA"));
                    if (resource != null) {
                        loader = new FXMLLoader(resource);
                        System.out.println("FXML caricato con successo da: " + path);
                        break;
                    }
                } catch (Exception e) {
                    System.err.println("Errore con percorso " + path + ": " + e.getMessage());
                    // e.printStackTrace(); // Puoi abilitare questa riga per stack trace più dettagliate se necessario
                }
            }
            System.out.println("--- Fine Tentativo di caricamento FXML ---");
            // === FINE DEBUG FXML LOADING ===


            if (loader == null) {
                System.err.println("File FXML PlayerSetupGUIView.fxml non trovato in nessun percorso valido!");
                throw new RuntimeException("File FXML PlayerSetupGUIView.fxml non trovato in nessun percorso");
            }

            Parent root = loader.load();
            System.out.println("FXML Root caricato dal loader."); // Conferma che load() è andato a buon fine

            controller = loader.getController();
            System.out.println("Controller ottenuto: " + (controller != null ? "SUCCESS" : "NULL"));

            if (controller != null) {
                controller.setStage(stage);
                System.out.println("Stage impostato sul controller");
            }

            Scene scene = new Scene(root, 800, 600);
            stage.setTitle("Galaxy Trucker");
            stage.setScene(scene);
            stage.setResizable(true);

            stage.setOnCloseRequest(event -> System.exit(0));
            stage.show();
            System.out.println("Stage visualizzato con successo");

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

    public void setGame(Game game) {
        this.game = game;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public void renderGame() {
        Platform.runLater(() -> {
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
    