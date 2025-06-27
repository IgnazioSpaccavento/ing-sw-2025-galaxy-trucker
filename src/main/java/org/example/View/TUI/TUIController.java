package org.example.View.TUI;

import java.beans.PropertyChangeEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.ViewController;
import org.jline.reader.EndOfFileException;
import org.jline.reader.LineReader;
import org.jline.reader.LineReaderBuilder;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.jline.terminal.TerminalBuilder;

/**
 * Controller for the Text User Interface (TUI), handling user input, rendering, command history,
 * and interaction with the game and player. Integrates with JLine for advanced terminal features.
 */
public class TUIController implements ViewController {
    /**
     * Indicates if the operating system is Windows.
     */
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    /**
     * Whether to use the alternate screen buffer (mainly for Windows).
     */
    private boolean useAlternateScreenBuffer = IS_WINDOWS;
    /**
     * Scanner for standard input fallback.
     */
    private final Scanner scanner;
    /**
     * The main TUI view instance.
     */
    private TUIView tuiView;
    /**
     * The current game instance.
     */
    private Game game;
    /**
     * The current player instance.
     */
    private Player player;
    /**
     * The TUI renderer instance.
     */
    TUIRenderer renderer;
    /**
     * The rendering thread for the TUI.
     */
    TUIRenderThread renderThread;
    /**
     * Terminal instance for JLine.
     */
    Terminal terminal;
    /**
     * JLine line reader for advanced input.
     */
    private LineReader lineReader;
    /**
     * Whether to use JLine for input.
     */
    private boolean useJLine = true;
    /**
     * Whether this is a remote client.
     */
    private boolean isRemoteClient = false;
    /**
     * Whether the controller has been initialized.
     */
    private boolean isInitialized = false;
    /**
     * Command history list.
     */
    private final List<String> commandHistory;
    /**
     * Current index in the command history.
     */
    private int historyIndex;
    /**
     * Buffer for the current input line during history navigation.
     */
    private String currentInputBuffer; 
    /**
     * Maximum number of commands to keep in history.
     */
    private static final int MAX_HISTORY_SIZE = 100;

    /**
     * Constructs a TUIController and initializes input systems and command history.
     */
    public TUIController() {
        this.scanner = new Scanner(System.in);
        
        this.commandHistory = new ArrayList<>();
        this.historyIndex = -1;
        this.currentInputBuffer = "";

        initializeJLine();

        
        if (IS_WINDOWS) {
            initializeWindowsOptimizations();
        }
    }

    /**
     * Initializes Windows-specific terminal optimizations.
     */
    private void initializeWindowsOptimizations() {
        try {
            if (terminal != null && useAlternateScreenBuffer) {
                
                terminal.writer().print("\033[?1049h"); 
                terminal.writer().flush();

                
            }
        } catch (Exception e) {
            System.err.println("Warning: Could not initialize Windows optimizations: " + e.getMessage());
            useAlternateScreenBuffer = false;
        }
    }

    /**
     * Initializes the JLine terminal and line reader for advanced input.
     */
    private void initializeJLine() {
        try {
            terminal = TerminalBuilder.builder()
                .system(true)
                .streams(System.in, System.out)
                .build();

            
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
     * Returns the current terminal size as an array [width, height].
     *
     * @return the terminal size
     */
    public int[] getTerminalSize() {
        if (terminal != null) {
            return new int[]{terminal.getWidth(), terminal.getHeight()};
        }
        
        return new int[]{150, 50};
    }

    /**
     * Sets the game and player context for the TUI, initializing the view and rendering system.
     *
     * @param game   the game instance
     * @param player the player instance
     */
    @Override
    public void setGameContext(Object game, Object player) {
        try {
            this.game = (Game) game;
            this.player = (Player) player;

            if (this.game != null && this.player != null) {
                this.tuiView = new TUIView(this.game, this.player);

                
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
     * Initializes the rendering system and starts the rendering thread.
     */
    private void initializeRenderingSystem() {
        try {
            
            if (renderThread != null && renderThread.isRunning()) {
                renderThread.stopRendering();
                try {
                    renderThread.join(1000); 
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            
            int[] terminalSize = getTerminalSize();
            int width = TUIRenderer.DEFAULT_WIDTH; 
            int height = TUIRenderer.DEFAULT_HEIGHT; 

            
            if (IS_WINDOWS && terminal != null) {
                
                terminal.writer().print("\033[?7h");  
                terminal.writer().flush();
                
            }

            
            renderer = new TUIRenderer(tuiView, game, player, width, height, terminal);
            renderThread = new TUIRenderThread(renderer);

            
            renderThread.startRendering();

        } catch (Exception e) {
            displayError("Error initializing rendering system: " + e.getMessage());
            
            renderer = null;
            renderThread = null;
        }
    }

    /**
     * Sets whether this controller is for a remote client.
     *
     * @param isRemote true if remote, false otherwise
     */
    public void setRemoteClient(boolean isRemote) {
        this.isRemoteClient = isRemote;
    }

    /**
     * Handles property change events from the game and updates the view accordingly.
     *
     * @param evt the property change event
     */
    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        try {
            String eventType = evt.getPropertyName();

            switch (eventType) {
                case "playerAction":
                    handlePlayerAction(evt);
                    
                    requestSnapshotUpdate();
                    break;

                case "shipUpdated":
                    handleShipUpdated(evt);
                    
                    requestSnapshotUpdate();
                    break;

                case "componentsUpdated":
                    onComponentsUpdated();
                    
                    requestSnapshotUpdate();
                    break;

                case "snapshotUpdated":
                    
                    forceUpdate();
                    break;

                case "gameStateChanged":
                    requestSnapshotUpdate();
                    forceUpdate();
                    break;

                default:
                    
                    requestSnapshotUpdate();
                    break;
            }
        } catch (Exception e) {
            System.err.println("Error handling property change event '" + evt.getPropertyName() + "': " + e.getMessage());
        }
    }

    /**
     * Requests a snapshot update from the game or server.
     */
    private void requestSnapshotUpdate() {
        try {
            if (isRemoteClient && isInitialized) {
                
                
                refreshView();
            } else if (game != null) {
                
                if (renderThread != null && renderThread.isRunning()) {
                    
                    renderThread.resumeRendering();
                }
            }
        } catch (Exception e) {
            System.err.println("Error requesting snapshot update: " + e.getMessage());
        }
    }

    /**
     * Handles a player action event.
     *
     * @param evt the property change event containing the action
     */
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

    /**
     * Handles a ship updated event.
     *
     * @param evt the property change event containing the ship update
     */
    private void handleShipUpdated(PropertyChangeEvent evt) {
        Object[] shipArgs = (Object[]) evt.getNewValue();
        if (shipArgs != null && shipArgs.length >= 1) {
            String playerNick = (String) shipArgs[0];
            
            
            if (renderer != null) {
                renderer.invalidateShipViews();
            }
            
            if (player != null && playerNick.equals(player.getNickname())) {
                displayMessage("Your ship has been updated!");
            } else {
                displayMessage(playerNick + "'s ship has been updated");
            }
        }
        
        
        forceUpdate();
    }

    /**
     * Handles a player action event from the server (remote client).
     *
     * @param playerNick the nickname of the player
     * @param action     the action performed
     * @param details    additional details
     */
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

    /**
     * Handles a ship updated event from the server (remote client).
     *
     * @param playerNick the nickname of the player whose ship was updated
     */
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

    /**
     * Handles a components updated event.
     */
    public void onComponentsUpdated() {
        if (renderer != null) {
            renderer.invalidateShipViews();
        }

        forceUpdate();

        if (!isRemoteClient) return;
    }

    /**
     * Refreshes the TUI view.
     */
    public void refreshView() {
        forceUpdate();
    }

    
    /**
     * Updates the snapshot in the renderer with the latest game state.
     *
     * @param snapshot the new game state snapshot
     */
    public void updateSnapshot(GameStateSnapshot snapshot) {
        if (renderer != null && snapshot != null) {
            renderer.updateServerSnapshot(snapshot);
        }
    }

    /**
     * Updates the game view (no-op in TUIController).
     */
    @Override
    public void updateGameView() {
        
        
    }

    /**
     * Forces the TUI to update/redraw immediately.
     */
    public void forceUpdate() {
        try {
            if (isInitialized && game != null && player != null) {
                if (game.getCurrState() != null) {
                    
                    if (renderer != null && renderThread != null && renderThread.isRunning()) {
                        
                    } else {
                        
                        displayError("Rendering system not active, attempting reinitialization...");
                        initializeRenderingSystem();
                    }
                }
            }
        } catch (Exception e) {
            displayError("Error in force update: " + e.getMessage());
        }
    }

    /**
     * Displays a message to the user in the TUI.
     *
     * @param message the message to display
     */
    @Override
    public void displayMessage(String message) {
        if (message != null && !message.trim().isEmpty()) {
            
            if (renderer != null && renderThread != null && renderThread.isRunning()) {
                renderer.updatePersistentMessage(message, TUIRenderer.COLOR_BRIGHT_WHITE);
                
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            } else {
                
                System.out.println(message);
                System.out.flush();
            }
        }
    }

    /**
     * Displays an error message to the user in the TUI.
     *
     * @param error the error message to display
     */
    @Override
    public void displayError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            
            if (renderer != null) {
                renderer.updatePersistentMessage(error, TUIRenderer.COLOR_BRIGHT_RED);
            } else {
                
                System.err.print("Error: " + error);
            }
        }
    }

    /**
     * Prompts the user for input with the given prompt string.
     *
     * @param prompt the prompt to display
     * @return the user's input as a string
     */
    @Override
    public String getUserInput(String prompt) {
        String finalPrompt = prompt != null ? prompt : "> ";

        
        if (renderer != null) {
            renderer.clearPersistentMessage();
            renderer.updateInputText(finalPrompt, "");
        } else {
            
            System.out.print(finalPrompt);
            System.out.flush();
        }

        StringBuilder inputBuffer = new StringBuilder();

        try {
            String result;
            if (useJLine && lineReader != null && terminal != null && renderer != null) {
                
                result = getJLineInputWithHistory(finalPrompt, inputBuffer);
            } else {
                
                result = getStandardInput(finalPrompt, inputBuffer);
            }

            
            if (result != null && !result.trim().isEmpty()) {
                addToHistory(result);
            }

            
            if (renderer != null) {
                renderer.notifyUserInput();
            }

            return result;
        } catch (Exception e) {
            System.err.println("Error reading input: " + e.getMessage());
            
            if (terminal != null) {
                try {
                    terminal.writer().print("\033[" + (terminal.getHeight()) + ";1H\033[K");
                    terminal.flush();
                } catch (Exception ex) {
                    
                }
            }
            return "";
        }
    }

    /**
     * Handles user input with JLine, including command history navigation.
     *
     * @param prompt      the prompt to display
     * @param inputBuffer the input buffer to fill
     * @return the user's input as a string
     */
    private String getJLineInputWithHistory(String prompt, StringBuilder inputBuffer) {
        try {
            
            resetHistoryNavigation();

            while (true) {
                
                if (renderer != null) {
                    boolean navigating = (historyIndex != -1);
                    renderer.updateInputTextWithHistory(prompt, inputBuffer.toString(), navigating);
                }

                
                int ch = terminal.reader().read();

                if (ch == -1) {
                    
                    break;
                } else if (ch == '\n' || ch == '\r') {
                    
                    break;
                } else if (ch == 127 || ch == 8) {
                    
                    if (inputBuffer.length() > 0) {
                        inputBuffer.deleteCharAt(inputBuffer.length() - 1);
                        
                        resetHistoryNavigation();
                    }
                } else if (ch == 27) {
                    
                    String arrowSequence = handleArrowKeys(inputBuffer);
                    if (arrowSequence != null) {
                        
                        inputBuffer.setLength(0);
                        inputBuffer.append(arrowSequence);
                    }
                } else if (ch == 3) {
                    
                    return "quit";
                } else if (ch == 4) {
                    
                    return "quit";
                } else if (ch >= 32 && ch <= 126) {
                    
                    inputBuffer.append((char) ch);
                    
                    resetHistoryNavigation();
                }

                
                Thread.sleep(10);
            }

        } catch (Exception e) {
            System.err.println("Error in JLine input with history: " + e.getMessage());
        }

        String result = inputBuffer.toString().trim();

        
        if (renderer != null) {
            renderer.updateInputText("", "");
        }

        return result;
    }

    /**
     * Handles arrow key navigation for command history.
     *
     * @param currentInput the current input buffer
     * @return the updated input buffer after navigation
     */
    private String handleArrowKeys(StringBuilder currentInput) {
        try {
            
            int ch1 = terminal.reader().read();
            if (ch1 == '[') {
                int ch2 = terminal.reader().read();

                switch (ch2) {
                    case 'A': 
                        return navigateHistoryUp(currentInput.toString());
                    case 'B': 
                        return navigateHistoryDown(currentInput.toString());
                    case 'C': 
                    case 'D': 
                        
                        return null;
                    default:
                        return null;
                }
            }
        } catch (Exception e) {
            
        }
        return null;
    }

    /**
     * Handles standard input (non-JLine) for user input.
     *
     * @param prompt      the prompt to display
     * @param inputBuffer the input buffer to fill
     * @return the user's input as a string
     */
    private String getStandardInput(String prompt, StringBuilder inputBuffer) {
        try {
            
            if (renderer != null) {
                renderer.updateInputText(prompt, "");
            } else {
                
                if (prompt != null && !prompt.trim().isEmpty() && !prompt.equals("> ")) {
                    System.out.print(prompt);
                    System.out.flush();
                }
            }

            String input;
            if (useJLine && lineReader != null) {
                
                input = lineReader.readLine("");
            } else {
                
                input = scanner.nextLine();
            }

            String result = input != null ? input.trim() : "";

            
            if (renderer != null) {
                renderer.updateInputText("", "");
            }

            return result;

        } catch (EndOfFileException | UserInterruptException e) {
            
            if (renderer != null) {
                renderer.updateInputText("", "");
            }
            return "quit";
        }
    }

    /**
     * Adds a command to the command history.
     *
     * @param command the command to add
     */
    private void addToHistory(String command) {
        if (command == null || command.trim().isEmpty()) {
            return;
        }

        String trimmedCommand = command.trim();

        
        if (!commandHistory.isEmpty() && trimmedCommand.equals(commandHistory.get(commandHistory.size() - 1))) {
            return;
        }

        
        commandHistory.add(trimmedCommand);

        
        if (commandHistory.size() > MAX_HISTORY_SIZE) {
            commandHistory.remove(0);
        }

        
        historyIndex = -1;
        currentInputBuffer = "";
    }

    /**
     * Navigates up in the command history.
     *
     * @param currentInput the current input buffer
     * @return the previous command in history
     */
    private String navigateHistoryUp(String currentInput) {
        if (commandHistory.isEmpty()) {
            return currentInput;
        }

        
        if (historyIndex == -1) {
            currentInputBuffer = currentInput;
            historyIndex = commandHistory.size() - 1;
        } else if (historyIndex > 0) {
            historyIndex--;
        }

        return commandHistory.get(historyIndex);
    }

    /**
     * Navigates down in the command history.
     *
     * @param currentInput the current input buffer
     * @return the next command in history or the current input
     */
    private String navigateHistoryDown(String currentInput) {
        if (commandHistory.isEmpty() || historyIndex == -1) {
            return currentInput;
        }

        if (historyIndex < commandHistory.size() - 1) {
            historyIndex++;
            return commandHistory.get(historyIndex);
        } else {
            
            historyIndex = -1;
            String originalInput = currentInputBuffer;
            currentInputBuffer = "";
            return originalInput;
        }
    }

    /**
     * Resets the command history navigation state.
     */
    private void resetHistoryNavigation() {
        historyIndex = -1;
        currentInputBuffer = "";
    }

    /**
     * Prompts the user to select from a list of options.
     *
     * @param prompt  the prompt to display
     * @param options the list of options
     * @return the index of the selected option
     */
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

    
    public List<String> getCommandHistory() {
        return Collections.unmodifiableList(commandHistory);
    }

    
    public void clearCommandHistory() {
        commandHistory.clear();
        resetHistoryNavigation();
    }

    
    public int getHistorySize() {
        return commandHistory.size();
    }

    
    public void showCommandHistory() {
        if (commandHistory.isEmpty()) {
            displayMessage("Nessun comando nella cronologia.");
            return;
        }

        displayMessage("📖 Cronologia comandi (ultimi " + Math.min(10, commandHistory.size()) + "):");

        
        int start = Math.max(0, commandHistory.size() - 10);
        for (int i = start; i < commandHistory.size(); i++) {
            String command = commandHistory.get(i);
            displayMessage("  " + (i + 1) + ") " + command);
        }

        displayMessage("💡 Usa ↑/↓ per navigare nella cronologia durante l'input");
    }

    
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

    
    private void cleanupJLine() {
        try {
            if (terminal != null) {
                
                if (IS_WINDOWS) {
                    if (useAlternateScreenBuffer) {
                        
                        terminal.writer().print("\033[?1049l");
                        terminal.writer().flush();
                    }

                    
                }

                terminal.close();
            }
        } catch (IOException e) {
            System.err.println("Error during JLine cleanup: " + e.getMessage());
        }
    }

    public void cleanup() {
        try {
            
            if (renderThread != null && renderThread.isRunning()) {
                renderThread.stopRendering();
                try {
                    renderThread.join(2000); 
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }

            if (game != null && !isRemoteClient) {
                game.removePropertyChangeListener(this);
            }

            
            cleanupJLine();

            isInitialized = false;
        } catch (Exception e) {
            displayError("Error during cleanup: " + e.getMessage());
        }
    }

    
    public int getCurrentFps() {
        if (renderThread != null && renderThread.isRunning()) {
            return renderThread.getCurrentFps();
        }
        return 0;
    }

    
    public boolean isRenderingSystemActive() {
        return renderer != null && renderThread != null && renderThread.isRunning();
    }

    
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

    
    public TUIRenderer getRenderer() {
        return renderer;
    }

    
    public boolean isInitialized() {
        return isInitialized;
    }
}
