package org.example.View.GUI;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.Parent;
import javafx.stage.Stage;

public class GUIView extends Application {

    private static GUIController controller;
    private static final Object controllerLock = new Object();
    private static boolean guiReady = false;

    public static void launchGUI() {
        launch(); // avvia JavaFX
    }

    // Metodo per ottenere il controller (utile per il resto dell'applicazione)
    public static GUIController getController() {
        // Aspetta che il controller sia pronto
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
            // Carica il file FXML esistente
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/View/GUI/PlayerSetupGUIView.fxml"));
            Parent root = loader.load();

            // Ottieni il controller dal loader
            controller = loader.getController();

            // Passa il riferimento al Stage al controller
            if (controller != null) {
                controller.setStage(stage);
            }

            // Configura la scena e il palco
            Scene scene = new Scene(root, 800, 600);
            stage.setTitle("Galaxy Trucker");
            stage.setScene(scene);
            stage.setResizable(true);

            // Configura il comportamento di chiusura
            stage.setOnCloseRequest(event -> {
                // Qui puoi aggiungere logica di cleanup se necessario
                System.exit(0);
            });

            stage.show();

            // Notifica che la GUI è pronta
            synchronized (controllerLock) {
                guiReady = true;
                controllerLock.notifyAll();
            };

        } catch (Exception e) {
            System.err.println("Errore nel caricamento dell'interfaccia GUI: " + e.getMessage());
            e.printStackTrace();
            throw e;
        }
    }
}