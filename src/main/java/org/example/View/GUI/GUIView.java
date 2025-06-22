package org.example.View.GUI;

import java.io.IOException;

import org.example.Game;
import org.example.Player;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class GUIView extends Application {
    
    private static GUIController controller;
    private Stage primaryStage;

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
            Parent root = loader.load();

            controller = loader.getController();

            if (controller != null) {
                controller.setPrimaryStage(primaryStage);
            }

            Scene scene = new Scene(root, 600, 500);
            primaryStage.setTitle("Galaxy Trucker - Main Menu");
            primaryStage.setScene(scene);
            primaryStage.setResizable(false);

            primaryStage.show();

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

    @Override
    public void stop() throws Exception {
        super.stop();

        if (controller != null) {
            controller.cleanup();
        }
        
        System.out.println("GUI application stopped");
    }

    public static GUIController getController() {
        if (controller == null) {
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

    public void setGameContext(Game game, Player player) {
        if (controller != null) {
            controller.setGameContext(game, player);
        }
    }

    public void displayMessage(String message) {
        if (controller != null) {
            controller.displayMessage(message);
        }
    }

    public void displayError(String error) {
        if (controller != null) {
            controller.displayError(error);
        }
    }

    public String getUserInput(String prompt) {
        if (controller != null) {
            return controller.getUserInput(prompt);
        }
        return "";
    }

    public int selectFromOptions(String prompt, java.util.List<String> options) {
        if (controller != null) {
            return controller.selectFromOptions(prompt, options);
        }
        return 0;
    }

    public int getIntInput(String prompt) {
        if (controller != null) {
            return controller.getIntInput(prompt);
        }
        return 0;
    }

    public static void launchGUI(String[] args) {
        launch(args);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
