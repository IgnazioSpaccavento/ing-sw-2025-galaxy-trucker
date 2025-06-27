package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

/**
 * Abstract base class for TUI views of adventure cards.
 * <p>
 * Provides utility methods for rendering adventure cards in a text-based user interface, including formatting headers, footers, content lines, and color emojis.
 * Subclasses must implement methods to render cards from both model and DTO data.
 */
public abstract class AdventureCardTUIView {

    /**
     * Renders the adventure card using the AdventureCard model.
     *
     * @param card the AdventureCard instance to render
     * @return a formatted string representing the adventure card for TUI display
     */
    public abstract String renderCard(AdventureCard card);
    
    /**
     * Renders the adventure card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the adventure card for TUI display
     */
    public abstract String renderCardData(AdventureCardData cardData);
    
    /**
     * Creates the header for the card using the AdventureCard model.
     *
     * @param card the AdventureCard instance
     * @return a formatted string representing the card header
     */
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
    
    /**
     * Creates the header for the card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData instance
     * @return a formatted string representing the card header
     */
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
    
    /**
     * Creates the footer for the card.
     *
     * @return a formatted string representing the card footer
     */
    protected String createCardFooter() {
        return "└────────────────────────────┘\n";
    }
    
    /**
     * Creates an empty line for the card layout.
     *
     * @return a formatted string representing an empty line
     */
    protected String createEmptyLine() {
        return "│                            │\n";
    }
    
    /**
     * Creates a centered title line with green color for the card.
     *
     * @param titleText the title to center and color
     * @return a formatted string representing the centered title line
     */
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
    
    /**
     * Creates a content line for the card, left-aligned.
     *
     * @param content the content string to display
     * @return a formatted string representing the content line
     */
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
    
    /**
     * Returns an emoji representing the specified color.
     *
     * @param color the Color to convert to an emoji
     * @return a string containing the emoji for the color
     */
    protected String getColorEmoji(Color color) {
        if (color.equals(Color.RED)) return "🟥";
        if (color.equals(Color.GREEN)) return "🟩";
        if (color.equals(Color.BLUE)) return "🟦";
        if (color.equals(Color.YELLOW)) return "🟨";
        return "⚪"; 
    }
    
    /**
     * Calculates the visual length of a string, accounting for ANSI codes and emojis.
     *
     * @param text the string to measure
     * @return the visual length of the string
     */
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
