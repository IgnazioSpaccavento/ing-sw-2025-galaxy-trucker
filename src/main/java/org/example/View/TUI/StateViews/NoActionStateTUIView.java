package org.example.View.TUI.StateViews;

import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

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
    
    // Metodo per aggiornare lo snapshot
    public void setGameSnapshot(GameStateSnapshot gameSnapshot) {
        this.gameSnapshot = gameSnapshot;
    }
    
    @Override
    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
        int currentY = startY;
        int maxY = startY + maxHeight - 1;
        
        // Titolo dello stato
        buffer.writeString(2, currentY, getStateTitle(), TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY += 2;
        
        // Informazioni sui giocatori connessi usando i DTO
        if (currentY < maxY && gameSnapshot != null) {
            int connectedPlayers = gameSnapshot.getAllPlayersData() != null ? 
                gameSnapshot.getAllPlayersData().size() : 1;
            int totalPlayers = gameSnapshot.getNumPlayers();
            
            String playersInfo = String.format("Giocatori connessi: %d/%d", 
                connectedPlayers, totalPlayers);
            buffer.writeString(2, currentY, playersInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY += 2;
            
            // Messaggio di attesa o pronto per iniziare
            if (currentY < maxY) {
                if (connectedPlayers < totalPlayers) {
                    String waitingMsg = String.format("In attesa di %d giocatori...", 
                        totalPlayers - connectedPlayers);
                    buffer.writeString(2, currentY, waitingMsg, TUIRenderer.COLOR_YELLOW);
                } else {
                    buffer.writeString(2, currentY, "Tutti i giocatori sono connessi - Pronto per iniziare!", TUIRenderer.COLOR_BRIGHT_GREEN);
                }
                currentY += 2;
            }
        } else if (currentY < maxY) {
            // Fallback se non abbiamo gameSnapshot
            buffer.writeString(2, currentY, "In attesa di informazioni sui giocatori...", TUIRenderer.COLOR_YELLOW);
            currentY += 2;
        }
        
        // Lista dei giocatori connessi (se c'è spazio)
        if (currentY < maxY - 4 && gameSnapshot != null && gameSnapshot.getAllPlayersData() != null) {
            buffer.writeString(2, currentY, "👥 Giocatori connessi:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            
            for (String nickname : gameSnapshot.getAllPlayersData().keySet()) {
                if (currentY >= maxY - 2) break;
                String playerEntry = "  • " + nickname;
                if (nickname.equals(player.getNickname())) {
                    playerEntry += " (tu)";
                }
                buffer.writeString(4, currentY, playerEntry, TUIRenderer.COLOR_WHITE);
                currentY++;
            }
            currentY++;
        }

        // Available commands (if there's space)
        if (currentY < maxY - 2) {
            buffer.writeString(2, currentY, "💡 Available commands:", TUIRenderer.COLOR_BRIGHT_CYAN);
            currentY++;
            String commandsOutput = renderAvailableCommands();
            String[] commandLines = commandsOutput.split("\n");
            for (String line : commandLines) {
                if (currentY >= maxY) break;
                if (!line.trim().isEmpty()) {
                    buffer.writeString(4, currentY, line.trim(), TUIRenderer.COLOR_GREEN);
                    currentY++;
                }
            }
        }
    }

    @Override
    public String renderAvailableCommands() {
        return """
                state                  - Mostra lo stato attuale del gioco
                chat <messaggio>       - Invia un messaggio nella chat
                quit                   - Esci dal gioco""";
    }

    @Override
    public String getStateTitle() {
        return "⏸️ NO ACTION - Waiting for other players ⏸️";
    }
    
    public String renderInstructions() {
        return "No Action State!";
    }

}