package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;

public class SmugglersTUIView extends AdventureCardTUIView {

    public SmugglersTUIView() {}

    public String renderCard(AdventureCard card) {
        Smugglers smugglers = (Smugglers) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(smugglers));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("SMUGGLERS"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Parametri della carta
        sb.append(createContentLine("  🔫 Power needed : " + smugglers.getCannonStrength()));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  📦 Lost cargo : " + smugglers.getLostCargo()));
        sb.append(createEmptyLine());
        
        // Cargo rewards
        sb.append(createContentLine("  Cargo rewards:"));
        String cargoLine = "    " + getCargoString(smugglers.getCargo());
        sb.append(createContentLine(cargoLine));
        
        // Righe vuote finali per raggiungere 15 righe totali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    private String getCargoString(java.util.List<Color> cargoList) {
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
