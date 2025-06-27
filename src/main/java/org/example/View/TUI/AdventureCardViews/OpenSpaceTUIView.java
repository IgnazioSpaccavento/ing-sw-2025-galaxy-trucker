package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.OpenSpace;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Open Space adventure card.
 * <p>
 * This class provides methods to render the Open Space card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Open Space event.
 */
public class OpenSpaceTUIView extends AdventureCardTUIView {

    /**
     * Constructs an OpenSpaceTUIView instance.
     */
    public OpenSpaceTUIView() {}

    /**
     * Renders the Open Space card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type OpenSpace)
     * @return a formatted string representing the Open Space card for TUI display
     */
    public String renderCard(AdventureCard card) {
        OpenSpace openSpace = (OpenSpace) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(openSpace));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("OPEN SPACE"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredInfoText("Based on firepower"));
        sb.append(createCenteredInfoText("you advance forward!"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Open Space card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Open Space card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("OPEN SPACE"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredInfoText("Based on firepower"));
        sb.append(createCenteredInfoText("you advance forward!"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    /**
     * Creates a centered information text line for the card.
     *
     * @param text the information text to center
     * @return a formatted string representing the centered information line
     */
    private String createCenteredInfoText(String text) {
        StringBuilder sb = new StringBuilder();
        
        int textPadding = (28 - text.length()) / 2;
        int remainingPadding = 28 - text.length() - textPadding;
        
        sb.append("│");
        for (int i = 0; i < textPadding; i++) {
            sb.append(" ");
        }
        sb.append(text);
        for (int i = 0; i < remainingPadding; i++) {
            sb.append(" ");
        }
        sb.append("│\n");
        
        return sb.toString();
    }
} 