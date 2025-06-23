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

public class GUIView extends Application {
    
    private static GUIController controller;
    private Stage primaryStage;
    private Scene currentScene;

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
            System.out.println("DEBUG: transitionToScene called with title: " + title + ", root: " + newRoot);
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
                System.out.println("DEBUG: transitionToScene exitTransition finished, setting new root");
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
                enterTransition.setOnFinished(ev -> System.out.println("DEBUG: transitionToScene enterTransition finished"));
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

    public static void slideTransitionToScene(Parent newRoot, String title, String slideDirection) {
        try {
            System.out.println("DEBUG: slideTransitionToScene called with title: " + title + ", direction: " + slideDirection + ", root: " + newRoot);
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
                System.out.println("DEBUG: slideTransitionToScene slideOut finished, setting new root");
                currentScene.setRoot(newRoot);
                javafx.animation.TranslateTransition slideIn = 
                    new javafx.animation.TranslateTransition(Duration.millis(400));
                slideIn.setToX(endX);
                slideIn.setToY(endY);
                slideIn.setNode(newRoot);
                slideIn.setOnFinished(ev -> System.out.println("DEBUG: slideTransitionToScene slideIn finished"));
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

    public void displayError(String error) {
        if (controller != null) {
            controller.displayError(error);
        }
    }

    public static void launchGUI(String[] args) {
        launch(args);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
