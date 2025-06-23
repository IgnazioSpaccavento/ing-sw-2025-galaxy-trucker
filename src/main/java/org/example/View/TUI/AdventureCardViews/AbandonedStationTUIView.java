package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.Network.DTO.AdventureCardData;

public class AbandonedStationTUIView extends AdventureCardTUIView {

    public AbandonedStationTUIView() {}

    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(card));
        
        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("ABANDONED STATION"));
        
        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Contenuto della carta - usa valori di default per il preview
        int neededAstros = 2; // default per preview
        int lostDays = 1; // default per preview
        java.util.List<Color> cargoList = new java.util.ArrayList<>(); // default per preview
        
        AbandonedStation abandonedStation = (AbandonedStation) card;
        neededAstros = abandonedStation.getNeededAstros();
        lostDays = abandonedStation.getLostDays();
        cargoList = abandonedStation.getCargoList();
        
        sb.append(createContentLine("  Astronauts needed : " + neededAstros));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost Days : " + lostDays + " days"));
        sb.append(createEmptyLine());
        
        // Reward (cargo disponibili con conteggio)
        sb.append(createContentLine("  Reward :"));
        
        // Conto le occorrenze di ogni colore
        java.util.Map<Color, Integer> colorCounts = new java.util.HashMap<>();
        for (Color color : cargoList) {
            colorCounts.put(color, colorCounts.getOrDefault(color, 0) + 1);
        }
        
        // Mostro i cargo con le loro quantità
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
        
        // Righe vuote finali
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
        sb.append(createCenteredTitle("ABANDONED STATION"));
        
        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Contenuto della carta usando i dati dal DTO
        Integer neededAstros = cardData.getNeededAstros();
        Integer lostDays = cardData.getLostDays();
        java.util.List<Color> cargoList = cardData.getCargos();
        
        sb.append(createContentLine("  Astronauts needed : " + (neededAstros != null ? neededAstros : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost Days : " + (lostDays != null ? lostDays + " days" : "N/A")));
        sb.append(createEmptyLine());
        
        // Reward (cargo disponibili con conteggio)
        sb.append(createContentLine("  Reward :"));
        
        if (cargoList != null && !cargoList.isEmpty()) {
            // Conto le occorrenze di ogni colore
            java.util.Map<Color, Integer> colorCounts = new java.util.HashMap<>();
            for (Color color : cargoList) {
                colorCounts.put(color, colorCounts.getOrDefault(color, 0) + 1);
            }
            
            // Mostro i cargo con le loro quantità
            StringBuilder cargoLine = new StringBuilder("    ");
            for (java.util.Map.Entry<Color, Integer> entry : colorCounts.entrySet()) {
                cargoLine.append(getColorEmoji(entry.getKey()))
                        .append(":").append(entry.getValue()).append(" ");
            }
            sb.append(createContentLine(cargoLine.toString()));
        } else {
            sb.append(createContentLine("    No cargo"));
        }
        
        // Righe vuote finali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
