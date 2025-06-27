package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Smugglers adventure card.
 * <p>
 * This class provides methods to render the Smugglers card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Smugglers event, including cargo rewards and losses.
 */
public class SmugglersTUIView extends AdventureCardTUIView {

    /**
     * Constructs a SmugglersTUIView instance.
     */
    public SmugglersTUIView() {}

    /**
     * Renders the Smugglers card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type Smugglers)
     * @return a formatted string representing the Smugglers card for TUI display
     */
    public String renderCard(AdventureCard card) {
        Smugglers smugglers = (Smugglers) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(smugglers));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("SMUGGLERS"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createContentLine("  🔫 Power needed : " + smugglers.getCannonStrength()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  📦 Lost cargo : " + smugglers.getLostCargo()));
        sb.append(createEmptyLine());
        
        
        sb.append(createContentLine("  Cargo rewards:"));
        String cargoLine = "    " + getCargoString(smugglers.getCargo());
        sb.append(createContentLine(cargoLine));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Smugglers card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Smugglers card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("SMUGGLERS"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        Integer cannonStrength = cardData.getIntProperty("cannonStrength");
        Integer lostCargo = cardData.getLostCargo();
        Integer lostDays = cardData.getLostDays();
        List<Color> cargo = cardData.getCargo();
        
        sb.append(createContentLine("  🔫 Power needed : " + (cannonStrength != null ? cannonStrength : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  📦 Lost cargo : " + (lostCargo != null ? lostCargo : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  ⏰ Lost days : " + (lostDays != null ? lostDays : "N/A")));
        sb.append(createEmptyLine());
        
        
        sb.append(createContentLine("  Cargo rewards:"));
        String cargoLine = "    " + getCargoStringFromList(cargo);
        sb.append(createContentLine(cargoLine));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    /**
     * Returns a string representation of the cargo list using color emojis.
     *
     * @param cargoList the list of cargo colors
     * @return a string of color emojis representing the cargo, or "None" if empty
     */
    private String getCargoString(List<Color> cargoList) {
        if (cargoList == null || cargoList.isEmpty()) {
            return "None";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cargoList.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(getColorEmoji(cargoList.get(i)));
        }
        return sb.toString();
    }

    /**
     * Returns a string representation of the cargo list using color emojis (DTO version).
     *
     * @param cargoList the list of cargo colors
     * @return a string of color emojis representing the cargo, or "None" if empty
     */
    private String getCargoStringFromList(List<Color> cargoList) {
        if (cargoList == null || cargoList.isEmpty()) {
            return "None";
        }
        
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cargoList.size(); i++) {
            if (i > 0) sb.append(" ");
            sb.append(getColorEmoji(cargoList.get(i)));
        }
        return sb.toString();
    }
}
