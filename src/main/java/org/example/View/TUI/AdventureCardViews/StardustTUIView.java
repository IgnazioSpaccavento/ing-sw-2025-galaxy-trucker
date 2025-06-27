package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.StarDust;
import org.example.Network.DTO.AdventureCardData;

public class StardustTUIView extends AdventureCardTUIView {

    public StardustTUIView() {}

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
