package org.example.View.TUI.StateViews;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the no action state, typically used when waiting for other players to connect or act.
 * Shows connected players, waiting status, and available commands.
 */
public class NoActionStateTUIView implements StateTUIView {
    /**
     * Snapshot of the game state during the no action phase.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs a NoActionStateTUIView with no initial game snapshot.
     */
    public NoActionStateTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the no action view.
     *
     * @param gameSnapshot the snapshot of the game state during the no action phase
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the no action state view, including connected players, waiting status, and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY + 1;
        int startX = 2;
        int maxY = startY + maxHeight - 5;

        buffer.writeString(startX, currentY++, getStateTitle(), TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        if (currentY < maxY && gameSnapshot != null) {
            int connectedPlayers = gameSnapshot.getAllPlayersData() != null ?
                gameSnapshot.getAllPlayersData().size() : 1;
            int totalPlayers = gameSnapshot.getNumPlayers();

            String playersInfo = String.format("Connected players: %d/%d",
                connectedPlayers, totalPlayers);
            buffer.writeString(startX, currentY++, playersInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY++;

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
            buffer.writeString(startX, currentY++, "Waiting for player information...", TUIRenderer.COLOR_YELLOW);
            currentY += 2;
        }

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
    }

    /**
     * Returns the title of the no action state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "⏸️  NO ACTION - Waiting for other players ⏸️";
    }

    /**
     * Returns instructions for the no action state.
     *
     * @return the instructions as a string
     */
    public String renderInstructions() {
        return "No Action State!";
    }

    /**
     * Returns a string listing the available commands in the no action state.
     *
     * @return the available commands as a string
     */
    @Override
    public String renderAvailableCommands() {
        return """
                start game            - Start the game
                quit                  - Exit the game
                """;
    }
}
