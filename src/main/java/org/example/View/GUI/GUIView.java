package org.example.View.GUI;

import java.io.IOException;
import java.io.InputStream;

import org.example.Game;
import org.example.Player;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import javafx.util.Duration;

public class GUIView extends Application {
    
    private static GUIController controller;
    private Stage primaryStage;
    private Scene currentScene;

    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        
        try {
            // Load the custom font programmatically and defensively
            try (InputStream fontStream = getClass().getResourceAsStream("/fonts/LilitaOne-Regular.ttf")) {
                if (fontStream != null) {
                    Font.loadFont(fontStream, 10);
                } else {
                    System.err.println("Could not find font: /fonts/LilitaOne-Regular.ttf. Using default font.");
                }
            } catch (Exception e) {
                System.err.println("Failed to load font: " + e.getMessage());
            }

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
            Parent root = loader.load();

            controller = loader.getController();

            if (controller != null) {
                controller.setPrimaryStage(primaryStage);
            }

            currentScene = new Scene(root);
            primaryStage.setTitle("Galaxy Trucker - Main Menu");
            primaryStage.setScene(currentScene);
            
            // Set full-screen mode
            primaryStage.setFullScreen(true);
            primaryStage.setFullScreenExitHint("Press ESC to exit full-screen mode");
            
            // Make the stage resizable for better full-screen experience
            primaryStage.setResizable(true);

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

    /**
     * Creates a smooth transition between scenes by changing the root of the existing scene
     * @param newRoot The new FXML root to transition to
     * @param title The new window title
     */
    public static void transitionToScene(Parent newRoot, String title) {
        try {
            if (controller == null || controller.getPrimaryStage() == null || newRoot == null) {
                System.err.println("Transition failed: null controller, stage, or root");
                return;
            }

            Stage stage = controller.getPrimaryStage();
            Scene currentScene = stage.getScene();
            
            if (currentScene == null) {
                System.err.println("No current scene found");
                return;
            }
            
            // Update title
            stage.setTitle(title);
            
            // Get the current root for fade out
            Parent currentRoot = currentScene.getRoot();
            
            // Set up the new root for fade in
            newRoot.setOpacity(0.0);
            newRoot.setScaleX(1.05);
            newRoot.setScaleY(1.05);
            
            // Create fade out transition for current root
            FadeTransition fadeOut = new FadeTransition(Duration.millis(150));
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setNode(currentRoot);
            
            // Create scale out transition
            ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150));
            scaleOut.setFromX(1.0);
            scaleOut.setFromY(1.0);
            scaleOut.setToX(0.95);
            scaleOut.setToY(0.95);
            scaleOut.setNode(currentRoot);
            
            ParallelTransition exitTransition = new ParallelTransition(fadeOut, scaleOut);
            
            // When exit transition finishes, change the root and start enter transition
            exitTransition.setOnFinished(e -> {
                // Change the scene root (this keeps the same window open)
                currentScene.setRoot(newRoot);
                
                // Create fade in transition for new root
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300));
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.setNode(newRoot);
                
                ScaleTransition scaleIn = new ScaleTransition(Duration.millis(300));
                scaleIn.setFromX(1.05);
                scaleIn.setFromY(1.05);
                scaleIn.setToX(1.0);
                scaleIn.setToY(1.0);
                scaleIn.setNode(newRoot);
                
                ParallelTransition enterTransition = new ParallelTransition(fadeIn, scaleIn);
                enterTransition.play();
            });
            
            // Start the exit transition
            exitTransition.play();
            
        } catch (Exception e) {
            System.err.println("Error during transition: " + e.getMessage());
            e.printStackTrace();
            // Fallback to simple root change
            if (controller != null && controller.getPrimaryStage() != null && newRoot != null) {
                Scene scene = controller.getPrimaryStage().getScene();
                if (scene != null) {
                    scene.setRoot(newRoot);
                    controller.getPrimaryStage().setTitle(title);
                }
            }
        }
    }

    /**
     * Creates a slide transition effect by changing the root of the existing scene
     * @param newRoot The new FXML root to transition to
     * @param title The new window title
     * @param slideDirection "left", "right", "up", or "down"
     */
    public static void slideTransitionToScene(Parent newRoot, String title, String slideDirection) {
        try {
            if (controller == null || controller.getPrimaryStage() == null || newRoot == null) {
                System.err.println("Slide transition failed: null controller, stage, or root");
                return;
            }

            Stage stage = controller.getPrimaryStage();
            Scene currentScene = stage.getScene();
            
            if (currentScene == null) {
                System.err.println("No current scene found");
                return;
            }
            
            stage.setTitle(title);
            
            // Get the current root
            Parent currentRoot = currentScene.getRoot();
            
            // Set initial position based on slide direction
            double startX = 0, startY = 0;
            double endX = 0, endY = 0;
            
            switch (slideDirection.toLowerCase()) {
                case "left":
                    startX = -stage.getWidth();
                    break;
                case "right":
                    startX = stage.getWidth();
                    break;
                case "up":
                    startY = -stage.getHeight();
                    break;
                case "down":
                    startY = stage.getHeight();
                    break;
            }
            
            // Set up the new root
            newRoot.setTranslateX(startX);
            newRoot.setTranslateY(startY);
            
            // Create slide out transition for current root
            javafx.animation.TranslateTransition slideOut = 
                new javafx.animation.TranslateTransition(Duration.millis(200));
            slideOut.setToX(-startX);
            slideOut.setToY(-startY);
            slideOut.setNode(currentRoot);
            
            // When slide out finishes, change the root and start slide in
            slideOut.setOnFinished(e -> {
                // Change the scene root (this keeps the same window open)
                currentScene.setRoot(newRoot);
                
                // Create slide in transition
                javafx.animation.TranslateTransition slideIn = 
                    new javafx.animation.TranslateTransition(Duration.millis(400));
                slideIn.setToX(endX);
                slideIn.setToY(endY);
                slideIn.setNode(newRoot);
                
                slideIn.play();
            });
            
            slideOut.play();
            
        } catch (Exception e) {
            System.err.println("Error during slide transition: " + e.getMessage());
            e.printStackTrace();
            // Fallback to simple root change
            if (controller != null && controller.getPrimaryStage() != null && newRoot != null) {
                Scene scene = controller.getPrimaryStage().getScene();
                if (scene != null) {
                    scene.setRoot(newRoot);
                    controller.getPrimaryStage().setTitle(title);
                }
            }
        }
    }

    /**
     * Creates a sophisticated transition with multiple effects by changing the root
     * @param newRoot The new FXML root to transition to
     * @param title The new window title
     */
    public static void sophisticatedTransitionToScene(Parent newRoot, String title) {
        try {
            if (controller == null || controller.getPrimaryStage() == null || newRoot == null) {
                System.err.println("Sophisticated transition failed: null controller, stage, or root");
                return;
            }

            Stage stage = controller.getPrimaryStage();
            Scene currentScene = stage.getScene();
            
            if (currentScene == null) {
                System.err.println("No current scene found");
                return;
            }
            
            stage.setTitle(title);
            
            // Get the current root
            Parent currentRoot = currentScene.getRoot();
            
            // Set up the new root with initial effects
            newRoot.setOpacity(0.0);
            newRoot.setScaleX(0.8);
            newRoot.setScaleY(0.8);
            newRoot.setRotate(-5.0);
            
            // Create fade out for current root
            FadeTransition fadeOut = new FadeTransition(Duration.millis(250));
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setNode(currentRoot);
            
            // When fade out finishes, change the root and start complex transition
            fadeOut.setOnFinished(e -> {
                // Change the scene root (this keeps the same window open)
                currentScene.setRoot(newRoot);
                
                // Create complex transition for new root
                FadeTransition fadeIn = new FadeTransition(Duration.millis(500));
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.setNode(newRoot);
                
                ScaleTransition scaleIn = new ScaleTransition(Duration.millis(500));
                scaleIn.setFromX(0.8);
                scaleIn.setFromY(0.8);
                scaleIn.setToX(1.0);
                scaleIn.setToY(1.0);
                scaleIn.setNode(newRoot);
                
                javafx.animation.RotateTransition rotateIn = new javafx.animation.RotateTransition(Duration.millis(500));
                rotateIn.setFromAngle(-5.0);
                rotateIn.setToAngle(0.0);
                rotateIn.setNode(newRoot);
                
                // Combine all transitions
                ParallelTransition complexTransition = new ParallelTransition(fadeIn, scaleIn, rotateIn);
                
                // Add easing for smoother animation
                complexTransition.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
                
                complexTransition.play();
            });
            
            fadeOut.play();
            
        } catch (Exception e) {
            System.err.println("Error during sophisticated transition: " + e.getMessage());
            e.printStackTrace();
            // Fallback to simple root change
            if (controller != null && controller.getPrimaryStage() != null && newRoot != null) {
                Scene scene = controller.getPrimaryStage().getScene();
                if (scene != null) {
                    scene.setRoot(newRoot);
                    controller.getPrimaryStage().setTitle(title);
                }
            }
        }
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
