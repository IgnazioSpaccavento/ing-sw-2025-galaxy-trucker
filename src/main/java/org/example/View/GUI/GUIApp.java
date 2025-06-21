package org.example.View.GUI;

/**
 * Classe principale per avviare l'applicazione GUI di Galaxy Trucker
 * Questa classe è referenziata nel pom.xml come mainClass per il plugin JavaFX
 */
public class GUIApp {
    
    /**
     * Metodo main per avviare l'applicazione GUI
     * Questo metodo viene chiamato dal plugin JavaFX Maven
     */
    public static void main(String[] args) {
        try {
            // Avvia l'applicazione JavaFX
            GUIView.launchGUI(args);
        } catch (Exception e) {
            System.err.println("Failed to launch GUI application: " + e.getMessage());
            e.printStackTrace();
            System.exit(1);
        }
    }
} 