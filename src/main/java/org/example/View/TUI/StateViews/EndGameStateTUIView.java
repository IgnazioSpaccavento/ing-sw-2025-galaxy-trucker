package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

/**
 * TUI view for displaying the end game state, including final rankings and score breakdowns.
 * Renders the final results and available commands for the player.
 */
public class EndGameStateTUIView implements StateTUIView {
    /**
     * Snapshot of the game state at the end of the game.
     */
    private GameStateSnapshot gameSnapshot;

    /**
     * Constructs an EndGameStateTUIView with no initial game snapshot.
     */
    public EndGameStateTUIView() {
        this.gameSnapshot = null;
    }

    /**
     * Sets the game state snapshot to be used for rendering the end game view.
     *
     * @param gameSnapshot the snapshot of the game state at the end of the game
     */
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

    /**
     * Renders the end game state view, including final rankings, score breakdown, and available commands.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param player   the player for whom the view is rendered
     * @param startY   the starting Y position for rendering
     * @param maxHeight the maximum height available for rendering
     */
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        if (gameSnapshot == null) {
            buffer.writeString(2, startY, "Game state not available", TUIRenderer.COLOR_RED);
            return;
        }

        int currentY = startY + 1;
        int maxY = startY + maxHeight - 5;
        int screenWidth = buffer.getWidth();

        int centerX = screenWidth / 2;
        int y = currentY;

        y += 2;
        buffer.writeString(centerX - 10, y++, "🎉 GAME OVER 🎉", TUIRenderer.COLOR_BRIGHT_GREEN);
        y += 2;

        buffer.writeString(centerX - 12, y++, "🏆 FINAL RANKINGS 🏆", TUIRenderer.COLOR_BRIGHT_YELLOW);
        y += 2;

        if (gameSnapshot != null) {
            y = renderFinalRankings(buffer, centerX, y, maxY);
            y += 2;
            y = renderScoreBreakdown(buffer, centerX, y, maxY, player);
        }

        y += 3;
        buffer.writeString(centerX - 8, y++, "Thank you for playing!", TUIRenderer.COLOR_BRIGHT_CYAN);
        y++;
        buffer.writeString(centerX - 10, y++, "Press 'quit' to exit", TUIRenderer.COLOR_WHITE);

        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

    /**
     * Renders the final rankings section in the end game view.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param centerX  the X coordinate for centering text
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @return the updated Y position after rendering
     */
    private int renderFinalRankings(TUIScreenBuffer buffer, int centerX, int currentY, int maxY) {
        if (currentY >= maxY - 10) return currentY;

        List<String> finalRankings = gameSnapshot.getFinalRankings();
        List<Integer> finalScores = gameSnapshot.getFinalScores();

        if (finalRankings != null && finalScores != null) {
            for (int i = 0; i < finalRankings.size() && currentY < maxY - 3; i++) {
                String playerName = finalRankings.get(i);
                int score = finalScores.get(i);

                String position = getPositionText(i + 1);
                String rankingText = String.format("%s %s - %d points", position, playerName, score);

                String color = getRankingColor(i);
                buffer.writeString(centerX - rankingText.length() / 2, currentY++, rankingText, color);
            }
        }

        return currentY;
    }

    /**
     * Renders the score breakdown for the given player.
     *
     * @param buffer   the TUI screen buffer to render to
     * @param centerX  the X coordinate for centering text
     * @param currentY the current Y position for rendering
     * @param maxY     the maximum Y position for rendering
     * @param player   the player whose score breakdown is rendered
     * @return the updated Y position after rendering
     */
    private int renderScoreBreakdown(TUIScreenBuffer buffer, int centerX, int currentY, int maxY, Player player) {
        if (currentY >= maxY - 12) return currentY;

        buffer.writeString(centerX - 8, currentY++, "📊 Your Score Breakdown:", TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY++;

        int gameLevel = gameSnapshot.getLevel();
        List<String> finalRankings = gameSnapshot.getFinalRankings();

        if (finalRankings != null) {
            int playerPosition = -1;
            for (int i = 0; i < finalRankings.size(); i++) {
                if (finalRankings.get(i).equals(player.getNickname())) {
                    playerPosition = i;
                    break;
                }
            }

            if (playerPosition >= 0) {
                buffer.writeString(centerX - 10, currentY++, "Position Bonus:", TUIRenderer.COLOR_WHITE);
                int positionBonus = gameLevel == 1 ? (4 - playerPosition) : (8 - 2 * playerPosition);
                buffer.writeString(centerX - 5, currentY++, String.format("+%d points", positionBonus), TUIRenderer.COLOR_GREEN);
                currentY++;

                buffer.writeString(centerX - 10, currentY++, "Beautiful Ship Bonus:", TUIRenderer.COLOR_WHITE);
                boolean hasBeautifulShip = gameSnapshot.getBeautifulShipPlayers() != null &&
                        gameSnapshot.getBeautifulShipPlayers().contains(player.getNickname());
                if (hasBeautifulShip) {
                    int beautifulBonus = gameLevel == 1 ? 2 : 4;
                    buffer.writeString(centerX - 5, currentY++, String.format("+%d points", beautifulBonus), TUIRenderer.COLOR_GREEN);
                } else {
                    buffer.writeString(centerX - 5, currentY++, "No bonus", TUIRenderer.COLOR_BRIGHT_BLACK);
                }
                currentY++;

                buffer.writeString(centerX - 10, currentY++, "Cargo Bonus:", TUIRenderer.COLOR_WHITE);
                int cargoBonus = calculateCargoScore(player);
                buffer.writeString(centerX - 5, currentY++, String.format("+%d points", cargoBonus), TUIRenderer.COLOR_GREEN);
                currentY++;

                buffer.writeString(centerX - 10, currentY++, "Lost Components Penalty:", TUIRenderer.COLOR_WHITE);
                int lostComponents = player.getShip().getLostComponents().size();
                if (lostComponents > 0) {
                    buffer.writeString(centerX - 5, currentY++, String.format("-%d points", lostComponents), TUIRenderer.COLOR_RED);
                } else {
                    buffer.writeString(centerX - 5, currentY++, "No penalty", TUIRenderer.COLOR_GREEN);
                }
            }
        }

        return currentY;
    }

    /**
     * Calculates the cargo score for the given player based on the colors of cargo held.
     *
     * @param player the player whose cargo score is calculated
     * @return the total cargo score
     */
    private int calculateCargoScore(Player player) {
        int score = 0;
        for (Color color : player.getShip().getCargo()) {
            if (color.equals(Color.RED)) score += 4;
            else if (color.equals(Color.YELLOW)) score += 3;
            else if (color.equals(Color.GREEN)) score += 2;
            else if (color.equals(Color.BLUE)) score += 1;
        }
        return score;
    }

    /**
     * Returns a string representing the position text (e.g., "1st", "2nd") for the given ranking position.
     *
     * @param position the ranking position (1-based)
     * @return the position text with an appropriate emoji
     */
    private String getPositionText(int position) {
        return switch (position) {
            case 1 -> "🥇 1st";
            case 2 -> "🥈 2nd";
            case 3 -> "🥉 3rd";
            default -> String.format("🏅 %dth", position);
        };
    }

    /**
     * Returns the color code for the ranking position for display purposes.
     *
     * @param position the ranking position (0-based)
     * @return the color code string
     */
    private String getRankingColor(int position) {
        return switch (position) {
            case 0 -> TUIRenderer.COLOR_BRIGHT_YELLOW;
            case 1 -> TUIRenderer.COLOR_WHITE;
            case 2 -> TUIRenderer.COLOR_YELLOW;
            default -> TUIRenderer.COLOR_BRIGHT_WHITE;
        };
    }

    /**
     * Returns a string listing the available commands in the end game state.
     *
     * @return the available commands as a string
     */
    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                """;
    }

    /**
     * Returns the title of the end game state for display in the TUI.
     *
     * @return the state title string
     */
    @Override
    public String getStateTitle() {
        return "🎉 GAME OVER - Final Results! 🎉";
    }
}