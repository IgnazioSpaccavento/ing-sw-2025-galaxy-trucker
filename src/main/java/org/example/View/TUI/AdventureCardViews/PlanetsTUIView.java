package org.example.View.TUI.AdventureCardViews;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Planets;
import org.example.Network.DTO.AdventureCardData;

public class PlanetsTUIView extends AdventureCardTUIView {

    public PlanetsTUIView() {}

    public String renderCard(AdventureCard card) {
        Planets planets = (Planets) card;
        StringBuilder sb = new StringBuilder();

        // Header con livello
        sb.append(createCardHeader(planets));

        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Titolo centrato
        sb.append(createCenteredTitle("PLANETS"));

        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Cargo disponibili per ogni pianeta
        for (int i = 0; i < planets.getCargoPlanet().size(); i++) {
            Map<Color, Integer> planetCargo = planets.getCargoPlanet().get(i);

            sb.append(createContentLine("  Planet " + (i + 1) + " :"));

            // Riga con i cargo colorati
            StringBuilder cargoLine = new StringBuilder("    ");
            for (Color color : planetCargo.keySet()) {
                int quantity = planetCargo.get(color);
                if (quantity > 0) {
                    String emoji = getColorEmoji(color);
                    cargoLine.append(emoji).append(":").append(quantity).append(" ");
                }
            }

            sb.append(createContentLine(cargoLine.toString()));

            // Riga vuota tra i pianeti (tranne dopo l'ultimo)
            if (i < planets.getCargoPlanet().size() - 1) {
                sb.append(createEmptyLine());
            }
        }

        // Lost days
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + planets.getLostDays() + " days"));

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
        sb.append(createCenteredTitle("PLANETS"));

        // Righe vuote e separatrice
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Usa i dati dal DTO
        Integer lostDays = cardData.getLostDays();
        Integer numPlanets = cardData.getIntProperty("numPlanets");
        java.util.List<java.util.Map<Color, Integer>> cargoPlanet = cardData.getCargoPlanet();

        // Informazioni sui pianeti
        if (cargoPlanet != null && !cargoPlanet.isEmpty()) {
            for (int i = 0; i < cargoPlanet.size(); i++) {
                java.util.Map<Color, Integer> planetCargo = cargoPlanet.get(i);

                sb.append(createContentLine("  Planet " + (i + 1) + " :"));

                // Riga con i cargo colorati
                StringBuilder cargoLine = new StringBuilder("    ");
                for (Color color : planetCargo.keySet()) {
                    int quantity = planetCargo.get(color);
                    if (quantity > 0) {
                        String emoji = getColorEmoji(color);
                        cargoLine.append(emoji).append(":").append(quantity).append(" ");
                    }
                }

                sb.append(createContentLine(cargoLine.toString()));

                // Riga vuota tra i pianeti (tranne dopo l'ultimo)
                if (i < cargoPlanet.size() - 1) {
                    sb.append(createEmptyLine());
                }
            }
        } else if (numPlanets != null) {
            // Mostra informazioni di base se non abbiamo i dettagli completi
            sb.append(createContentLine("  Number of planets: " + numPlanets));
            sb.append(createEmptyLine());
        } else {
            sb.append(createContentLine("  Planet data not available"));
            sb.append(createEmptyLine());
        }

        // Lost days
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + (lostDays != null ? lostDays + " days" : "N/A")));

        // Righe vuote finali
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Footer
        sb.append(createCardFooter());

        return sb.toString();
    }
}
