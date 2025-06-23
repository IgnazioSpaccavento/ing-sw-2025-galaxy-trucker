package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.StarDust;
import org.example.Network.DTO.AdventureCardData;

public class StardustTUIView extends AdventureCardTUIView {

    public StardustTUIView() {}

    public String renderCard(AdventureCard card) {
        StarDust stardust = (StarDust) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(stardust));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("STARDUST"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Descrizione dell'effetto
        sb.append(createEmptyLine());
        sb.append(createContentLine("  All players step back"));
        sb.append(createContentLine("  by their exposed"));
        sb.append(createContentLine("  connectors count"));
        
        // Righe vuote finali per raggiungere 15 righe totali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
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
        sb.append(createCenteredTitle("STARDUST"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Descrizione dell'effetto
        sb.append(createEmptyLine());
        sb.append(createContentLine("  All players step back"));
        sb.append(createContentLine("  by their exposed"));
        sb.append(createContentLine("  connectors count"));
        
        // Righe vuote finali per raggiungere 15 righe totali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
