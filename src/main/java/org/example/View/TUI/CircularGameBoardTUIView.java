package org.example.View.TUI;

import java.util.HashMap;
import java.util.Map;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;

/**
 * Class dedicated to rendering the circular game board in the TUI interface.
 */
public class CircularGameBoardTUIView {

    /**
     * Draws the circular game board in the bottom right corner of the screen.
     *
     * @param buffer        the screen buffer to draw on
     * @param gameSnapshot  the current game state snapshot
     * @param maxX          the maximum screen width
     * @param maxY          the maximum screen height
     */
    public static void renderGameBoard(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot, int maxX, int maxY) {
        if (gameSnapshot == null) return;

        int level = gameSnapshot.getLevel();
        int boardCells = (level == 1) ? 18 : 24;
        
        
        int boardSize = Math.min(20, maxX / 5);
        int radius = boardSize / 2 - 2;
        
        
        int boardStartX = maxX - boardSize - 2;
        int boardStartY = maxY - boardSize - 2;
        int centerX = boardStartX + boardSize / 2;
        int centerY = boardStartY + boardSize / 2;
        
        
        drawBoardBorder(buffer, boardStartX, boardStartY, boardSize);
        
        
        String title = String.format("BOARD (L%d)", level);
        int titleX = boardStartX + (boardSize - title.length()) / 2;
        buffer.writeString(titleX, boardStartY + 1, title, TUIRenderer.COLOR_BRIGHT_CYAN);
        
        
        drawCircularPath(buffer, centerX, centerY, radius, boardCells, boardStartX, boardStartY, boardSize);
        
        
        drawPlayerPositions(buffer, gameSnapshot, centerX, centerY, radius, boardCells, boardStartX, boardStartY, boardSize);
    }

    /**
     * Draws the color legend for player rankings next to the game board.
     *
     * @param buffer        the screen buffer to draw on
     * @param gameSnapshot  the current game state snapshot
     * @param maxX          the maximum screen width
     * @param maxY          the maximum screen height
     */
    public static void renderColorLegend(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot, int maxX, int maxY) {
        if (gameSnapshot == null) return;

        var allPlayersData = gameSnapshot.getAllPlayersData();
        if (allPlayersData == null || allPlayersData.isEmpty()) return;

        
        int boardSize = Math.min(20, maxX / 5);
        int boardStartX = maxX - boardSize - 2;
        int boardStartY = maxY - boardSize - 2;
        
        
        int legendX = boardStartX - 25; 
        int legendY = boardStartY + 2; 
        
        
        if (legendX < 2) legendX = 2;
        
        buffer.writeString(legendX, legendY++, "═══ RANKING ═══", TUIRenderer.COLOR_BRIGHT_WHITE);
        legendY++;
        
        
        var ranking = gameSnapshot.getRanking();
        if (ranking != null && !ranking.isEmpty()) {
            int position = 1;
            for (var rankEntry : ranking) {
                var player = rankEntry.getKey(); 
                String nickname = player.getNickname();
                
                
                PlayerShipData playerData = allPlayersData.get(nickname);
                if (playerData != null) {
                    String playerColor = getPlayerTUIColor(playerData.getPlayerColor());
                    
                    
                    int pos = rankEntry.getValue() != null ? rankEntry.getValue() : playerData.getPosition();
                    
                    
                    String rankInfo = String.format("%d. %s (pos %d)", position, nickname, pos);
                    
                    buffer.writeString(legendX, legendY, "●", playerColor);
                    buffer.writeString(legendX + 2, legendY, rankInfo, TUIRenderer.COLOR_WHITE);
                    legendY++;
                    position++;
                    
                    if (legendY >= maxY - 2) break; 
                }
            }
        } else {
            
            for (PlayerShipData playerData : allPlayersData.values()) {
                String playerColor = getPlayerTUIColor(playerData.getPlayerColor());
                String nickname = playerData.getPlayerNickname();
                int pos = playerData.getPosition();
                String playerInfo = String.format("%s (pos %d)", nickname, pos);
                
                buffer.writeString(legendX, legendY, "●", playerColor);
                buffer.writeString(legendX + 2, legendY, playerInfo, TUIRenderer.COLOR_WHITE);
                legendY++;
                
                if (legendY >= maxY - 2) break;
            }
        }
    }

    /**
     * Draws the border of the circular game board.
     *
     * @param buffer        the screen buffer to draw on
     * @param boardStartX   the X coordinate to start drawing the board
     * @param boardStartY   the Y coordinate to start drawing the board
     * @param boardSize     the size of the board
     */
    private static void drawBoardBorder(TUIScreenBuffer buffer, int boardStartX, int boardStartY, int boardSize) {
        
        for (int x = 0; x < boardSize; x++) {
            buffer.writeString(boardStartX + x, boardStartY, "═", TUIRenderer.COLOR_WHITE);
            buffer.writeString(boardStartX + x, boardStartY + boardSize - 1, "═", TUIRenderer.COLOR_WHITE);
        }
        
        
        for (int y = 0; y < boardSize; y++) {
            buffer.writeString(boardStartX, boardStartY + y, "║", TUIRenderer.COLOR_WHITE);
            buffer.writeString(boardStartX + boardSize - 1, boardStartY + y, "║", TUIRenderer.COLOR_WHITE);
        }
        
        
        buffer.writeString(boardStartX, boardStartY, "╔", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX + boardSize - 1, boardStartY, "╗", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX, boardStartY + boardSize - 1, "╚", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX + boardSize - 1, boardStartY + boardSize - 1, "╝", TUIRenderer.COLOR_WHITE);
    }

    /**
     * Draws the circular path of the board.
     *
     * @param buffer        the screen buffer to draw on
     * @param centerX       the X coordinate of the board center
     * @param centerY       the Y coordinate of the board center
     * @param radius        the radius of the board
     * @param boardCells    the number of cells on the board
     * @param boardStartX   the X coordinate to start drawing the board
     * @param boardStartY   the Y coordinate to start drawing the board
     * @param boardSize     the size of the board
     */
    private static void drawCircularPath(TUIScreenBuffer buffer, int centerX, int centerY, int radius, 
                                       int boardCells, int boardStartX, int boardStartY, int boardSize) {
        for (int i = 0; i < boardCells; i++) {
            double angle = (-2 * Math.PI * i) / boardCells - Math.PI / 2; 
            int cellX = centerX + (int) (radius * Math.cos(angle));
            int cellY = centerY + (int) (radius * Math.sin(angle) * 0.5); 
            
            
            if (isWithinBounds(cellX, cellY, boardStartX, boardStartY, boardSize)) {
                buffer.writeString(cellX, cellY, "·", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        }
    }

    /**
     * Draws the player positions on the circular board.
     *
     * @param buffer        the screen buffer to draw on
     * @param gameSnapshot  the current game state snapshot
     * @param centerX       the X coordinate of the board center
     * @param centerY       the Y coordinate of the board center
     * @param radius        the radius of the board
     * @param boardCells    the number of cells on the board
     * @param boardStartX   the X coordinate to start drawing the board
     * @param boardStartY   the Y coordinate to start drawing the board
     * @param boardSize     the size of the board
     */
    private static void drawPlayerPositions(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot,
                                          int centerX, int centerY, int radius, int boardCells,
                                          int boardStartX, int boardStartY, int boardSize) {
        var allPlayersData = gameSnapshot.getAllPlayersData();
        if (allPlayersData == null) return;

        
        var ranking = gameSnapshot.getRanking();
        Map<String, Integer> rankingPositions = new HashMap<>();
        if (ranking != null) {
            for (var rankEntry : ranking) {
                rankingPositions.put(rankEntry.getKey().getNickname(), rankEntry.getValue());
            }
        }

        for (PlayerShipData playerData : allPlayersData.values()) {
            int position = rankingPositions.getOrDefault(playerData.getPlayerNickname(), playerData.getPosition());
            
            int visualPos = Math.abs(position);
            int cellIndex = (visualPos) % boardCells;
            if (cellIndex < 0) cellIndex += boardCells; 
            double angle = (-2 * Math.PI * cellIndex) / boardCells - Math.PI / 2; 
            int cellX = centerX + (int) (radius * Math.cos(angle));
            int cellY = centerY + (int) (radius * Math.sin(angle) * 0.5);
            
            if (isWithinBounds(cellX, cellY, boardStartX, boardStartY, boardSize)) {
                String playerColor = getPlayerTUIColor(playerData.getPlayerColor());
                buffer.writeString(cellX, cellY, "●", playerColor);
            }
        }
    }

    /**
     * Checks if the given coordinates are within the bounds of the board.
     *
     * @param x            the X coordinate
     * @param y            the Y coordinate
     * @param boardStartX  the X coordinate to start drawing the board
     * @param boardStartY  the Y coordinate to start drawing the board
     * @param boardSize    the size of the board
     * @return true if within bounds, false otherwise
     */
    private static boolean isWithinBounds(int x, int y, int boardStartX, int boardStartY, int boardSize) {
        return x > boardStartX && x < boardStartX + boardSize - 1 && 
               y > boardStartY + 1 && y < boardStartY + boardSize - 1;
    }

    /**
     * Returns the TUI color code for a given player color string.
     *
     * @param playerColor the player's color as a string
     * @return the TUI color code string
     */
    private static String getPlayerTUIColor(String playerColor) {
        if (playerColor == null) return TUIRenderer.COLOR_WHITE;
        
        return switch (playerColor.toLowerCase()) {
            case "red", "r" -> TUIRenderer.COLOR_BRIGHT_RED;
            case "green", "g" -> TUIRenderer.COLOR_BRIGHT_GREEN;
            case "blue", "b" -> TUIRenderer.COLOR_BRIGHT_BLUE;
            case "yellow", "y" -> TUIRenderer.COLOR_BRIGHT_YELLOW;
            default -> TUIRenderer.COLOR_WHITE;
        };
    }
} 