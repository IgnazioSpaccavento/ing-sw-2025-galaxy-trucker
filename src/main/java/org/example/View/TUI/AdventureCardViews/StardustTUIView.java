package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.StarDust;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Stardust adventure card.
 * <p>
 * This class provides methods to render the Stardust card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Stardust event.
 */
public class StardustTUIView extends AdventureCardTUIView {

    /**
     * Constructs a StardustTUIView instance.
     */
    public StardustTUIView() {}

    /**
     * Renders the Stardust card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type StarDust)
     * @return a formatted string representing the Stardust card for TUI display
     */
    public String renderCard(AdventureCard card) {
        StarDust stardust = (StarDust) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(stardust));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("STARDUST"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createEmptyLine());
        sb.append(createContentLine("  All players step back"));
        sb.append(createContentLine("  by their exposed"));
        sb.append(createContentLine("  connectors count"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Stardust card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Stardust card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("STARDUST"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createEmptyLine());
        sb.append(createContentLine("  All players step back"));
        sb.append(createContentLine("  by their exposed"));
        sb.append(createContentLine("  connectors count"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
