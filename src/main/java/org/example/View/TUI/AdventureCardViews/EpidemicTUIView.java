package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Epidemic;
import org.example.Network.DTO.AdventureCardData;

public class EpidemicTUIView extends AdventureCardTUIView {

    public EpidemicTUIView() {}

    public String renderCard(AdventureCard card) {
        Epidemic epidemic = (Epidemic) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(epidemic));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Titolo centrato
        sb.append(createCenteredTitle("EPIDEMIC"));
        
        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Testo informativo centrato
        sb.append(createCenteredInfoText("The adjacent cabines"));
        sb.append(createCenteredInfoText("will be infected!"));
        
        // Righe vuote finali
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
        sb.append(createEmptyLine());

        // Titolo centrato
        sb.append(createCenteredTitle("EPIDEMIC"));
        
        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Testo informativo centrato
        sb.append(createCenteredInfoText("The adjacent cabines"));
        sb.append(createCenteredInfoText("will be infected!"));
        
        // Righe vuote finali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    // Metodo helper per creare testo informativo centrato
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
