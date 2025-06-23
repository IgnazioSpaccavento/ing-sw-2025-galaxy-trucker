package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;

public class MeteorSwarmTUIView extends AdventureCardTUIView {

    public MeteorSwarmTUIView() {}

    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(card));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("METEOR SWARM"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Lista meteore - usa valori di default per il preview
        java.util.List<Meteor> meteorList = new java.util.ArrayList<>();
        
        // Se è una vera MeteorSwarm, usa i valori reali
        MeteorSwarm meteorSwarm = (MeteorSwarm) card;
        meteorList = new java.util.ArrayList<>(meteorSwarm.getMeteorList());
        
        int meteorCount = 0;
        if (!meteorList.isEmpty()) {
            for (Meteor meteor : meteorList) {
                if (meteorCount >= 6) break; // Massimo 6 meteore per non superare le 15 righe
                
                String meteorInfo = getMeteorInfo(meteor);
                sb.append(createContentLine("  " + meteorInfo));
                meteorCount++;
            }
        } else {
            // Fallback per il preview mode
            sb.append(createContentLine("  Big from FRONT"));
            sb.append(createContentLine("  Small from RIGHT"));
            sb.append(createContentLine("  (Preview Mode)"));
            meteorCount = 3;
        }
        
        // Aggiungi righe vuote per raggiungere 15 righe totali
        int remainingLines = 15 - 1 - 2 - 1 - 2 - meteorCount - 1; // header + vuote + titolo + vuote + meteore + footer
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }
        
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
        sb.append(createCenteredTitle("METEOR SWARM"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Usa i dati dal DTO
        Integer numBigMeteor = cardData.getNumBigMeteor();
        Integer numSmallMeteor = cardData.getNumSmallMeteor();
        
        int meteorCount = 0;
        
        // Mostra le informazioni sui meteori
        if (numBigMeteor != null && numBigMeteor > 0) {
            sb.append(createContentLine("  Big meteors: " + numBigMeteor));
            meteorCount++;
        }
        
        if (numSmallMeteor != null && numSmallMeteor > 0) {
            sb.append(createContentLine("  Small meteors: " + numSmallMeteor));
            meteorCount++;
        }
        
        if (meteorCount == 0) {
            sb.append(createContentLine("  Meteor data not available"));
            meteorCount = 1;
        }
        
        // Aggiungi righe vuote per raggiungere 15 righe totali
        int remainingLines = 15 - 1 - 2 - 1 - 2 - meteorCount - 1; // header + vuote + titolo + vuote + meteore + footer
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    private String getMeteorInfo(Meteor meteor) {
        String size = meteor.getDimension() == Dimension.BIG ? "Big" : "Small";
        String direction = getDirectionString(meteor.getDirection());
        return size + " from " + direction;
    }
    
    private String getDirectionString(Direction direction) {
        switch (direction) {
            case FRONT: return "FRONT";
            case RIGHT: return "RIGHT";
            case BACK: return "BACK";
            case LEFT: return "LEFT";
            default: return "UNKNOWN";
        }
    }
}
