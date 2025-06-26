package org.example.View.TUI;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import java.util.HashMap;
import java.util.Map;

/**
 * Classe dedicata alla visualizzazione del game board circolare nell'interfaccia TUI
 */
public class CircularGameBoardTUIView {

    /**
     * Disegna il game board circolare nell'angolo in basso a destra dello schermo
     * 
     * @param buffer Buffer dello schermo dove disegnare
     * @param gameSnapshot Snapshot del gioco corrente
     * @param maxX Larghezza massima dello schermo
     * @param maxY Altezza massima dello schermo
     */
    public static void renderGameBoard(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot, int maxX, int maxY) {
        if (gameSnapshot == null) return;

        int level = gameSnapshot.getLevel();
        int boardCells = (level == 1) ? 18 : 24;
        
        // Dimensioni del board circolare
        int boardSize = Math.min(20, maxX / 5);
        int radius = boardSize / 2 - 2;
        
        // Posizione nell'angolo in basso a destra
        int boardStartX = maxX - boardSize - 2;
        int boardStartY = maxY - boardSize - 2;
        int centerX = boardStartX + boardSize / 2;
        int centerY = boardStartY + boardSize / 2;
        
        // Disegna il bordo del board
        drawBoardBorder(buffer, boardStartX, boardStartY, boardSize);
        
        // Titolo del board
        String title = String.format("BOARD (L%d)", level);
        int titleX = boardStartX + (boardSize - title.length()) / 2;
        buffer.writeString(titleX, boardStartY + 1, title, TUIRenderer.COLOR_BRIGHT_CYAN);
        
        // Disegna le celle del percorso circolare
        drawCircularPath(buffer, centerX, centerY, radius, boardCells, boardStartX, boardStartY, boardSize);
        
        // Disegna le posizioni dei giocatori
        drawPlayerPositions(buffer, gameSnapshot, centerX, centerY, radius, boardCells, boardStartX, boardStartY, boardSize);
    }

    /**
     * Disegna la legenda dei colori dei giocatori a sinistra del game board
     * 
     * @param buffer Buffer dello schermo dove disegnare
     * @param gameSnapshot Snapshot del gioco corrente
     * @param maxX Larghezza massima dello schermo
     * @param maxY Altezza massima dello schermo
     */
    public static void renderColorLegend(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot, int maxX, int maxY) {
        if (gameSnapshot == null) return;

        var allPlayersData = gameSnapshot.getAllPlayersData();
        if (allPlayersData == null || allPlayersData.isEmpty()) return;

        // Calcola la posizione del game board per posizionare la legenda a sinistra
        int boardSize = Math.min(20, maxX / 5);
        int boardStartX = maxX - boardSize - 2;
        int boardStartY = maxY - boardSize - 2;
        
        // Posiziona la legenda a sinistra del game board
        int legendX = boardStartX - 25; // 25 caratteri a sinistra del board
        int legendY = boardStartY + 2; // Allineata con la parte superiore del board
        
        // Assicurati che la legenda sia visibile
        if (legendX < 2) legendX = 2;
        
        buffer.writeString(legendX, legendY++, "═══ RANKING ═══", TUIRenderer.COLOR_BRIGHT_WHITE);
        legendY++;
        
        // Ottieni il ranking ordinato
        var ranking = gameSnapshot.getRanking();
        if (ranking != null && !ranking.isEmpty()) {
            int position = 1;
            for (var rankEntry : ranking) {
                var player = rankEntry.getKey(); // Questo è un Player
                String nickname = player.getNickname();
                
                // Trova i dati del giocatore corrispondenti
                PlayerShipData playerData = allPlayersData.get(nickname);
                if (playerData != null) {
                    String playerColor = getPlayerTUIColor(playerData.getPlayerColor());
                    
                    // Usa sempre la posizione dal ranking come fonte primaria
                    int pos = rankEntry.getValue() != null ? rankEntry.getValue() : playerData.getPosition();
                    
                    // Mostra posizione nel ranking, nickname e posizione sul board
                    String rankInfo = String.format("%d. %s (pos %d)", position, nickname, pos);
                    
                    buffer.writeString(legendX, legendY, "●", playerColor);
                    buffer.writeString(legendX + 2, legendY, rankInfo, TUIRenderer.COLOR_WHITE);
                    legendY++;
                    position++;
                    
                    if (legendY >= maxY - 2) break; // Non andare oltre il fondo dello schermo
                }
            }
        } else {
            // Fallback se il ranking non è disponibile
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
     * Disegna il bordo del board
     */
    private static void drawBoardBorder(TUIScreenBuffer buffer, int boardStartX, int boardStartY, int boardSize) {
        // Bordi orizzontali
        for (int x = 0; x < boardSize; x++) {
            buffer.writeString(boardStartX + x, boardStartY, "═", TUIRenderer.COLOR_WHITE);
            buffer.writeString(boardStartX + x, boardStartY + boardSize - 1, "═", TUIRenderer.COLOR_WHITE);
        }
        
        // Bordi verticali
        for (int y = 0; y < boardSize; y++) {
            buffer.writeString(boardStartX, boardStartY + y, "║", TUIRenderer.COLOR_WHITE);
            buffer.writeString(boardStartX + boardSize - 1, boardStartY + y, "║", TUIRenderer.COLOR_WHITE);
        }
        
        // Angoli
        buffer.writeString(boardStartX, boardStartY, "╔", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX + boardSize - 1, boardStartY, "╗", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX, boardStartY + boardSize - 1, "╚", TUIRenderer.COLOR_WHITE);
        buffer.writeString(boardStartX + boardSize - 1, boardStartY + boardSize - 1, "╝", TUIRenderer.COLOR_WHITE);
    }

    /**
     * Disegna le celle del percorso circolare
     */
    private static void drawCircularPath(TUIScreenBuffer buffer, int centerX, int centerY, int radius, 
                                       int boardCells, int boardStartX, int boardStartY, int boardSize) {
        for (int i = 0; i < boardCells; i++) {
            double angle = (-2 * Math.PI * i) / boardCells - Math.PI / 2; // Senso antiorario, inizia dall'alto
            int cellX = centerX + (int) (radius * Math.cos(angle));
            int cellY = centerY + (int) (radius * Math.sin(angle) * 0.5); // Comprime verticalmente per aspect ratio
            
            // Assicurati che le celle siano dentro i bordi
            if (isWithinBounds(cellX, cellY, boardStartX, boardStartY, boardSize)) {
                buffer.writeString(cellX, cellY, "·", TUIRenderer.COLOR_BRIGHT_BLACK);
            }
        }
    }

    /**
     * Disegna le posizioni dei giocatori sul percorso
     */
    private static void drawPlayerPositions(TUIScreenBuffer buffer, GameStateSnapshot gameSnapshot,
                                          int centerX, int centerY, int radius, int boardCells,
                                          int boardStartX, int boardStartY, int boardSize) {
        var allPlayersData = gameSnapshot.getAllPlayersData();
        if (allPlayersData == null) return;

        // Usa sempre il ranking come fonte primaria per le posizioni
        var ranking = gameSnapshot.getRanking();
        Map<String, Integer> rankingPositions = new HashMap<>();
        if (ranking != null) {
            for (var rankEntry : ranking) {
                rankingPositions.put(rankEntry.getKey().getNickname(), rankEntry.getValue());
            }
        }

        for (PlayerShipData playerData : allPlayersData.values()) {
            // Usa sempre la posizione dal ranking come fonte primaria
            int position = rankingPositions.getOrDefault(playerData.getPlayerNickname(), playerData.getPosition());
            
            if (position != 0 && position != -1) { // Mostra il punto solo se ha una posizione valida
                // Calcola la posizione visualizzata come valore assoluto modulo numero celle
                int visualPos = Math.abs(position);
                int cellIndex = (visualPos - 1) % boardCells;
                if (cellIndex < 0) cellIndex += boardCells; // assicura modulo positivo
                double angle = (-2 * Math.PI * cellIndex) / boardCells - Math.PI / 2; // Senso antiorario, inizia dall'alto
                int cellX = centerX + (int) (radius * Math.cos(angle));
                int cellY = centerY + (int) (radius * Math.sin(angle) * 0.5);
                
                // Assicurati che i giocatori siano dentro i bordi
                if (isWithinBounds(cellX, cellY, boardStartX, boardStartY, boardSize)) {
                    String playerColor = getPlayerTUIColor(playerData.getPlayerColor());
                    buffer.writeString(cellX, cellY, "●", playerColor);
                }
            }
        }
    }

    /**
     * Controlla se le coordinate sono all'interno dei bordi del board
     */
    private static boolean isWithinBounds(int x, int y, int boardStartX, int boardStartY, int boardSize) {
        return x > boardStartX && x < boardStartX + boardSize - 1 && 
               y > boardStartY + 1 && y < boardStartY + boardSize - 1;
    }

    /**
     * Converte il colore del giocatore nel codice colore TUI corrispondente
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