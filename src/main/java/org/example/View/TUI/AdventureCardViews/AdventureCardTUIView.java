package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

public abstract class AdventureCardTUIView {

    public abstract String renderCard(AdventureCard card);
    
    
    public abstract String renderCardData(AdventureCardData cardData);
    
    
    protected String createCardHeader(AdventureCard card) {
        StringBuilder sb = new StringBuilder();
        
        
        String levelText = "Lv." + card.getLevel();
        int levelPadding = 28 - levelText.length(); 
        
        sb.append("┌");
        for (int i = 0; i < levelPadding; i++) {
            sb.append("─");
        }
        sb.append(levelText).append("┐\n");
        
        return sb.toString();
    }
    
    
    protected String createCardHeaderFromData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        String levelText = "Lv." + cardData.getLevel();
        int levelPadding = 28 - levelText.length(); 
        
        sb.append("┌");
        for (int i = 0; i < levelPadding; i++) {
            sb.append("─");
        }
        sb.append(levelText).append("┐\n");
        
        return sb.toString();
    }
    
    
    protected String createCardFooter() {
        return "└────────────────────────────┘\n";
    }
    
    
    protected String createEmptyLine() {
        return "│                            │\n";
    }
    
    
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
    
    
    protected String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⚪"; 
    }
    
    
    protected int getVisualLength(String text) {
        
        String withoutAnsi = text.replaceAll("\u001B\\[[0-9;]*m", "");
        
        
        int emojiCount = 0;
        for (int i = 0; i < withoutAnsi.length(); i++) {
            int codePoint = withoutAnsi.codePointAt(i);
            if (codePoint > 0x1F000) { 
                emojiCount++;
                if (Character.charCount(codePoint) == 2) {
                    i++; 
                }
            }
        }
        
        
        return withoutAnsi.length() + emojiCount;
    }
}
