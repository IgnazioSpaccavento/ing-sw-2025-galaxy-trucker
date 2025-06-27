package org.example.View.GUI;

import java.io.IOException;
import java.io.InputStream;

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

/**
 * Main GUI view class for the Galaxy Trucker application.
 *
 * This class extends JavaFX Application and manages the primary window, scene transitions,
 * and the main GUI controller. It provides various transition effects between different
 * scenes and handles the application lifecycle.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class GUIView extends Application {
    
    /** The main GUI controller instance */
    private static GUIController controller;
    /** The primary stage of the application */
    private Stage primaryStage;
    /** The current scene being displayed */
    private Scene currentScene;

    /**
     * Initializes and starts the GUI application.
     *
     * This method sets up the primary stage, loads the main menu FXML, initializes
     * the controller, and configures the window properties including full-screen mode.
     *
     * @param primaryStage the primary stage provided by JavaFX
     * @throws Exception if there's an error during initialization
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        this.primaryStage = primaryStage;
        
        try {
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

            primaryStage.setFullScreen(true);
            primaryStage.setFullScreenExitHint("Press ESC to exit full-screen mode");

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

    /**
     * Performs cleanup when the application is stopped.
     *
     * This method is called when the application is shutting down and ensures
     * proper cleanup of resources.
     *
     * @throws Exception if there's an error during cleanup
     */
    @Override
    public void stop() throws Exception {
        super.stop();

        if (controller != null) {
            controller.cleanup();
        }
        
        System.out.println("GUI application stopped");
    }

    /**
     * Gets the main GUI controller instance.
     *
     * If the controller hasn't been created yet, this method will create it
     * by loading the main menu FXML.
     *
     * @return the GUI controller instance
     * @throws RuntimeException if the controller cannot be created
     */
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
     * Creates a smooth transition between scenes with fade and scale effects.
     *
     * This method provides a visually appealing transition between different scenes
     * by applying fade and scale animations to the scene roots.
     *
     * @param newRoot the new FXML root to transition to
     * @param title the new window title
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
            stage.setTitle(title);
            Parent currentRoot = currentScene.getRoot();
            newRoot.setOpacity(0.0);
            newRoot.setScaleX(1.05);
            newRoot.setScaleY(1.05);
            FadeTransition fadeOut = new FadeTransition(Duration.millis(150));
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setNode(currentRoot);
            ScaleTransition scaleOut = new ScaleTransition(Duration.millis(150));
            scaleOut.setFromX(1.0);
            scaleOut.setFromY(1.0);
            scaleOut.setToX(0.95);
            scaleOut.setToY(0.95);
            scaleOut.setNode(currentRoot);
            ParallelTransition exitTransition = new ParallelTransition(fadeOut, scaleOut);
            exitTransition.setOnFinished(e -> {
                currentScene.setRoot(newRoot);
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
                enterTransition.setOnFinished(ev -> System.out.println("transitionToScene enterTransition finished"));
                enterTransition.play();
            });
            exitTransition.play();
        } catch (Exception e) {
            System.err.println("Error during transition: " + e.getMessage());
            e.printStackTrace();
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
     * Creates a slide transition between scenes.
     *
     * This method provides a sliding animation effect when transitioning between scenes.
     * The direction of the slide can be specified as "left", "right", "up", or "down".
     *
     * @param newRoot the new FXML root to transition to
     * @param title the new window title
     * @param slideDirection the direction of the slide ("left", "right", "up", "down")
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
            Parent currentRoot = currentScene.getRoot();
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
            newRoot.setTranslateX(startX);
            newRoot.setTranslateY(startY);
            javafx.animation.TranslateTransition slideOut = 
                new javafx.animation.TranslateTransition(Duration.millis(200));
            slideOut.setToX(-startX);
            slideOut.setToY(-startY);
            slideOut.setNode(currentRoot);
            slideOut.setOnFinished(e -> {
                currentScene.setRoot(newRoot);
                javafx.animation.TranslateTransition slideIn = 
                    new javafx.animation.TranslateTransition(Duration.millis(400));
                slideIn.setToX(endX);
                slideIn.setToY(endY);
                slideIn.setNode(newRoot);
                slideIn.setOnFinished(ev -> System.out.println("slideTransitionToScene slideIn finished"));
                slideIn.play();
            });
            slideOut.play();
        } catch (Exception e) {
            System.err.println("Error during slide transition: " + e.getMessage());
            e.printStackTrace();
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
     * Performs a sophisticated transition between scenes with fade, scale, and rotation effects.
     * This method provides a visually complex transition between different scenes by applying fade, scale, and rotation animations to the scene roots.
     *
     * @param newRoot the new FXML root to transition to
     * @param title the new window title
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

            Parent currentRoot = currentScene.getRoot();

            newRoot.setOpacity(0.0);
            newRoot.setScaleX(0.8);
            newRoot.setScaleY(0.8);
            newRoot.setRotate(-5.0);

            FadeTransition fadeOut = new FadeTransition(Duration.millis(250));
            fadeOut.setFromValue(1.0);
            fadeOut.setToValue(0.0);
            fadeOut.setNode(currentRoot);

            fadeOut.setOnFinished(e -> {
                currentScene.setRoot(newRoot);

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

                ParallelTransition complexTransition = new ParallelTransition(fadeIn, scaleIn, rotateIn);

                complexTransition.setInterpolator(javafx.animation.Interpolator.EASE_OUT);
                
                complexTransition.play();
            });
            
            fadeOut.play();
            
        } catch (Exception e) {
            System.err.println("Error during sophisticated transition: " + e.getMessage());
            e.printStackTrace();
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
     * Displays an error message using the main GUI controller.
     *
     * @param error the error message to display
     */
    public void displayError(String error) {
        if (controller != null) {
            controller.displayError(error);
        }
    }

    /**
     * Launches the GUI application with the specified arguments.
     *
     * @param args the command-line arguments
     */
    public static void launchGUI(String[] args) {
        launch(args);
    }

    /**
     * The main entry point for the GUI application.
     *
     * @param args the command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }
}
