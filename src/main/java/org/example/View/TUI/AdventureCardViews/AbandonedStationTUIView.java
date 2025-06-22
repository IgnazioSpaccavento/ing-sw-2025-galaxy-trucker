package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;

import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;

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
        
        // Mostro solo i colori presenti con il loro conteggio
        if (!colorCounts.isEmpty()) {
            StringBuilder cargoDetails = new StringBuilder("    ");
            boolean first = true;
            for (java.util.Map.Entry<Color, Integer> entry : colorCounts.entrySet()) {
                if (!first) {
                    cargoDetails.append(" ");
                }
                String emoji = getColorEmoji(entry.getKey());
                cargoDetails.append(emoji).append(":").append(entry.getValue());
                first = false;
            }
            sb.append(createContentLine(cargoDetails.toString()));
        } else {
            // Se non ci sono cargo, mostro una riga con indicazione di preview
            sb.append(createContentLine("    (Preview Mode)"));
        }
        
        // Righe vuote finali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
}
