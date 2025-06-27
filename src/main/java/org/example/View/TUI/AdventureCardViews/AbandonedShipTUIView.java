package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Abandoned Ship adventure card.
 * <p>
 * This class provides methods to render the Abandoned Ship card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Abandoned Ship event.
 */
public class AbandonedShipTUIView extends AdventureCardTUIView {

    /**
     * Constructs an AbandonedShipTUIView instance.
     */
    public AbandonedShipTUIView() {}

    /**
     * Renders the Abandoned Ship card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type AbandonedShip)
     * @return a formatted string representing the Abandoned Ship card for TUI display
     */
    public String renderCard(AdventureCard card) {
        AbandonedShip abandonedShip = (AbandonedShip) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(abandonedShip));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("ABANDONED SHIP"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createContentLine("  Astronauts needed : " + abandonedShip.getNumNeededAstronaut()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + abandonedShip.getReward()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + abandonedShip.getLostDays() + " days"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Abandoned Ship card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Abandoned Ship card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("ABANDONED SHIP"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        Integer numNeededAstronaut = cardData.getNumNeededAstronaut();
        Integer reward = cardData.getReward();
        Integer lostDays = cardData.getLostDays();
        
        sb.append(createContentLine("  Astronauts needed : " + (numNeededAstronaut != null ? numNeededAstronaut : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + (reward != null ? reward : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + (lostDays != null ? lostDays + " days" : "N/A")));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
