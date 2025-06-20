package org.example.View.TUI;

import org.jline.utils.InfoCmp;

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
            case "-terminal":
                showTerminalInfo();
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
        controller.displayMessage("-terminal      - Mostra informazioni terminale JLine");
        controller.displayMessage("═══════════════════════════════════");
    }

    /**
     * Mostra informazioni dettagliate sul sistema di rendering
     */
    private void showRenderingInfo() {
        try {
            StringBuilder info = new StringBuilder();
            info.append("\n🎮 === INFORMAZIONI SISTEMA RENDERING === 🎮\n");
            
            if (controller.renderer != null) {
                info.append("📊 Renderer: ATTIVO\n");
                info.append("⏱️  Ultimo tempo di rendering: ").append(controller.renderer.getLastRenderTime()).append(" ms\n");
                info.append("🖥️  Dimensioni buffer: ").append(controller.renderer.getScreenBuffer().getWidth())
                    .append("x").append(controller.renderer.getScreenBuffer().getHeight()).append("\n");
                info.append("📺 Terminale: ").append(controller.renderer.getTerminalInfo()).append("\n");
                info.append("🔧 JLine attivo: ").append(controller.renderer.isUsingJLine() ? "SÌ" : "NO").append("\n");
                info.append("🎯 Input bar visibile: ").append(controller.renderer.isShowingInputBar() ? "SÌ" : "NO").append("\n");
            } else {
                info.append("❌ Renderer: NON ATTIVO\n");
            }
            
            if (controller.renderThread != null) {
                info.append("🧵 Thread rendering: ").append(controller.renderThread.isRunning() ? "ATTIVO" : "INATTIVO").append("\n");
                info.append("📈 FPS target: 60\n");
                info.append("⚡ Modalità: Real-time rendering\n");
            } else {
                info.append("❌ Thread rendering: NON ATTIVO\n");
            }
            
            // Informazioni sul terminale JLine
            if (controller.terminal != null) {
                info.append("📱 Terminale JLine:\n");
                info.append("   - Tipo: ").append(controller.terminal.getType()).append("\n");
                info.append("   - Dimensioni: ").append(controller.terminal.getWidth())
                    .append("x").append(controller.terminal.getHeight()).append("\n");
                info.append("🎨 Colori supportati: ").append(controller.terminal.getNumericCapability(InfoCmp.Capability.max_colors)).append("\n");
                
                // Capacità del terminale
                info.append("🎨 Colori supportati: ").append(controller.terminal.getNumericCapability(InfoCmp.Capability.max_colors)).append("\n");
                
                // Informazioni sul sistema
                info.append("💻 Sistema: ").append(System.getProperty("os.name")).append("\n");
                
                // Dimensioni buffer vs terminale
                if (controller.renderer != null) {
                    info.append("📊 Buffer rendering: ").append(controller.renderer.getScreenBuffer().getWidth())
                        .append("x").append(controller.renderer.getScreenBuffer().getHeight()).append("\n");
                    
                    boolean optimal = (controller.terminal.getWidth() == controller.renderer.getScreenBuffer().getWidth()) &&
                                    (controller.terminal.getHeight() - 1 == controller.renderer.getScreenBuffer().getHeight());
                    info.append("✅ Dimensioni ottimali: ").append(optimal ? "SÌ" : "NO").append("\n");
                }
                
            } else {
                info.append("❌ JLine non attivo\n");
                info.append("📝 Usando terminale standard\n");
                info.append("⚠️  Performance ridotte\n");
            }
            
            info.append("\n💡 Comandi disponibili: -fps, -debug on/off, -render pause/resume, -terminal\n");
            System.out.println(info.toString());
            
        } catch (Exception e) {
            System.err.println("Errore nel mostrare le informazioni di rendering: " + e.getMessage());
        }
    }

    /**
     * Mostra informazioni specifiche sul terminale JLine
     */
    private void showTerminalInfo() {
        try {
            StringBuilder info = new StringBuilder();
            info.append("\n🖥️ === INFORMAZIONI TERMINALE === 🖥️\n");
            
            if (controller.terminal != null) {
                info.append("📊 JLine attivo: SÌ\n");
                info.append("🔧 Tipo terminale: ").append(controller.terminal.getType()).append("\n");
                info.append("📐 Dimensioni: ").append(controller.terminal.getWidth())
                    .append("x").append(controller.terminal.getHeight()).append("\n");
                
                // Capacità del terminale
                info.append("🎨 Colori supportati: ").append(controller.terminal.getNumericCapability(InfoCmp.Capability.max_colors)).append("\n");
                
                // Informazioni sul sistema
                info.append("💻 Sistema: ").append(System.getProperty("os.name")).append("\n");
                
                // Dimensioni buffer vs terminale
                if (controller.renderer != null) {
                    info.append("📊 Buffer rendering: ").append(controller.renderer.getScreenBuffer().getWidth())
                        .append("x").append(controller.renderer.getScreenBuffer().getHeight()).append("\n");
                    
                    boolean optimal = (controller.terminal.getWidth() == controller.renderer.getScreenBuffer().getWidth()) &&
                                    (controller.terminal.getHeight() - 1 == controller.renderer.getScreenBuffer().getHeight());
                    info.append("✅ Dimensioni ottimali: ").append(optimal ? "SÌ" : "NO").append("\n");
                }
                
            } else {
                info.append("❌ JLine non attivo\n");
                info.append("📝 Usando terminale standard\n");
                info.append("⚠️  Performance ridotte\n");
            }
            
            System.out.println(info.toString());
            
        } catch (Exception e) {
            System.err.println("Errore nel mostrare le informazioni del terminale: " + e.getMessage());
        }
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
               cmd.equals("-help-debug") ||
               cmd.equals("-terminal");
    }
} 