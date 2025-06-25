package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.CircularGameBoardTUIView;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class EndGameStateTUIView implements StateTUIView {
    private GameStateSnapshot gameSnapshot;

    public EndGameStateTUIView() {
        this.gameSnapshot = null;
    }

    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }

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

        // Render game board and color legend using the dedicated class
        CircularGameBoardTUIView.renderGameBoard(buffer, gameSnapshot, screenWidth, maxY);
        CircularGameBoardTUIView.renderColorLegend(buffer, gameSnapshot, screenWidth, maxY);
    }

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

    private String getPositionText(int position) {
        switch (position) {
            case 1: return "🥇 1st";
            case 2: return "🥈 2nd";
            case 3: return "🥉 3rd";
            default: return String.format("🏅 %dth", position);
        }
    }

    private String getRankingColor(int position) {
        switch (position) {
            case 0: return TUIRenderer.COLOR_BRIGHT_YELLOW;
            case 1: return TUIRenderer.COLOR_WHITE;
            case 2: return TUIRenderer.COLOR_YELLOW;
            default: return TUIRenderer.COLOR_BRIGHT_WHITE;
        }
    }

    public String renderAvailableCommands() {
        return """
                quit - Exit the game
                """;
    }

    @Override
    public String getStateTitle() {
        return "🎉 GAME OVER - Final Results! 🎉";
    }
}