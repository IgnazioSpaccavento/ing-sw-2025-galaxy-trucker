package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Slavers;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Slavers adventure card.
 * <p>
 * This class provides methods to render the Slavers card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Slavers event.
 */
public class SlaversTUIView extends AdventureCardTUIView {

    /**
     * Constructs a SlaversTUIView instance.
     */
    public SlaversTUIView() {}

    /**
     * Renders the Slavers card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type Slavers)
     * @return a formatted string representing the Slavers card for TUI display
     */
    public String renderCard(AdventureCard card) {
        Slavers slavers = (Slavers) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(slavers));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("SLAVERS"));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createContentLine("  🔫 Power needed : " + slavers.getCannonStrength()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  👨‍🚀 Lost astronauts : " + slavers.getNumLostAstronauts()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  ⏰ Lost days : " + slavers.getLostDays()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + slavers.getCredit()));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Slavers card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Slavers card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("SLAVERS"));
        
        
        sb.append(createEmptyLine());
        
        
        Integer cannonStrength = cardData.getIntProperty("cannonStrength");
        Integer numLostAstronauts = cardData.getNumLostAstronauts();
        Integer lostDays = cardData.getLostDays();
        Integer credit = cardData.getCredit();
        
        sb.append(createContentLine("  🔫 Power needed : " + (cannonStrength != null ? cannonStrength : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  👨‍🚀 Lost astronauts : " + (numLostAstronauts != null ? numLostAstronauts : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  ⏰ Lost days : " + (lostDays != null ? lostDays : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + (credit != null ? credit : "N/A")));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
