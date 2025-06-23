package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

public abstract class AdventureCardTUIView {

    public abstract String renderCard(AdventureCard card);
    
    // Nuovo metodo astratto che usa AdventureCardData
    public abstract String renderCardData(AdventureCardData cardData);
    
    // Metodo per creare l'header della carta con il livello nell'angolo destro
    protected String createCardHeader(AdventureCard card) {
        StringBuilder sb = new StringBuilder();
        
        // Prima riga del rettangolo con livello nell'angolo destro (30 caratteri totali)
        String levelText = "Lv." + card.getLevel();
        int levelPadding = 28 - levelText.length(); // Spazio rimanente per allineare a destra
        
        sb.append("┌");
        for (int i = 0; i < levelPadding; i++) {
            sb.append("─");
        }
        sb.append(levelText).append("┐\n");
        
        return sb.toString();
    }
    
    // Metodo per creare l'header della carta con il livello dall'AdventureCardData
    protected String createCardHeaderFromData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        // Prima riga del rettangolo con livello nell'angolo destro (30 caratteri totali)
        String levelText = "Lv." + cardData.getLevel();
        int levelPadding = 28 - levelText.length(); // Spazio rimanente per allineare a destra
        
        sb.append("┌");
        for (int i = 0; i < levelPadding; i++) {
            sb.append("─");
        }
        sb.append(levelText).append("┐\n");
        
        return sb.toString();
    }
    
    // Metodo per creare il footer della carta
    protected String createCardFooter() {
        return "└────────────────────────────┘\n";
    }
    
    // Metodo per creare una riga vuota
    protected String createEmptyLine() {
        return "│                            │\n";
    }
    
    // Metodo per creare il titolo centrato e colorato
    protected String createCenteredTitle(String titleText) {
        StringBuilder sb = new StringBuilder();
        
        String coloredTitle = "\u001B[32m" + titleText + "\u001B[0m";
        int titlePadding = (28 - titleText.length()) / 2;
        int remainingPadding = 28 - titleText.length() - titlePadding;
        
        sb.append("│");
        for (int i = 0; i < titlePadding; i++) {
            sb.append(" ");
        }
        sb.append(coloredTitle);
        for (int i = 0; i < remainingPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        return sb.toString();
    }
    
    // Metodo per creare una riga con contenuto allineato a sinistra
    protected String createContentLine(String content) {
        StringBuilder sb = new StringBuilder();
        
        sb.append("│").append(content);
        int padding = 28 - getVisualLength(content);
        for (int i = 0; i < padding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        return sb.toString();
    }
    
    // Metodo helper per ottenere l'emoji del colore
    protected String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⚪"; // Default per colori non riconosciuti
    }
    
    // Metodo helper per calcolare la lunghezza visiva approssimativa
    protected int getVisualLength(String text) {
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
}
