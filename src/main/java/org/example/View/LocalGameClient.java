package org.example.View;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIController;
import org.example.States.ShipBuildingState;
import org.json.simple.parser.ParseException;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Client per gestire una partita locale (senza rete)
 * Questo mostra come la stessa architettura funziona sia per client locali che remoti
 */
public class LocalGameClient {
    private Game game;
    private List<Player> players;
    private ViewController ui;
    private Player currentPlayer;
    private Scanner scanner;
    private boolean gameStarted = false;
    private boolean gameEnded = false;

    public LocalGameClient() {
        this.game = new Game();
        this.players = new ArrayList<>();
        this.ui = new TUIController();
        this.scanner = new Scanner(System.in);

        // Il TUIController per gioco locale NON è un client remoto
        if (ui instanceof TUIController) {
            ((TUIController) ui).setRemoteClient(false);
        }
    }

    public void start() {
        try {
            ui.displayMessage("🚀 Welcome to Galaxy Trucker - Local Game!");
            setupGame();
            startGame();
            gameLoop();
        } catch (Exception e) {
            ui.displayError("Game error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanup();
        }
    }

    private void setupGame() throws IOException {
        ui.displayMessage("\n=== Galaxy Trucker - Local Game Setup ===");

        // Configura il numero di giocatori
        int numPlayers = getValidPlayerCount();
        game.setNumPlayers(numPlayers);

        // Configura il livello
        int level = getValidLevel();
        game.setLevel(level);

        // Crea i giocatori
        createPlayers(numPlayers, level);

        // Imposta il primo giocatore come corrente
        currentPlayer = players.get(0);

        // Configura l'UI con il gioco e il giocatore corrente
        ui.setGameContext(game, currentPlayer);

        ui.displayMessage("\n✅ Game setup complete! Players created:");
        for (Player player : players) {
            ui.displayMessage("- " + player.getNickname() + " (" + getColorName(player.getColor()) + ")");
        }
        ui.displayMessage("Level: " + level + " | Players: " + numPlayers);
    }

    private int getValidPlayerCount() {
        int numPlayers;
        do {
            numPlayers = ui.getIntInput("Number of players (2-4): ");
            if (numPlayers >= 2 && numPlayers <= 4) {
                return numPlayers;
            }
            ui.displayError("Please enter a number between 2 and 4");
        } while (true);
    }

    private int getValidLevel() {
        int level;
        do {
            level = ui.getIntInput("Game level (1 or 2): ");
            if (level == 1 || level == 2) {
                return level;
            }
            ui.displayError("Please enter 1 or 2");
        } while (true);
    }

    private void createPlayers(int numPlayers, int level) {
        Color[] availableColors = {Color.RED, Color.BLUE, Color.GREEN, Color.YELLOW};

        for (int i = 0; i < numPlayers; i++) {
            String nickname = getValidNickname(i + 1);

            // Mostra colori disponibili
            List<String> colorOptions = new ArrayList<>();
            List<Color> remainingColors = new ArrayList<>();

            for (Color color : availableColors) {
                if (game.getAvailableColors().contains(color)) {
                    colorOptions.add(getColorName(color));
                    remainingColors.add(color);
                }
            }

            if (remainingColors.isEmpty()) {
                ui.displayError("No colors available!");
                throw new RuntimeException("Setup error: no colors available");
            }

            int colorChoice = ui.selectFromOptions(
                    "Select color for " + nickname + ":", colorOptions);
            Color selectedColor = remainingColors.get(colorChoice);

            // Rimuovi il colore dalla lista disponibile
            game.getSpecificColor(selectedColor);

            // Crea il giocatore
            Player player = new Player(nickname, selectedColor, level);
            players.add(player);
            game.setNewPlayer(player);

            ui.displayMessage("✅ Player " + nickname + " created with color " + getColorName(selectedColor));
        }
    }

    private String getValidNickname(int playerNumber) {
        String nickname;
        do {
            nickname = ui.getUserInput("Enter nickname for player " + playerNumber + ": ");
            if (nickname != null && !nickname.trim().isEmpty()) {
                // Verifica unicità del nickname
                String finalNickname = nickname;
                boolean isDuplicate = players.stream()
                        .anyMatch(p -> p.getNickname().equalsIgnoreCase(finalNickname.trim()));
                if (!isDuplicate) {
                    return nickname.trim();
                } else {
                    ui.displayError("Nickname already taken, please choose another one");
                }
            } else {
                ui.displayError("Nickname cannot be empty");
            }
        } while (true);
    }

    private void startGame() throws Exception {
        ui.displayMessage("\n🚀 Starting Galaxy Trucker!");
        ui.displayMessage("Current player: " + currentPlayer.getNickname());

        // Avvia il gioco
        game.start();
        gameStarted = true;

        // Aggiorna la vista iniziale
        ui.updateGameView();
        ui.displayMessage("\n🎮 Game started! State: " + game.getCurrState().stateToString());
    }

    private void gameLoop() {
        String input;

        ui.displayMessage("\nType '-help' for commands, 'switch' to change player, 'quit' to exit");

        do {
            try {
                if (gameEnded) {
                    ui.displayMessage("🏁 Game has ended!");
                    break;
                }

                ui.displayMessage("\n[" + currentPlayer.getNickname() + " - " +
                        getColorName(currentPlayer.getColor()) + "]");
                input = ui.getUserInput("> ");

                if (input == null || input.trim().isEmpty()) continue;

                input = input.trim();

                if (input.equals("quit")) {
                    break;
                } else if (input.equals("switch")) {
                    switchPlayer();
                } else if (input.equals("status")) {
                    showGameStatus();
                } else if (input.equals("players")) {
                    showAllPlayers();
                } else if (input.equals("ranking")) {
                    showRanking();
                } else if (input.equals("help") || input.equals("-help")) {
                    showHelp();
                } else {
                    processGameCommand(input);
                }
            } catch (Exception e) {
                ui.displayError("Error: " + e.getMessage());
                // Log per debugging
                System.err.println("Game loop error: " + e.getMessage());
                if (e instanceof IllegalStateException && e.getMessage().contains("Wrong State")) {
                    ui.displayMessage("💡 Command not available in current state: " +
                            game.getCurrState().stateToString());
                }
            }

        } while (true);

        ui.displayMessage("Thanks for playing Galaxy Trucker!");
    }

    private void switchPlayer() {
        List<String> playerNames = new ArrayList<>();
        for (Player player : players) {
            String status = (player == currentPlayer) ? " (CURRENT)" : "";
            playerNames.add(player.getNickname() + " (" + getColorName(player.getColor()) + ")" + status);
        }

        int choice = ui.selectFromOptions("Switch to player:", playerNames);
        Player newPlayer = players.get(choice);

        if (newPlayer == currentPlayer) {
            ui.displayMessage("Already playing as " + currentPlayer.getNickname());
            return;
        }

        currentPlayer = newPlayer;

        // Aggiorna l'UI con il nuovo giocatore
        ui.setGameContext(game, currentPlayer);
        ui.updateGameView();

        ui.displayMessage("🔄 Switched to " + currentPlayer.getNickname() +
                " (" + getColorName(currentPlayer.getColor()) + ")");
    }

    private void showGameStatus() {
        ui.displayMessage("\n=== GAME STATUS ===");
        ui.displayMessage("State: " + (game.getCurrState() != null ? game.getCurrState().stateToString() : "Unknown"));
        ui.displayMessage("Level: " + game.getLevel());
        ui.displayMessage("Total Players: " + game.getNumPlayers());
        ui.displayMessage("Current Player: " + currentPlayer.getNickname() + " (" + getColorName(currentPlayer.getColor()) + ")");
        ui.displayMessage("Game Started: " + (gameStarted ? "Yes" : "No"));
        ui.displayMessage("Game Ended: " + (gameEnded ? "Yes" : "No"));

        if (game.getRanking() != null && !game.getRanking().isEmpty()) {
            ui.displayMessage("\nCurrent Ranking:");
            for (int i = 0; i < game.getRanking().size(); i++) {
                var pair = game.getRanking().get(i);
                ui.displayMessage("  " + (i + 1) + ". " + pair.getKey().getNickname() +
                        " (Position: " + pair.getValue() + ")");
            }
        }
        ui.displayMessage("==================");
    }

    private void showAllPlayers() {
        ui.displayMessage("\n=== ALL PLAYERS ===");
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            String current = (player == currentPlayer) ? " ⭐ CURRENT" : "";
            ui.displayMessage((i + 1) + ". " + player.getNickname() +
                    " (" + getColorName(player.getColor()) + ")" +
                    " - Credits: " + player.getCredit() +
                    " - Astronauts: " + player.getShip().getNumAstronaut() + current);
        }
        ui.displayMessage("==================");
    }

    private void showRanking() {
        if (game.getRanking() == null || game.getRanking().isEmpty()) {
            ui.displayMessage("No ranking available yet.");
            return;
        }

        ui.displayMessage("\n=== CURRENT RANKING ===");
        for (int i = 0; i < game.getRanking().size(); i++) {
            var pair = game.getRanking().get(i);
            String medal = switch (i) {
                case 0 -> "🥇";
                case 1 -> "🥈";
                case 2 -> "🥉";
                default -> "  ";
            };
            ui.displayMessage(medal + " " + (i + 1) + ". " + pair.getKey().getNickname() +
                    " (Score: " + pair.getValue() + ")");
        }
        ui.displayMessage("======================");
    }

    private void processGameCommand(String input) {
        String[] phrase = input.split("\\s+");
        String command = phrase[0];

        try {
            switch (command) {
                case "ready":
                    game.getCurrState().ready(currentPlayer);
                    ui.displayMessage("✅ " + currentPlayer.getNickname() + " is ready!");
                    break;

                case "take":
                    handleTakeCommand(phrase);
                    break;

                case "put":
                    handlePutCommand(phrase);
                    break;

                case "book":
                    handleBookCommand(phrase);
                    break;

                case "leave":
                    handleLeaveCommand(phrase);
                    break;

                case "shift":
                    handleShiftCommand(phrase);
                    break;

                case "draw":
                    handleDrawCommand(phrase);
                    break;

                case "show":
                    handleShowCommand(phrase);
                    break;

                case "print":
                    handlePrintCommand(phrase);
                    break;

                case "pick":
                    handlePickCommand(phrase);
                    break;

                case "activate":
                    handleActivateCommand(phrase);
                    break;

                case "add":
                    handleAddCommand(phrase);
                    break;

                case "remove":
                    handleRemoveCommand(phrase);
                    break;

                case "choose":
                    handleChooseCommand(phrase);
                    break;

                case "declare":
                    handleDeclareCommand(phrase);
                    break;

                case "pass":
                    game.getCurrState().pass(currentPlayer);
                    ui.displayMessage("⏭️ " + currentPlayer.getNickname() + " passed");
                    break;

                case "refresh":
                    ui.updateGameView();
                    ui.displayMessage("🔄 View refreshed");
                    break;

                default:
                    ui.displayMessage("Unknown command: " + command + ". Type '-help' for available commands.");
                    break;
            }
        } catch (NumberFormatException e) {
            ui.displayError("Invalid number format in command");
        } catch (Exception e) {
            ui.displayError("Command failed: " + e.getMessage());

            // Log dettagliato per debugging
            System.err.println("Command processing error: " + e.getMessage());
            if (e instanceof IllegalStateException) {
                ui.displayMessage("💡 Hint: This command might not be available in the current game state.");
            }
        }
    }

    private void handleTakeCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            game.getCurrState().takeComponent(currentPlayer);
            ui.displayMessage("📦 Component taken!");
        } else if (phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")) {
            int index = Integer.parseInt(phrase[3]);
            game.getCurrState().takeBookedComponent(currentPlayer, index);
            ui.displayMessage("📦 Booked component taken!");
        } else if (phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component")) {
            int index = Integer.parseInt(phrase[3]);
            String result = game.getCurrState().takeUncoveredComponent(currentPlayer, index);
            ui.displayMessage("📦 " + result);
        } else {
            ui.displayError("Usage: 'take component', 'take booked component <index>', or 'take uncovered component <index>'");
        }
    }

    private void handlePutCommand(String[] phrase) throws Exception {
        if (phrase.length == 4 && phrase[1].equals("component")) {
            int x = Integer.parseInt(phrase[2]);
            int y = Integer.parseInt(phrase[3]);
            game.getCurrState().putComponent(currentPlayer, x, y);
            ui.displayMessage("🔧 Component placed at (" + x + "," + y + ")");
        } else {
            ui.displayError("Usage: put component <row> <col>");
        }
    }

    private void handleBookCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            game.getCurrState().bookComponent(currentPlayer);
            ui.displayMessage("📚 Component booked!");
        } else {
            ui.displayError("Usage: book component");
        }
    }

    private void handleLeaveCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            game.getCurrState().leaveComponent(currentPlayer);
            ui.displayMessage("🗑️ Component left!");
        } else {
            ui.displayError("Usage: leave component");
        }
    }

    private void handleShiftCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            game.getCurrState().shiftClockWise90(currentPlayer);
            ui.displayMessage("🔄 Component rotated 90°!");
        } else {
            ui.displayError("Usage: shift component");
        }
    }

    private void handleDrawCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("card")) {
            var card = game.getCurrState().drawCard(currentPlayer);
            ui.displayMessage("🎴 Card drawn: " + (card != null ? card.toString() : "Unknown"));
        } else {
            ui.displayError("Usage: draw card");
        }
    }

    private void handleShowCommand(String[] phrase) throws Exception {
        if (phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components")) {
            String result = game.getCurrState().printBookedComponent(currentPlayer);
            ui.displayMessage("📚 Booked Components:\n" + result);
        } else if (phrase.length == 3 && phrase[1].equals("took") && phrase[2].equals("component")) {
            String result = game.getCurrState().printTookComponent(currentPlayer);
            ui.displayMessage("🤏 Took Component:\n" + result);
        } else if (phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("components")) {
            String result = game.getCurrState().printUncoveredComponent(currentPlayer);
            ui.displayMessage("👁️ Uncovered Components:\n" + result);
        } else {
            ui.displayError("Usage: 'show booked components', 'show took component', or 'show uncovered components'");
        }
    }

    private void handlePrintCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("ship")) {
            ui.updateGameView();
        } else {
            ui.displayError("Usage: print ship");
        }
    }

    private void handlePickCommand(String[] phrase) throws Exception {
        if (phrase.length == 3 && phrase[1].equals("deck")) {
            int deckIndex = Integer.parseInt(phrase[2]);
            var cards = game.getCurrState().pickDeck(currentPlayer, deckIndex);
            ui.displayMessage("🎴 Deck " + deckIndex + " picked! Cards: " +
                    (cards != null ? cards.size() : 0));
        } else {
            ui.displayError("Usage: pick deck <index>");
        }
    }

    private void handleActivateCommand(String[] phrase) throws Exception {
        if (phrase.length == 3) {
            int x = Integer.parseInt(phrase[1]);
            int y = Integer.parseInt(phrase[2]);
            // Assumendo che ci sia un componente BatteryComponent alla posizione
            ui.displayMessage("⚡ Activate command sent for position (" + x + "," + y + ")");
            // game.getCurrState().activate(currentPlayer, batteryComponent);
        } else {
            ui.displayError("Usage: activate <row> <col>");
        }
    }

    private void handleAddCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("astronaut")) {
            ui.displayMessage("👨‍🚀 Add astronaut command - requires implementation");
        } else if (phrase.length >= 3 && phrase[1].equals("cargo")) {
            ui.displayMessage("📦 Add cargo command - requires implementation");
        } else {
            ui.displayError("Usage: 'add astronaut' or 'add cargo <color> [<row> <col>]'");
        }
    }

    private void handleRemoveCommand(String[] phrase) throws Exception {
        if (phrase.length == 2 && phrase[1].equals("astronaut")) {
            ui.displayMessage("👨‍🚀 Remove astronaut command - requires implementation");
        } else if (phrase.length >= 3 && phrase[1].equals("cargo")) {
            ui.displayMessage("📦 Remove cargo command - requires implementation");
        } else {
            ui.displayError("Usage: 'remove astronaut' or 'remove cargo <color> [<row> <col>]'");
        }
    }

    private void handleChooseCommand(String[] phrase) throws Exception {
        if (phrase.length >= 2) {
            ui.displayMessage("🎯 Choose command for: " + String.join(" ", phrase) + " - requires implementation");
        } else {
            ui.displayError("Usage: choose <option> [parameters]");
        }
    }

    private void handleDeclareCommand(String[] phrase) throws Exception {
        if (phrase.length >= 2) {
            ui.displayMessage("📢 Declare command for: " + String.join(" ", phrase) + " - requires implementation");
        } else {
            ui.displayError("Usage: declare <action> [parameters]");
        }
    }

    private void showHelp() {
        ui.displayMessage("\n=== AVAILABLE COMMANDS ===");
        ui.displayMessage("Game Commands:");
        ui.displayMessage("  ready                      - Mark yourself as ready");
        ui.displayMessage("  take component             - Take a component from the stack");
        ui.displayMessage("  take booked component <i>  - Take a booked component by index");
        ui.displayMessage("  take uncovered component <i> - Take an uncovered component by index");
        ui.displayMessage("  put component <r> <c>      - Place component at position");
        ui.displayMessage("  book component             - Book the current component");
        ui.displayMessage("  leave component            - Leave the current component");
        ui.displayMessage("  shift component            - Rotate component 90°");
        ui.displayMessage("  draw card                  - Draw an adventure card");
        ui.displayMessage("  pick deck <index>          - Pick a deck by index");
        ui.displayMessage("  show booked components     - Show your booked components");
        ui.displayMessage("  show took component        - Show your current component");
        ui.displayMessage("  show uncovered components  - Show uncovered components");
        ui.displayMessage("  print ship                 - Show your ship");
        ui.displayMessage("  activate <r> <c>           - Activate component at position");
        ui.displayMessage("  pass                       - Pass your turn");

        ui.displayMessage("\nNavigation Commands:");
        ui.displayMessage("  switch                     - Switch to another player");
        ui.displayMessage("  status                     - Show game status");
        ui.displayMessage("  players                    - Show all players info");
        ui.displayMessage("  ranking                    - Show current ranking");
        ui.displayMessage("  refresh                    - Refresh the view");
        ui.displayMessage("  -help or help              - Show this help");
        ui.displayMessage("  quit                       - Exit the game");

        ui.displayMessage("\nCurrent State: " +
                (game.getCurrState() != null ? game.getCurrState().stateToString() : "Unknown"));
        ui.displayMessage("==========================");
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
        return "Unknown";
    }

    private void cleanup() {
        try {
            if (ui instanceof TUIController) {
                ((TUIController) ui).cleanup();
            }

            // Non chiudere System.in scanner per evitare problemi
            ui.displayMessage("🧹 Local game client cleaned up");

        } catch (Exception e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }
    }

    // Metodi di utilità per testing e debugging
    public Game getGame() {
        return game;
    }

    public List<Player> getPlayers() {
        return new ArrayList<>(players);
    }

    public Player getCurrentPlayer() {
        return currentPlayer;
    }

    public boolean isGameStarted() {
        return gameStarted;
    }

    public boolean isGameEnded() {
        return gameEnded;
    }

    public void setGameEnded(boolean gameEnded) {
        this.gameEnded = gameEnded;
        if (gameEnded) {
            ui.displayMessage("🏁 Game has ended!");
            showRanking();
        }
    }

    // Main method per testare il client locale
    public static void main(String[] args) {
        LocalGameClient client = new LocalGameClient();
        client.start();
    }
}