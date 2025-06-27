package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.OpenSpace;
import org.example.Network.DTO.AdventureCardData;

public class OpenSpaceTUIView extends AdventureCardTUIView {

    public OpenSpaceTUIView() {}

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