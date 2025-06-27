package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Epidemic;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Epidemic adventure card.
 * <p>
 * This class provides methods to render the Epidemic card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Epidemic event.
 */
public class EpidemicTUIView extends AdventureCardTUIView {

    /**
     * Constructs an EpidemicTUIView instance.
     */
    public EpidemicTUIView() {}

    /**
     * Renders the Epidemic card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type Epidemic)
     * @return a formatted string representing the Epidemic card for TUI display
     */
    public String renderCard(AdventureCard card) {
        Epidemic epidemic = (Epidemic) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(epidemic));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("EPIDEMIC"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredInfoText("The adjacent cabines"));
        sb.append(createCenteredInfoText("will be infected!"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Epidemic card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Epidemic card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("EPIDEMIC"));
        
        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredInfoText("The adjacent cabines"));
        sb.append(createCenteredInfoText("will be infected!"));
        
        
        sb.append(createEmptyLine());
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
