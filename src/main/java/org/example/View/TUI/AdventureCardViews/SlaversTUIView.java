package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Slavers;
import org.example.Network.DTO.AdventureCardData;

public class SlaversTUIView extends AdventureCardTUIView {

    public SlaversTUIView() {}

    public String renderCard(AdventureCard card) {
        Slavers slavers = (Slavers) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(slavers));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("SLAVERS"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Parametri della carta
        sb.append(createContentLine("  🔫 Power needed : " + slavers.getCannonStrength()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  👨‍🚀 Lost astronauts : " + slavers.getNumLostAstronauts()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  ⏰ Lost days : " + slavers.getLostDays()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + slavers.getCredit()));
        
        // Righe vuote finali per raggiungere 15 righe totali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeaderFromData(cardData));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("SLAVERS"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Parametri della carta usando i dati dal DTO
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
        
        // Righe vuote finali per raggiungere 15 righe totali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
