package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

public class AbandonedStationTUIView extends AdventureCardTUIView {

    public AbandonedStationTUIView() {}

    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();
        
    
        sb.append(createCardHeader(card));
        
    
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
    
        sb.append(createCenteredTitle("ABANDONED STATION"));
        
    
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
    
        int neededAstros = 2;
        int lostDays = 1;
        java.util.List<Color> cargoList = new java.util.ArrayList<>();
        
        AbandonedStation abandonedStation = (AbandonedStation) card;
        neededAstros = abandonedStation.getNeededAstros();
        lostDays = abandonedStation.getLostDays();
        cargoList = abandonedStation.getCargoList();
        
        sb.append(createContentLine("  Astronauts needed : " + neededAstros));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost Days : " + lostDays + " days"));
        sb.append(createEmptyLine());
        
    
        sb.append(createContentLine("  Reward :"));
        
    
        java.util.Map<Color, Integer> colorCounts = new java.util.HashMap<>();
        for (Color color : cargoList) {
            colorCounts.put(color, colorCounts.getOrDefault(color, 0) + 1);
        }
        
    
        if (colorCounts.isEmpty()) {
            sb.append(createContentLine("    No cargo"));
        } else {
            StringBuilder cargoLine = new StringBuilder("    ");
            for (java.util.Map.Entry<Color, Integer> entry : colorCounts.entrySet()) {
                cargoLine.append(getColorEmoji(entry.getKey()))
                        .append(":").append(entry.getValue()).append(" ");
            }
            sb.append(createContentLine(cargoLine.toString()));
        }
        
    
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
        
    
        sb.append(createCenteredTitle("ABANDONED STATION"));
        
    
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
    
        Integer neededAstros = cardData.getNeededAstros();
        Integer lostDays = cardData.getLostDays();
        java.util.List<Color> cargoList = cardData.getCargos();
        
        sb.append(createContentLine("  Astronauts needed : " + (neededAstros != null ? neededAstros : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost Days : " + (lostDays != null ? lostDays + " days" : "N/A")));
        sb.append(createEmptyLine());
        
    
        sb.append(createContentLine("  Reward :"));
        
        if (cargoList != null && !cargoList.isEmpty()) {
        
            java.util.Map<Color, Integer> colorCounts = new java.util.HashMap<>();
            for (Color color : cargoList) {
                colorCounts.put(color, colorCounts.getOrDefault(color, 0) + 1);
            }
            
        
            StringBuilder cargoLine = new StringBuilder("    ");
            for (java.util.Map.Entry<Color, Integer> entry : colorCounts.entrySet()) {
                cargoLine.append(getColorEmoji(entry.getKey()))
                        .append(":").append(entry.getValue()).append(" ");
            }
            sb.append(createContentLine(cargoLine.toString()));
        } else {
            sb.append(createContentLine("    No cargo"));
        }
        
    
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
    
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
