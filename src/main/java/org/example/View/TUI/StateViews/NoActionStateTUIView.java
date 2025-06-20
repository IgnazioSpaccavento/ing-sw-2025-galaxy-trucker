package org.example.View.TUI.StateViews;

import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;

public class NoActionStateTUIView implements StateTUIView {
    
    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {
        int currentY = startY;
        int maxY = startY + maxHeight - 1;
        
        // Titolo dello stato
        buffer.writeString(2, currentY, getStateTitle(), TUIRenderer.COLOR_BRIGHT_CYAN);
        currentY += 2;
        
        // Informazioni sui giocatori connessi
        if (currentY < maxY) {
            String playersInfo = String.format("Giocatori connessi: %d/%d", 
                game.getConnectedPlayers(), game.getNumPlayers());
            buffer.writeString(2, currentY, playersInfo, TUIRenderer.COLOR_BRIGHT_WHITE);
            currentY += 2;
        }
        
        // Messaggio di attesa o pronto per iniziare
        if (currentY < maxY) {
            if (game.getConnectedPlayers() < game.getNumPlayers()) {
                String waitingMsg = String.format("In attesa di %d giocatori...", 
                    game.getNumPlayers() - game.getConnectedPlayers());
                buffer.writeString(2, currentY, waitingMsg, TUIRenderer.COLOR_YELLOW);
            } else {
                buffer.writeString(2, currentY, "Tutti i giocatori sono connessi - Pronto per iniziare!", TUIRenderer.COLOR_BRIGHT_GREEN);
            }
            currentY += 2;
        }
        
        // Comandi disponibili
        if (currentY < maxY - 2) {
            buffer.writeString(2, currentY, "💡 Comandi disponibili:", TUIRenderer.COLOR_BRIGHT_CYAN);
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
    public String getStateTitle() {
        return "⏳ NO ACTION STATE - In attesa ⏳";
    }
    
    public String renderInstructions() {
        return "No Action State!";
    }

    @Override
    public String renderAvailableCommands() {
        return """
                start game            - Avvia il gioco (solo primo giocatore)
                state                 - Mostra lo stato corrente del gioco
                -chat <messaggio>     - Invia un messaggio nella chat
                quit                  - Esci dal gioco
                """;
    }
}