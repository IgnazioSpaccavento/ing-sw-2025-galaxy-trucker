package org.example.View.TUI.StateViews;

import org.example.AdventureCard.AbandonedShip;
import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIScreenBuffer;

public class AbandonedShipTUIView implements StateTUIView {

    private String feedbackMessage = "";

    public String renderAbandonedShipCard(AbandonedShip abandonedShip) {
        StringBuilder sb = new StringBuilder();
        
        // Prima riga del rettangolo (30 caratteri totali)
        sb.append("┌────────────────────────────┐\n");
        
        // Riga vuota
        sb.append("│                            │\n");
        
        // Riga vuota aggiuntiva
        sb.append("│                            │\n");
        
        // Titolo colorato in verde (centrato)
        String titleText = "ABANDONED SHIP"; // 14 caratteri
        String coloredTitle = "\u001B[32m" + titleText + "\u001B[0m";
        int titlePadding = (28 - titleText.length()) / 2; // Centrato: (28-14)/2 = 7
        int remainingPadding = 28 - titleText.length() - titlePadding; // Per gestire numeri dispari
        
        sb.append("│");
        for (int i = 0; i < titlePadding; i++) {
            sb.append(" ");
        }
        sb.append(coloredTitle);
        for (int i = 0; i < remainingPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        // Riga vuota
        sb.append("│                            │\n");
        
        // Riga vuota aggiuntiva
        sb.append("│                            │\n");
        
        // Riga separatrice
        sb.append("│                            │\n");
        
        // Astronauti
        String astronautContent = "  Astronauts needed : " + abandonedShip.getNumNeededAstronaut();
        sb.append("│").append(astronautContent);
        int astronautPadding = 28 - getVisualLength(astronautContent);
        for (int i = 0; i < astronautPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        // Riga vuota tra le informazioni
        sb.append("│                            │\n");
        
        // Reward
        String rewardContent = "  Reward : " + abandonedShip.getReward();
        sb.append("│").append(rewardContent);
        int rewardPadding = 28 - getVisualLength(rewardContent);
        for (int i = 0; i < rewardPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        // Riga vuota tra le informazioni
        sb.append("│                            │\n");
        
        // Days
        String daysContent = "  Lost days : " + abandonedShip.getLostDays() + " days";
        sb.append("│").append(daysContent);
        int daysPadding = 28 - getVisualLength(daysContent);
        for (int i = 0; i < daysPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        // Riga vuota
        sb.append("│                            │\n");
        
        // Riga vuota aggiuntiva
        sb.append("│                            │\n");
        
        // Ultima riga del rettangolo
        sb.append("└────────────────────────────┘\n");
        
        return sb.toString();
    }
    
    // Metodo helper per calcolare la lunghezza visiva approssimativa
    private int getVisualLength(String text) {
        // Rimuovo i codici ANSI per il calcolo
        String withoutAnsi = text.replaceAll("\u001B\\[[0-9;]*m", "");
        
        // Conto le emoji come 2 caratteri visivi ciascuna
        int emojiCount = 0;
        for (int i = 0; i < withoutAnsi.length(); i++) {
            int codePoint = withoutAnsi.codePointAt(i);
            if (codePoint > 0x1F000) { // Range approssimativo delle emoji
                emojiCount++;
                if (Character.charCount(codePoint) == 2) {
                    i++; // Salta il surrogate pair
                }
            }
        }
        
        // Lunghezza base + emoji extra (ogni emoji conta come 2 ma è già contata come 1 o 2)
        return withoutAnsi.length() + emojiCount;
    }

    @Override
    public void render(TUIScreenBuffer buffer, Game game, Player player, int startY, int maxHeight) {

    }

    public String renderAvailableCommands() {
        return """
                  quit                   - Exit the game
                  state                  - Shows the current game status
                  chat                   - Send a message to the chat
                  choose double engine + battery
                  deselect double engine + battery
                  ready
                """;
    }

    @Override
    public String getStateTitle() {
        return "Abandoned Ship";
    }

    public String renderFeedback() {
        return feedbackMessage;
    }

    public void setFeedback(String message) {
        this.feedbackMessage = message;
    }

    public void clearFeedback() {
        this.feedbackMessage = "";
    }

}
