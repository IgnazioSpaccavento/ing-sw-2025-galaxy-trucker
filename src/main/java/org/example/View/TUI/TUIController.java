package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.util.List;
import java.util.Scanner;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

public class TUIController implements ViewController {
    private final Scanner scanner;
    private TUIView tuiView;
    private Game game;
    private Player player;

    // Nuovo sistema di rendering
    private TUIRenderer renderer;
    private TUIRenderThread renderThread;
    private TUIDebugCommands debugCommands;

    private boolean isRemoteClient = false;
    private boolean isInitialized = false;
    private boolean suppressUpdate = false;
    private long lastUpdateTime = 0;
    private static final long MIN_UPDATE_INTERVAL = 500;

    public TUIController() {
        scanner = new Scanner(System.in);
        debugCommands = new TUIDebugCommands(this);
    }

    @Override
    public void setGameContext(Object game, Object player) {
        try {
            this.game = (Game) game;
            this.player = (Player) player;

            if (this.game != null && this.player != null) {
                this.tuiView = new TUIView(this.game, this.player);

                // Inizializza il nuovo sistema di rendering
                initializeRenderingSystem();

                if (!isRemoteClient) {
                    this.game.removePropertyChangeListener(this);
                    this.game.addPropertyChangeListener(this);
                }

                isInitialized = true;
                displayMessage("Game context initialized for player: " + this.player.getNickname());
                updateGameView();
            } else {
                displayError("Failed to initialize game context: null game or player");
            }
        } catch (ClassCastException e) {
            displayError("Invalid game context objects provided: " + e.getMessage());
        } catch (Exception e) {
            displayError("Error setting game context: " + e.getMessage());
        }
    }

    /**
     * Inizializza il sistema di rendering a 60 FPS
     */
    private void initializeRenderingSystem() {
        try {
            // Ferma il thread precedente se esiste
            if (renderThread != null && renderThread.isRunning()) {
                renderThread.stopRendering();
                try {
                    renderThread.join(1000); // Aspetta massimo 1 secondo
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            // Crea il nuovo renderer e thread
            renderer = new TUIRenderer(tuiView, game, player);
            renderThread = new TUIRenderThread(renderer);
            
            // Avvia il thread di rendering
            renderThread.startRendering();
            
            displayMessage("Sistema di rendering a 60 FPS inizializzato");
            
        } catch (Exception e) {
            displayError("Errore nell'inizializzazione del sistema di rendering: " + e.getMessage());
            // Fallback al sistema precedente se il nuovo non funziona
            renderer = null;
            renderThread = null;
        }
    }

    public void setRemoteClient(boolean isRemote) {
        this.isRemoteClient = isRemote;
        if (isRemote) {
            displayMessage("TUI Controller set to remote client mode");
        } else {
            displayMessage("TUI Controller set to local mode");
        }
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        if (!isInitialized || isRemoteClient || suppressUpdate) return;

        String propertyName = evt.getPropertyName();

        try {
            switch (propertyName) {
                case "gameState":
                    if (game != null && game.getCurrState() != null) {
                        displayMessage("🎮 Game state changed to: " + game.getCurrState().stateToString());
                        forceUpdate();
                    }
                    break;
                case "tuiMessage":
                    displayMessage("" + evt.getNewValue());
                    break;
                case "playerAction":
                    handlePlayerAction(evt);
                    break;
                case "shipUpdated":
                    handleShipUpdated(evt);
                    break;
                case "componentsUpdated":
                    displayMessage("Available components updated");
                    forceUpdate();
                    break;

                default:
                    break;
            }
        } catch (Exception e) {
            displayError("Error handling property change event: " + e.getMessage());
        }
    }

    private void handlePlayerAction(PropertyChangeEvent evt) {
        Object[] args = (Object[]) evt.getNewValue();
        if (args != null && args.length >= 3) {
            String playerNick = (String) args[0];
            String action = (String) args[1];
            String details = (String) args[2];

            if ("SYSTEM".equals(playerNick)) {
                displayMessage(details);
                if ("gameInitialized".equals(action)) {
                    forceUpdate();
                }
            } else if (player != null && playerNick.equals(player.getNickname())) {
                if (!action.contains("Component") && !action.equals("takeComponent") &&
                        !action.equals("putComponent") && !action.equals("bookComponent") &&
                        !action.equals("leaveComponent") && !action.equals("shiftComponent")) {
                    displayMessage(action + " completed");
                    forceUpdate();
                }
            } else {
                displayMessage(playerNick + " " + action +
                        (details != null && !details.isEmpty() ? " - " + details : ""));
            }
        }
    }

    private void handleShipUpdated(PropertyChangeEvent evt) {
        Object[] shipArgs = (Object[]) evt.getNewValue();
        if (shipArgs != null && shipArgs.length >= 1) {
            String playerNick = (String) shipArgs[0];
            if (player != null && playerNick.equals(player.getNickname())) {
                displayMessage("Your ship has been updated!");
            } else {
                displayMessage(playerNick + "'s ship has been updated");
            }
        }
    }

    public void onPlayerAction(String playerNick, String action, String details) {
        if (!isRemoteClient) return;

        if (playerNick.equals("SYSTEM")) {
            displayMessage(details);
            return;
        }

        if (player != null && playerNick.equals(player.getNickname())) {
            return;
        }

        displayMessage(playerNick + " " + action);
    }

    public void onShipUpdated(String playerNick) {
        if (!isRemoteClient) return;

        if (player != null && playerNick.equals(player.getNickname())) {
            new Thread(() -> {
                try {
                    Thread.sleep(150);
                    forceUpdate();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
            return;
        }

        displayMessage(playerNick + "'s ship has been updated");
    }

    public void onComponentsUpdated() {
        if (!isRemoteClient) return;
    }

    public void refreshView() {
        forceUpdate();
    }

    @Override
    public void updateGameView() {
        // Usa solo il nuovo sistema di rendering
        if (renderer != null && renderThread != null && renderThread.isRunning()) {
            renderer.forceRedraw();
        }
    }

    public void forceUpdate() {
        try {
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastUpdateTime < MIN_UPDATE_INTERVAL) {
                return;
            }

            if (isInitialized && game != null && player != null) {
                if (game.getCurrState() != null) {
                    lastUpdateTime = currentTime;
                    
                    // Usa SOLO il nuovo sistema di rendering
                    if (renderer != null && renderThread != null && renderThread.isRunning()) {
                        renderer.forceRedraw();
                    } else {
                        // Se il nuovo sistema non è disponibile, prova a reinizializzarlo
                        displayError("Sistema di rendering non attivo, tentativo di reinizializzazione...");
                        initializeRenderingSystem();
                    }
                }
            }
        } catch (Exception e) {
            displayError("Error in force update: " + e.getMessage());
        }
    }

    @Override
    public void displayMessage(String message) {
        if (message != null && !message.trim().isEmpty()) {
            // Stampa i messaggi solo se il sistema di rendering non è attivo
            // o se sono messaggi di sistema importanti
            if (renderer == null || renderThread == null || !renderThread.isRunning()) {
                System.out.println(message);
            }
            // I messaggi verranno mostrati nel renderer quando sarà attivo
        }
    }

    @Override
    public void displayError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            // Gli errori vanno sempre mostrati immediatamente
            System.err.println("Error: " + error);
        }
    }

    @Override
    public String getUserInput(String prompt) {
        if (prompt != null && !prompt.isEmpty()) {
            // Aggiorna il renderer con il prompt
            if (renderer != null) {
                renderer.updateInputText(prompt, "");
            }
        }
        
        // Legge l'input carattere per carattere per aggiornare la barra in tempo reale
        StringBuilder inputBuilder = new StringBuilder();
        String finalPrompt = prompt != null ? prompt : "> ";
        
        if (renderer != null) {
            renderer.updateInputText(finalPrompt, "");
        }
        
        // Usa il scanner normale per semplicità, ma aggiorna il renderer
        String input = scanner.nextLine();
        String trimmedInput = input != null ? input.trim() : "";
        
        // Pulisce la barra di input dopo aver ricevuto l'input
        if (renderer != null) {
            renderer.updateInputText("", "");
        }
        
        // Controlla se è un comando di debug
        if (TUIDebugCommands.isDebugCommand(trimmedInput)) {
            debugCommands.processDebugCommand(trimmedInput);
            return ""; // Restituisce stringa vuota per evitare di processare il comando come input normale
        }
        
        return trimmedInput;
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        if (options == null || options.isEmpty()) {
            displayError("No options available");
            return -1;
        }

        System.out.println(prompt);
        for (int i = 0; i < options.size(); i++) {
            System.out.println("  " + (i + 1) + ") " + options.get(i));
        }

        int choice;
        do {
            try {
                String input = getUserInput("Choose (1-" + options.size() + "): ");
                choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= options.size()) {
                    return choice - 1;
                }
                displayError("Please select a number between 1 and " + options.size());
            } catch (NumberFormatException e) {
                displayError("Please enter a valid number.");
            }
        } while (true);
    }

    @Override
    public int getIntInput(String prompt) {
        int result;
        do {
            try {
                String input = getUserInput(prompt);
                if (input.isEmpty()) {
                    displayError("Input cannot be empty.");
                    continue;
                }
                result = Integer.parseInt(input);
                return result;
            } catch (NumberFormatException e) {
                displayError("Please enter a valid number.");
            }
        } while (true);
    }

    private void clearScreen() {
        try {
            if (System.getProperty("os.name").toLowerCase().contains("windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[2J\033[H");
            }
        } catch (Exception e) {
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }

    private String leftPad(String str, int length) {
        if (str == null) str = "";
        if (str.length() >= length) {
            return str.substring(0, length);
        }
        return str + " ".repeat(length - str.length());
    }

    public void cleanup() {
        try {
            // Ferma il thread di rendering
            if (renderThread != null && renderThread.isRunning()) {
                renderThread.stopRendering();
                try {
                    renderThread.join(2000); // Aspetta massimo 2 secondi
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            if (game != null && !isRemoteClient) {
                game.removePropertyChangeListener(this);
            }

            isInitialized = false;
            displayMessage("🧹 TUI Controller cleaned up");
        } catch (Exception e) {
            displayError("Error during cleanup: " + e.getMessage());
        }
    }

    /**
     * Abilita/disabilita le informazioni di debug del renderer
     */
    public void setDebugMode(boolean enabled) {
        if (renderer != null) {
            renderer.setShowDebugInfo(enabled);
            displayMessage("Debug mode " + (enabled ? "abilitato" : "disabilitato"));
        }
    }

    /**
     * Ottiene gli FPS correnti del renderer
     */
    public int getCurrentFps() {
        if (renderThread != null && renderThread.isRunning()) {
            return renderThread.getCurrentFps();
        }
        return 0;
    }

    /**
     * Verifica se il sistema di rendering a 60 FPS è attivo
     */
    public boolean isRenderingSystemActive() {
        return renderer != null && renderThread != null && renderThread.isRunning();
    }

    /**
     * Pausa/riprende il rendering (utile per risparmiare risorse)
     */
    public void pauseRendering(boolean pause) {
        if (renderThread != null) {
            if (pause) {
                renderThread.pauseRendering();
                displayMessage("Rendering in pausa");
            } else {
                renderThread.resumeRendering();
                displayMessage("Rendering ripreso");
            }
        }
    }

    public Game getGame() {
        return game;
    }

    public Player getPlayer() {
        return player;
    }

    public boolean isReady() {
        return isInitialized && game != null && player != null && tuiView != null;
    }
}