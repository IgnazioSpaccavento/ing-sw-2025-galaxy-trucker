package org.example.View.GUI;

import java.io.IOException;

import org.example.Game;
import org.example.Player;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Classe principale per la GUI di Galaxy Trucker
 * Estende Application per essere l'applicazione JavaFX principale
 * Gestisce l'inizializzazione della GUI e la comunicazione con il controller
 */
public class GUIView extends Application {
    
    private static GUIController controller;
    private Stage primaryStage;
    
    /**
     * Metodo principale di inizializzazione JavaFX
     * Viene chiamato automaticamente quando l'applicazione viene avviata
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        
        try {
            // Carica la schermata principale
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
            Parent root = loader.load();
            
            // Ottiene il controller
            controller = loader.getController();
            
            // Configura il controller con il primary stage
            if (controller != null) {
                controller.setPrimaryStage(primaryStage);
            }
            
            // Configura la scena principale
            Scene scene = new Scene(root, 600, 500);
            primaryStage.setTitle("Galaxy Trucker - Main Menu");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);
            
            // Mostra la finestra
            primaryStage.show();
            
            // Inizializza il controller
            if (controller != null) {
                controller.initialize();
            }
            
        } catch (IOException e) {
            System.err.println("Failed to load GUI: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        } catch (Exception e) {
            System.err.println("Error starting GUI: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
    
    /**
     * Metodo chiamato quando l'applicazione viene chiusa
     */
    @Override
    public void stop() throws Exception {
        super.stop();
        
        // Cleanup del controller
        if (controller != null) {
            // TODO: Implementare cleanup se necessario
        }
        
        System.out.println("GUI application stopped");
    }
    
    /**
     * Metodo per ottenere il controller principale
     * Usato dal ClientFactory per ottenere il controller
     */
    public static GUIController getController() {
        if (controller == null) {
            // Se il controller non è ancora stato inizializzato,
            // crea un'istanza temporanea
            try {
                FXMLLoader loader = new FXMLLoader(GUIView.class.getResource("/main_menu.fxml"));
                Parent root = loader.load();
                controller = loader.getController();
            } catch (IOException e) {
                throw new RuntimeException("Failed to create GUI controller", e);
            }
        }
        return controller;
    }
    
    /**
     * Metodo per aggiornare la vista del gioco
     * Chiamato quando il modello del gioco cambia
     */
    public void updateGameView() {
        if (controller != null) {
            controller.updateGameView();
        }
    }
    
    /**
     * Metodo per impostare il contesto del gioco
     * Chiamato quando il gioco viene inizializzato
     */
    public void setGameContext(Game game, Player player) {
        if (controller != null) {
            controller.setGameContext(game, player);
        }
    }
    
    /**
     * Metodo per mostrare un messaggio
     */
    public void displayMessage(String message) {
        if (controller != null) {
            controller.displayMessage(message);
        }
    }
    
    /**
     * Metodo per mostrare un errore
     */
    public void displayError(String error) {
        if (controller != null) {
            controller.displayError(error);
        }
    }
    
    /**
     * Metodo per ottenere input dall'utente
     */
    public String getUserInput(String prompt) {
        if (controller != null) {
            return controller.getUserInput(prompt);
        }
        return "";
    }
    
    /**
     * Metodo per selezionare da una lista di opzioni
     */
    public int selectFromOptions(String prompt, java.util.List<String> options) {
        if (controller != null) {
            return controller.selectFromOptions(prompt, options);
        }
        return 0;
    }
    
    /**
     * Metodo per ottenere input numerico
     */
    public int getIntInput(String prompt) {
        if (controller != null) {
            return controller.getIntInput(prompt);
        }
        return 0;
    }
    
    /**
     * Metodo per avviare l'applicazione GUI
     * Può essere chiamato per avviare la GUI in modo indipendente
     */
    public static void launchGUI(String[] args) {
        launch(args);
    }
    
    /**
     * Metodo main per avviare l'applicazione
     * Non necessario se l'applicazione viene avviata tramite ClientFactory
     */
    public static void main(String[] args) {
        launch(args);
    }
}
