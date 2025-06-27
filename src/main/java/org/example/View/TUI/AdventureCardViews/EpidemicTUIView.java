package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Epidemic;
import org.example.Network.DTO.AdventureCardData;

public class EpidemicTUIView extends AdventureCardTUIView {

    public EpidemicTUIView() {}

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
