package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

public class TUIController implements ViewController {
    // Ottimizzazioni specifiche per Windows
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private boolean useAlternateScreenBuffer = IS_WINDOWS;

    private final Scanner scanner;
    private TUIView tuiView;
    private Game game;
    private Player player;

    TUIRenderer renderer;
    TUIRenderThread renderThread;

    // JLine components per terminale avanzato
    Terminal terminal;
    private LineReader lineReader;
    private boolean useJLine = true;

    private boolean isRemoteClient = false;
    private boolean isInitialized = false;

    // Sistema di cronologia comandi
    private final List<String> commandHistory;
    private int historyIndex;
    private String currentInputBuffer; // Buffer per salvare l'input corrente durante la navigazione
    private static final int MAX_HISTORY_SIZE = 100;

    public TUIController() {
        this.scanner = new Scanner(System.in);
        // Inizializza il sistema di cronologia comandi
        this.commandHistory = new ArrayList<>();
        this.historyIndex = -1;
        this.currentInputBuffer = "";

        initializeJLine();

        // Su Windows, inizializza ottimizzazioni specifiche
        if (IS_WINDOWS) {
            initializeWindowsOptimizations();
        }
    }

    /**
     * Inizializza ottimizzazioni specifiche per Windows
     */
    private void initializeWindowsOptimizations() {
        try {
            if (terminal != null && useAlternateScreenBuffer) {
                // Attiva il buffer alternativo dello schermo per ridurre il flickering
                terminal.writer().print("\033[?1049h"); // Entra nel buffer alternativo
                terminal.writer().flush();

                // Cursore gestito dal terminale - non più disabilitato
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize Windows optimizations: " + e.getMessage());
            useAlternateScreenBuffer = false;
        }
    }

    /**
     * Inizializza JLine per migliori performance del terminale
     */
    private void initializeJLine() {
        try {
            terminal = TerminalBuilder.builder()
                .system(true)
                .streams(System.in, System.out)
                .build();

            // Abilita il raw mode per input più reattivo
            terminal.enterRawMode();

            lineReader = LineReaderBuilder.builder()
                .terminal(terminal)
                .build();

            useJLine = true;

        } catch (IOException e) {
            System.err.println("Error initializing JLine: " + e.getMessage());
            System.err.println("Fallback to standard input system");
            useJLine = false;
            terminal = null;
            lineReader = null;
        }
    }

    /**
     * Ottiene le dimensioni del terminale usando JLine
     */
    public int[] getTerminalSize() {
        if (terminal != null) {
            return new int[]{terminal.getWidth(), terminal.getHeight()};
        }
        // Fallback alle dimensioni di default
        return new int[]{150, 50};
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
     * Inizializza il sistema di rendering a 60 FPS con JLine e ottimizzazioni Windows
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

            // Ottiene le dimensioni del terminale da JLine
            int[] terminalSize = getTerminalSize();
            int width = TUIRenderer.DEFAULT_WIDTH; // Forza le dimensioni di default
            int height = TUIRenderer.DEFAULT_HEIGHT; // Forza le dimensioni di default

            // Su Windows, applica ottimizzazioni aggiuntive
            if (IS_WINDOWS && terminal != null) {
                // Configura il terminale per ridurre il flickering
                terminal.writer().print("\033[?7h");  // Abilita line wrapping
                terminal.writer().flush();
                // Cursore gestito dal terminale - non più nascosto
            }

            // Crea il nuovo renderer e thread con dimensioni ottimali
            renderer = new TUIRenderer(tuiView, game, player, width, height, terminal);
            renderThread = new TUIRenderThread(renderer);

            // Avvia il thread di rendering
            renderThread.startRendering();

        } catch (Exception e) {
            displayError("Error initializing rendering system: " + e.getMessage());
            // Fallback al sistema precedente se il nuovo non funziona
            renderer = null;
            renderThread = null;
        }
    }

    public void setRemoteClient(boolean isRemote) {
        this.isRemoteClient = isRemote;
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        try {
            String eventType = evt.getPropertyName();

            switch (eventType) {
                case "playerAction":
                    handlePlayerAction(evt);
                    // Richiedi immediatamente uno snapshot aggiornato
                    requestSnapshotUpdate();
                    break;

                case "shipUpdated":
                    handleShipUpdated(evt);
                    // Richiedi immediatamente uno snapshot aggiornato
                    requestSnapshotUpdate();
                    break;

                case "componentsUpdated":
                    onComponentsUpdated();
                    // Richiedi immediatamente uno snapshot aggiornato
                    requestSnapshotUpdate();
                    break;

                case "snapshotUpdated":
                    // Evento per aggiornamenti di snapshot - trigger immediato
                    forceUpdate();
                    break;

                case "gameStateChanged":
                    requestSnapshotUpdate();
                    forceUpdate();
                    break;

                default:
                    // Per tutti gli altri eventi, richiedi un aggiornamento
                    requestSnapshotUpdate();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error handling property change event '" + evt.getPropertyName() + "': " + e.getMessage());
        }
    }

    /**
     * Richiede un aggiornamento dello snapshot dal server
     */
    private void requestSnapshotUpdate() {
        try {
            if (isRemoteClient && isInitialized) {
                // Per i client remoti, forza una sincronizzazione
                // Il client RMI dovrebbe gestire questo automaticamente
                refreshView();
            } else if (game != null) {
                // Per i giochi locali, forza l'aggiornamento del game state
                if (renderThread != null && renderThread.isRunning()) {
                    // Forza il rendering risvegliando il thread se è in pausa
                    renderThread.resumeRendering();
                }
            }
        } catch (Exception e) {
            System.err.println("Error requesting snapshot update: " + e.getMessage());
        }
    }

    private void handlePlayerAction(PropertyChangeEvent evt) {
        Object[] args = (Object[]) evt.getNewValue();
        if (args != null && args.length >= 3) {
            String playerNick = (String) args[0];
            String action = (String) args[1];
            String details = (String) args[2];

            if ("SYSTEM".equals(playerNick)) {
                displayMessage("Game state changed to: " + game.getCurrState().stateToString());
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
            
            // Forza l'invalidazione di tutte le cache delle ShipTUIView
            if (renderer != null) {
                renderer.invalidateShipViews();
            }
            
            if (player != null && playerNick.equals(player.getNickname())) {
                displayMessage("Your ship has been updated!");
            } else {
                displayMessage(playerNick + "'s ship has been updated");
            }
        }
        
        // Forza sempre un aggiornamento immediato quando una nave viene modificata
        forceUpdate();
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
        if (renderer != null) {
            renderer.invalidateShipViews();
        }

        forceUpdate();

        if (!isRemoteClient) return;
    }

    public void refreshView() {
        forceUpdate();
    }

    /**
     * Aggiorna lo snapshot nel renderer (chiamato dal client RMI)
     */
    public void updateSnapshot(org.example.Network.DTO.GameStateSnapshot snapshot) {
        if (renderer != null && snapshot != null) {
            renderer.updateServerSnapshot(snapshot);
        }
    }

    @Override
    public void updateGameView() {
        // Il sistema di rendering a 60 FPS gestisce automaticamente gli aggiornamenti
        // Non è più necessario forzare il redraw
    }

    public void forceUpdate() {
        try {
            if (isInitialized && game != null && player != null) {
                if (game.getCurrState() != null) {
                    // Usa SOLO il nuovo sistema di rendering
                    if (renderer != null && renderThread != null && renderThread.isRunning()) {
                        // Il rendering avviene automaticamente a 60 FPS
                    } else {
                        // Se il nuovo sistema non è disponibile, prova a reinizializzarlo
                        displayError("Rendering system not active, attempting reinitialization...");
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
            // Usa il sistema di messaggi persistenti se il renderer è disponibile
            if (renderer != null && renderThread != null && renderThread.isRunning()) {
                renderer.updatePersistentMessage(message, TUIRenderer.COLOR_BRIGHT_WHITE);
                // Pausa breve per permettere al renderer di mostrare il messaggio
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else {
                // Fallback per quando il renderer non è ancora inizializzato
                System.out.println(message);
                System.out.flush();
            }
        }
    }

    @Override
    public void displayError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            // Usa il sistema di messaggi persistenti se il renderer è disponibile
            if (renderer != null) {
                renderer.updatePersistentMessage(error, TUIRenderer.COLOR_BRIGHT_RED);
            } else {
                // Fallback per quando il renderer non è ancora inizializzato
                System.err.print("Error: " + error);
            }
        }
    }

    @Override
    public String getUserInput(String prompt) {
        String finalPrompt = prompt != null ? prompt : "> ";

        // Cancella eventuali messaggi persistenti quando si inizia un nuovo input
        if (renderer != null) {
            renderer.clearPersistentMessage();
            renderer.updateInputText(finalPrompt, "");
        } else {
            // Se il renderer non è disponibile, mostra il prompt direttamente
            System.out.print(finalPrompt);
            System.out.flush();
        }

        StringBuilder inputBuffer = new StringBuilder();

        try {
            String result;
            if (useJLine && lineReader != null && terminal != null && renderer != null) {
                // Usa JLine con gestione carattere per carattere
                result = getJLineInputWithHistory(finalPrompt, inputBuffer);
            } else {
                // Fallback al sistema standard
                result = getStandardInput(finalPrompt, inputBuffer);
            }

            // Aggiungi il comando alla cronologia se non è vuoto
            if (result != null && !result.trim().isEmpty()) {
                addToHistory(result);
            }

            // Segnala al renderer che è avvenuto un input per attivare il debouncing
            if (renderer != null) {
                renderer.notifyUserInput();
            }

            return result;
        } catch (Exception e) {
            System.err.println("Error reading input: " + e.getMessage());
            // Clear the input bar in case of error
            if (terminal != null) {
                try {
                    terminal.writer().print("\033[" + (terminal.getHeight()) + ";1H\033[K");
                    terminal.flush();
                } catch (Exception ex) {
                    // Ignore cleanup errors
                }
            }
            return "";
        }
    }

    /**
     * Input con JLine - gestione carattere per carattere con supporto cronologia
     */
    private String getJLineInputWithHistory(String prompt, StringBuilder inputBuffer) {
        try {
            // Reset della navigazione cronologia all'inizio di un nuovo input
            resetHistoryNavigation();

            while (true) {
                // Aggiorna il renderer con il contenuto corrente e lo stato di navigazione
                if (renderer != null) {
                    boolean navigating = (historyIndex != -1);
                    renderer.updateInputTextWithHistory(prompt, inputBuffer.toString(), navigating);
                }

                // Legge un singolo carattere
                int ch = terminal.reader().read();

                if (ch == -1) {
                    // EOF
                    break;
                } else if (ch == '\n' || ch == '\r') {
                    // INVIO premuto - input completato
                    break;
                } else if (ch == 127 || ch == 8) {
                    // BACKSPACE
                    if (inputBuffer.length() > 0) {
                        inputBuffer.deleteCharAt(inputBuffer.length() - 1);
                        // Reset navigazione cronologia quando si modifica l'input
                        resetHistoryNavigation();
                    }
                } else if (ch == 27) {
                    // Sequenza di escape - potrebbe essere una freccia
                    String arrowSequence = handleArrowKeys(inputBuffer);
                    if (arrowSequence != null) {
                        // Sostituisce l'input corrente con il comando dalla cronologia
                        inputBuffer.setLength(0);
                        inputBuffer.append(arrowSequence);
                    }
                } else if (ch == 3) {
                    // Ctrl+C
                    return "quit";
                } else if (ch == 4) {
                    // Ctrl+D
                    return "quit";
                } else if (ch >= 32 && ch <= 126) {
                    // Carattere stampabile
                    inputBuffer.append((char) ch);
                    // Reset navigazione cronologia quando si aggiunge testo
                    resetHistoryNavigation();
                }

                // Piccola pausa per non sovraccaricare il sistema
                Thread.sleep(10);
            }

        } catch (Exception e) {
            System.err.println("Error in JLine input with history: " + e.getMessage());
        }

        String result = inputBuffer.toString().trim();

        // Pulisce la barra di input dopo aver ricevuto l'input
        if (renderer != null) {
            renderer.updateInputText("", "");
        }

        return result;
    }

    /**
     * Gestisce le sequenze di escape delle frecce direzionali
     */
    private String handleArrowKeys(StringBuilder currentInput) {
        try {
            // Legge i prossimi due caratteri della sequenza di escape
            int ch1 = terminal.reader().read();
            if (ch1 == '[') {
                int ch2 = terminal.reader().read();

                switch (ch2) {
                    case 'A': // Freccia SU
                        return navigateHistoryUp(currentInput.toString());
                    case 'B': // Freccia GIÙ
                        return navigateHistoryDown(currentInput.toString());
                    case 'C': // Freccia DESTRA (opzionale: muovi cursore)
                    case 'D': // Freccia SINISTRA (opzionale: muovi cursore)
                        // Per ora ignoriamo destra/sinistra, ma potrebbero essere implementate
                        return null;
                    default:
                        return null;
                }
            }
        } catch (Exception e) {
            // Ignora errori nella lettura delle sequenze di escape
        }
        return null;
    }

    /**
     * Input standard fallback - simula input persistente
     */
    private String getStandardInput(String prompt, StringBuilder inputBuffer) {
        try {
            // Per il fallback, usiamo il sistema standard ma aggiorniamo comunque il renderer
            if (renderer != null) {
                renderer.updateInputText(prompt, "");
            } else {
                // Se il renderer non è disponibile, assicuriamoci che il prompt sia visibile
                if (prompt != null && !prompt.trim().isEmpty() && !prompt.equals("> ")) {
                    System.out.print(prompt);
                    System.out.flush();
                }
            }

            String input;
            if (useJLine && lineReader != null) {
                // JLine già gestisce la visualizzazione dell'input
                input = lineReader.readLine("");
            } else {
                // Scanner standard - l'input sarà visibile normalmente
                input = scanner.nextLine();
            }

            String result = input != null ? input.trim() : "";

            // Pulisce la barra di input
            if (renderer != null) {
                renderer.updateInputText("", "");
            }

            return result;

        } catch (EndOfFileException | UserInterruptException e) {
            // Gestisce Ctrl+C o Ctrl+D
            if (renderer != null) {
                renderer.updateInputText("", "");
            }
            return "quit";
        }
    }

    /**
     * Aggiunge un comando alla cronologia
     */
    private void addToHistory(String command) {
        if (command == null || command.trim().isEmpty()) {
            return;
        }

        String trimmedCommand = command.trim();

        // Non aggiungere duplicati consecutivi
        if (!commandHistory.isEmpty() && trimmedCommand.equals(commandHistory.get(commandHistory.size() - 1))) {
            return;
        }

        // Aggiunge il comando alla cronologia
        commandHistory.add(trimmedCommand);

        // Mantiene la dimensione massima della cronologia
        if (commandHistory.size() > MAX_HISTORY_SIZE) {
            commandHistory.remove(0);
        }

        // Reset dell'indice di navigazione
        historyIndex = -1;
        currentInputBuffer = "";
    }

    /**
     * Naviga nella cronologia verso l'alto (comandi più recenti)
     */
    private String navigateHistoryUp(String currentInput) {
        if (commandHistory.isEmpty()) {
            return currentInput;
        }

        // Se siamo all'inizio della navigazione, salva l'input corrente
        if (historyIndex == -1) {
            currentInputBuffer = currentInput;
            historyIndex = commandHistory.size() - 1;
        } else if (historyIndex > 0) {
            historyIndex--;
        }

        return commandHistory.get(historyIndex);
    }

    /**
     * Naviga nella cronologia verso il basso (comandi più vecchi)
     */
    private String navigateHistoryDown(String currentInput) {
        if (commandHistory.isEmpty() || historyIndex == -1) {
            return currentInput;
        }

        if (historyIndex < commandHistory.size() - 1) {
            historyIndex++;
            return commandHistory.get(historyIndex);
        } else {
            // Torna all'input originale
            historyIndex = -1;
            String originalInput = currentInputBuffer;
            currentInputBuffer = "";
            return originalInput;
        }
    }

    /**
     * Reset della navigazione nella cronologia
     */
    private void resetHistoryNavigation() {
        historyIndex = -1;
        currentInputBuffer = "";
    }

    /**
     * Metodo semplice per input quando il renderer non è disponibile
     */
    private String getSimpleInput(String prompt) {
        if (prompt != null && !prompt.trim().isEmpty()) {
            System.out.print(prompt);
            System.out.flush();
        }

        try {
            if (useJLine && lineReader != null) {
                return lineReader.readLine("").trim();
            } else {
                return scanner.nextLine().trim();
            }
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        if (options == null || options.isEmpty()) {
            displayError("No options available");
            return -1;
        }

        displayMessage(prompt);
        for (int i = 0; i < options.size(); i++) {
            displayMessage("  " + (i + 1) + ") " + options.get(i));
        }

        int choice;
        do {
            try {
                displayMessage("Choose (1-" + options.size() + "): ");
                String input = getUserInput("");
                choice = Integer.parseInt(input);
                if (choice >= 1 && choice <= options.size()) {
                    // Segnala input critico per debouncing esteso (importante per selezioni come colori)
                    if (renderer != null) {
                        renderer.notifyCriticalUserInput();
                    }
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
                displayMessage(prompt);
                String input = getUserInput("");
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

    /**
     * Ottiene la cronologia dei comandi (per debug o esportazione)
     */
    public List<String> getCommandHistory() {
        return Collections.unmodifiableList(commandHistory);
    }

    /**
     * Pulisce la cronologia dei comandi
     */
    public void clearCommandHistory() {
        commandHistory.clear();
        resetHistoryNavigation();
    }

    /**
     * Ottiene il numero di comandi nella cronologia
     */
    public int getHistorySize() {
        return commandHistory.size();
    }

    /**
     * Mostra la cronologia dei comandi all'utente
     */
    public void showCommandHistory() {
        if (commandHistory.isEmpty()) {
            displayMessage("Nessun comando nella cronologia.");
            return;
        }

        displayMessage("📖 Cronologia comandi (ultimi " + Math.min(10, commandHistory.size()) + "):");

        // Mostra gli ultimi 10 comandi
        int start = Math.max(0, commandHistory.size() - 10);
        for (int i = start; i < commandHistory.size(); i++) {
            String command = commandHistory.get(i);
            displayMessage("  " + (i + 1) + ") " + command);
        }

        displayMessage("💡 Usa ↑/↓ per navigare nella cronologia durante l'input");
    }

    /**
     * Gestisce comandi speciali della cronologia
     */
    public boolean handleSpecialCommands(String input) {
        if (input == null) return false;

        String trimmedInput = input.trim().toLowerCase();

        switch (trimmedInput) {
            case "history":
            case "hist":
                showCommandHistory();
                return true;

            case "clear-history":
            case "clearhistory":
                clearCommandHistory();
                displayMessage("✅ Cronologia comandi cancellata.");
                return true;

            default:
                return false;
        }
    }

    /**
     * Pulizia migliorata con supporto per Windows
     */
    private void cleanupJLine() {
        try {
            if (terminal != null) {
                // Su Windows, ripristina le impostazioni del terminale
                if (IS_WINDOWS) {
                    if (useAlternateScreenBuffer) {
                        // Esce dal buffer alternativo
                        terminal.writer().print("\033[?1049l");
                        terminal.writer().flush();
                    }

                    // Cursore gestito dal terminale - non serve riabilitarlo
                }

                terminal.close();
            }
        } catch (IOException e) {
            System.err.println("Error during JLine cleanup: " + e.getMessage());
        }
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

            // Pulisce le risorse JLine
            cleanupJLine();

            isInitialized = false;
        } catch (Exception e) {
            displayError("Error during cleanup: " + e.getMessage());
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
            } else {
                renderThread.resumeRendering();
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
        return isInitialized && (game != null || isRemoteClient);
    }

    /**
     * Getter per il renderer (per accesso dal RMIClient)
     */
    public TUIRenderer getRenderer() {
        return renderer;
    }

    /**
     * Verifica se il TUIController è inizializzato
     */
    public boolean isInitialized() {
        return isInitialized;
    }
}
