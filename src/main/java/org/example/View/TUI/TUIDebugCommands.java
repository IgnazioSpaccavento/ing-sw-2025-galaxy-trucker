package org.example.View.TUI;

/**
 * Classe di utilità per gestire i comandi di debug del sistema di rendering TUI.
 * Fornisce comandi per monitorare e controllare il rendering a 60 FPS.
 */
public class TUIDebugCommands {
    private final TUIController controller;

    public TUIDebugCommands(TUIController controller) {
        this.controller = controller;
    }

    /**
     * Processa un comando di debug
     * @param command Il comando da processare
     * @return true se il comando è stato riconosciuto e processato
     */
    public boolean processDebugCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }

        String[] parts = command.trim().toLowerCase().split("\\s+");
        String baseCommand = parts[0];

        switch (baseCommand) {
            case "-debug":
                handleDebugCommand(parts);
                return true;
            case "-fps":
                showFpsInfo();
                return true;
            case "-render":
                handleRenderCommand(parts);
                return true;
            case "-help-debug":
                showDebugHelp();
                return true;
            default:
                return false;
        }
    }

    /**
     * Gestisce i comandi di debug generali
     */
    private void handleDebugCommand(String[] parts) {
        if (parts.length < 2) {
            controller.displayMessage("Uso: -debug [on|off|info]");
            return;
        }

        switch (parts[1]) {
            case "on":
                controller.setDebugMode(true);
                break;
            case "off":
                controller.setDebugMode(false);
                break;
            case "info":
                showDebugInfo();
                break;
            default:
                controller.displayMessage("Opzioni debug: on, off, info");
                break;
        }
    }

    /**
     * Gestisce i comandi di rendering
     */
    private void handleRenderCommand(String[] parts) {
        if (parts.length < 2) {
            controller.displayMessage("Uso: -render [pause|resume|info|force]");
            return;
        }

        switch (parts[1]) {
            case "pause":
                controller.pauseRendering(true);
                break;
            case "resume":
                controller.pauseRendering(false);
                break;
            case "info":
                showRenderInfo();
                break;
            case "force":
                controller.forceUpdate();
                controller.displayMessage("Rendering forzato");
                break;
            default:
                controller.displayMessage("Opzioni render: pause, resume, info, force");
                break;
        }
    }

    /**
     * Mostra informazioni sugli FPS
     */
    private void showFpsInfo() {
        if (controller.isRenderingSystemActive()) {
            int fps = controller.getCurrentFps();
            controller.displayMessage("═══ INFORMAZIONI FPS ═══");
            controller.displayMessage("FPS correnti: " + fps);
            controller.displayMessage("Target FPS: 60");
            controller.displayMessage("Sistema rendering: ATTIVO");
        } else {
            controller.displayMessage("Sistema di rendering a 60 FPS non attivo");
        }
    }

    /**
     * Mostra informazioni di debug dettagliate
     */
    private void showDebugInfo() {
        controller.displayMessage("═══ INFORMAZIONI DEBUG ═══");
        controller.displayMessage("Sistema rendering attivo: " + controller.isRenderingSystemActive());
        
        if (controller.isRenderingSystemActive()) {
            controller.displayMessage("FPS correnti: " + controller.getCurrentFps());
            controller.displayMessage("Thread rendering: ATTIVO");
        } else {
            controller.displayMessage("Modalità: Rendering tradizionale");
        }
        
        controller.displayMessage("Gioco inizializzato: " + controller.isReady());
        if (controller.getGame() != null && controller.getGame().getCurrState() != null) {
            controller.displayMessage("Stato corrente: " + controller.getGame().getCurrState().stateToString());
        }
        controller.displayMessage("═════════════════════════");
    }

    /**
     * Mostra informazioni dettagliate sul rendering
     */
    private void showRenderInfo() {
        controller.displayMessage("═══ INFORMAZIONI RENDERING ═══");
        
        if (controller.isRenderingSystemActive()) {
            controller.displayMessage("Stato: ATTIVO");
            controller.displayMessage("FPS: " + controller.getCurrentFps() + "/60");
            controller.displayMessage("Modalità: Buffer matrice caratteri");
            controller.displayMessage("Dimensioni buffer: 120x40 (default)");
        } else {
            controller.displayMessage("Stato: NON ATTIVO");
            controller.displayMessage("Modalità: Rendering diretto");
        }
        
        controller.displayMessage("═══════════════════════════════");
    }

    /**
     * Mostra l'aiuto per i comandi di debug
     */
    private void showDebugHelp() {
        controller.displayMessage("═══ COMANDI DEBUG DISPONIBILI ═══");
        controller.displayMessage("-debug on/off    - Abilita/disabilita modalità debug");
        controller.displayMessage("-debug info      - Mostra informazioni di debug");
        controller.displayMessage("-fps             - Mostra informazioni FPS");
        controller.displayMessage("-render pause    - Pausa il rendering");
        controller.displayMessage("-render resume   - Riprende il rendering");
        controller.displayMessage("-render info     - Info sul sistema di rendering");
        controller.displayMessage("-render force    - Forza un aggiornamento");
        controller.displayMessage("-help-debug      - Mostra questo aiuto");
        controller.displayMessage("═══════════════════════════════════");
    }

    /**
     * Verifica se una stringa è un comando di debug
     */
    public static boolean isDebugCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }
        
        String cmd = command.trim().toLowerCase();
        return cmd.startsWith("-debug") || 
               cmd.startsWith("-fps") || 
               cmd.startsWith("-render") || 
               cmd.equals("-help-debug");
    }
} 