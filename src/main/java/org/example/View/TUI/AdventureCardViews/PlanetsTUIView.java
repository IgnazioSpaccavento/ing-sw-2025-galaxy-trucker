package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Network.DTO.AdventureCardData;

public class PlanetsTUIView extends AdventureCardTUIView {

    public PlanetsTUIView() {}

    public String renderCard(AdventureCard card) {
        Planets planets = (Planets) card;
        StringBuilder sb = new StringBuilder();

        
        sb.append(createCardHeader(planets));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("PLANETS"));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        for (int i = 0; i < planets.getCargoPlanet().size(); i++) {
            Map<Color, Integer> planetCargo = planets.getCargoPlanet().get(i);

            sb.append(createContentLine("  Planet " + (i + 1) + " :"));

            
            StringBuilder cargoLine = new StringBuilder("    ");
            for (Color color : planetCargo.keySet()) {
                int quantity = planetCargo.get(color);
                if (quantity > 0) {
                    String emoji = getColorEmoji(color);
                    cargoLine.append(emoji).append(":").append(quantity).append(" ");
                }
            }

            sb.append(createContentLine(cargoLine.toString()));

            
            if (i < planets.getCargoPlanet().size() - 1) {
                sb.append(createEmptyLine());
            }
        }

        
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + planets.getLostDays() + " days"));

        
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

        
        sb.append(createCenteredTitle("PLANETS"));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        Integer lostDays = cardData.getLostDays();
        Integer numPlanets = cardData.getIntProperty("numPlanets");
        java.util.List<java.util.Map<Color, Integer>> cargoPlanet = cardData.getCargoPlanet();

        
        if (cargoPlanet != null && !cargoPlanet.isEmpty()) {
            for (int i = 0; i < cargoPlanet.size(); i++) {
                java.util.Map<Color, Integer> planetCargo = cargoPlanet.get(i);

                sb.append(createContentLine("  Planet " + (i + 1) + " :"));

                
                StringBuilder cargoLine = new StringBuilder("    ");
                for (Color color : planetCargo.keySet()) {
                    int quantity = planetCargo.get(color);
                    if (quantity > 0) {
                        String emoji = getColorEmoji(color);
                        cargoLine.append(emoji).append(":").append(quantity).append(" ");
                    }
                }

                sb.append(createContentLine(cargoLine.toString()));

                
                if (i < cargoPlanet.size() - 1) {
                    sb.append(createEmptyLine());
                }
            }
        } else if (numPlanets != null) {
            
            sb.append(createContentLine("  Number of planets: " + numPlanets));
            sb.append(createEmptyLine());
        } else {
            sb.append(createContentLine("  Planet data not available"));
            sb.append(createEmptyLine());
        }

        
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + (lostDays != null ? lostDays + " days" : "N/A")));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCardFooter());

        return sb.toString();
    }
}
