package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;

public class AbandonedShipTUIView extends AdventureCardTUIView {

    public AbandonedShipTUIView() {}

    public String renderCard(AdventureCard card) {
        AbandonedShip abandonedShip = (AbandonedShip) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(abandonedShip));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("ABANDONED SHIP"));
        
        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Contenuto della carta
        sb.append(createContentLine("  Astronauts needed : " + abandonedShip.getNumNeededAstronaut()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + abandonedShip.getReward()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + abandonedShip.getLostDays() + " days"));
        
        // Righe vuote finali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
