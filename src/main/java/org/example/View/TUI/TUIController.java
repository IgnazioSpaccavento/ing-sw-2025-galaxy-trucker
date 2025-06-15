package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import org.example.View.ViewController;

import java.beans.PropertyChangeEvent;
import java.util.List;
import java.util.Scanner;

public class TUIController implements ViewController {
    private final Scanner scanner = new Scanner(System.in);
    private TUIView tuiView;
    private Game game;
    private Player player;

    private boolean isRemoteClient = false;
    private boolean isInitialized = false;
    private boolean suppressUpdate = false;

    public TUIController() {
    }

    @Override
    public void setGameContext(Object game, Object player) {
        try {
            this.game = (Game) game;
            this.player = (Player) player;

            if (this.game != null && this.player != null) {
                this.tuiView = new TUIView(this.game, this.player);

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
                // Per azioni di componenti del player corrente, non mostrare messaggi né fare update
                // L'update verrà gestito dal sync remoto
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
                // Non fare update automatico qui per evitare triple stampe
            } else {
                displayMessage(playerNick + "'s ship has been updated");
            }
        }
    }

    // Metodi per client remoto - gestiscono le notifiche dal server
    public void onPlayerAction(String playerNick, String action, String details) {
        if (!isRemoteClient) return;

        if (playerNick.equals("SYSTEM")) {
            displayMessage(details);
            return;
        }

        if (player != null && playerNick.equals(player.getNickname())) {
            // Non mostrare le proprie azioni per evitare duplicati
            return;
        }

        displayMessage("👤 " + playerNick + " " + action +
                (details != null && !details.isEmpty() ? " - " + details : ""));
    }

    public void onShipUpdated(String playerNick) {
        if (!isRemoteClient) return;

        if (player != null && playerNick.equals(player.getNickname())) {
            // Aggiorna la vista solo per la nostra nave, ma senza messaggi di conferma
            // Usiamo un piccolo delay per evitare conflitti con altri sync
            try {
                Thread.sleep(50); // Piccolo delay per evitare race conditions
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            forceUpdate();
            return;
        }

        displayMessage(playerNick + "'s ship has been updated");
    }

    public void onComponentsUpdated() {
        if (!isRemoteClient) return;
        // Non fare nulla per evitare spam di aggiornamenti
    }

    public void refreshView() {
        forceUpdate();
    }

    @Override
    public void updateGameView() {
        forceUpdate();
    }

    public void forceUpdate() {
        try {
            if (isInitialized && tuiView != null && game != null && player != null) {
                if (game.getCurrState() != null) {
                    updateGameViewInternal();
                }
            }
        } catch (Exception e) {
            displayError("Error in force update: " + e.getMessage());
        }
    }

    private void updateGameViewInternal() {
        try {
            suppressUpdate = true; // Previeni aggiornamenti ricorsivi
            clearScreen();
            printHeader();
            tuiView.renderGame();
            printFooter();
        } catch (Exception e) {
            displayError("Error rendering game view: " + e.getMessage());
            System.err.println("TUIController updateGameView error: " + e.getMessage());
        } finally {
            suppressUpdate = false;
        }
    }

    private void printHeader() {
        String playerInfo = "Player: " + leftPad(player.getNickname(), 15);
        String stateInfo = "State: " + leftPad(game.getCurrState().stateToString(), 30);
        String modeInfo = isRemoteClient ? "Remote" : "Local";

        System.out.println("╔" + "═".repeat(80) + "╗");
        System.out.println("║ " + playerInfo + " | " + stateInfo + " | " + leftPad(modeInfo, 6) + " ║");
        System.out.println("╚" + "═".repeat(80) + "╝");
    }

    private void printFooter() {
        System.out.println("╔" + "═".repeat(80) + "╗");
        System.out.println("║ Type '-help' for commands | 'quit' to exit" + " ".repeat(36) + "║");
        System.out.println("╚" + "═".repeat(80) + "╝");
    }

    @Override
    public void displayMessage(String message) {
        if (message != null && !message.trim().isEmpty()) {
            System.out.println(message);
        }
    }

    @Override
    public void displayError(String error) {
        if (error != null && !error.trim().isEmpty()) {
            System.err.println("Error: " + error);
        }
    }

    @Override
    public String getUserInput(String prompt) {
        if (prompt != null && !prompt.isEmpty()) {
            System.out.print(prompt);
        }
        String input = scanner.nextLine();
        return input != null ? input.trim() : "";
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
            if (game != null && !isRemoteClient) {
                game.removePropertyChangeListener(this);
            }

            isInitialized = false;
            displayMessage("🧹 TUI Controller cleaned up");
        } catch (Exception e) {
            displayError("Error during cleanup: " + e.getMessage());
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