package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.CircularGameBoardTUIView;


public class NoActionStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    // Costruttore senza parametri per compatibilità con TUIRenderer esistente
    public NoActionStateTUIView() {
        this.gameSnapshot = null;
    }

    // Costruttore che accetta il GameStateSnapshot
    public NoActionStateTUIView(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    // Costruttore che accetta il Game
    public NoActionStateTUIView(Game game) {
        this.gameSnapshot = null;
    }

    // Metodo per aggiornare lo snapshot
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;

        // Titolo dello stato
        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        // Informazioni sui giocatori connessi usando i DTO
        if (currentY < maxY && gameSnapshot != null) {
            int connectedPlayers = gameSnapshot.getAllPlayersData() != null ?
                gameSnapshot.getAllPlayersData().size() : 1;
            int totalPlayers = gameSnapshot.getNumPlayers();

            String playersInfo = String.format("Connected players: %d/%d",
                connectedPlayers, totalPlayers);
            buffer.writeString(startX, currentY++, playersInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY++;

            // Messaggio di attesa o pronto per iniziare
            if (currentY < maxY) {
                if (connectedPlayers < totalPlayers) {
                    String waitingMsg = String.format("Waiting for %d players...",
                        totalPlayers - connectedPlayers);
                    buffer.writeString(startX, currentY++, waitingMsg, TUIRenderer.COLOR_YELLOW);
                } else {
                    buffer.writeString(startX, currentY++, "All players connected - Ready to start!", TUIRenderer.COLOR_BRIGHT_GREEN);
                }
                currentY += 2;
            }
        } else if (currentY < maxY) {
            // Fallback se non abbiamo gameSnapshot
            buffer.writeString(startX, currentY++, "Waiting for player information...", TUIRenderer.COLOR_YELLOW);
            currentY += 2;
        }

        // Lista dei giocatori connessi (se c'è spazio)
        if (currentY < maxY - 4 && gameSnapshot != null && gameSnapshot.getAllPlayersData() != null) {
            buffer.writeString(startX, currentY++, "👥 Connected players:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;

            for (String nickname : gameSnapshot.getAllPlayersData().keySet()) {
                if (currentY >= maxY - 2) break;
                String playerEntry = "  • " + nickname;
                if (nickname.equals(player.getNickname())) {
                    playerEntry += " (you)";
                }
                buffer.writeString(startX + 2, currentY++, playerEntry, TUIRenderer.COLOR_WHITE);
            }
            currentY++;
        }

        // Available commands (if there's space)
        if (currentY < maxY - 2) {
            buffer.writeString(startX, currentY++, "💡 Available commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            String commandsOutput = renderAvailableCommands();
            String[] commandLines = commandsOutput.split("\\r?\\n");
            for (String line : commandLines) {
                if (currentY >= maxY) break;
                if (!line.trim().isEmpty()) {
                    buffer.writeString(startX + 2, currentY++, line.trim(), TUIRenderer.COLOR_GREEN);
                }
            }
        }

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    @Override
    public String getStateTitle() {
        return "⏸️  NO ACTION - Waiting for other players ⏸️";
    }

    public String renderInstructions() {
        return "No Action State!";
    }

    @Override
    public String renderAvailableCommands() {
        return """
                start game            - Start the game
                quit                  - Exit the game
                """;
    }
}
