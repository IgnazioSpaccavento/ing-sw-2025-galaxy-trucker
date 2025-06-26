package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;

import java.util.List;
import java.util.Map;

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

        // Usa i dati specifici della carta per mostrare le meteore con direzioni
        Map<String, Object> specificData = cardData.getCardSpecificData();
        int meteorCount = 0;

        if (specificData != null && specificData.containsKey("meteors")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> meteorData = (List<Map<String, Object>>) specificData.get("meteors");

            if (meteorData != null && !meteorData.isEmpty()) {
                for (Map<String, Object> meteor : meteorData) {
                    if (meteorCount >= 6) break; // Massimo 6 meteore per non superare le 15 righe

                    String dimension = (String) meteor.get("dimension");
                    String direction = (String) meteor.get("direction");

                    String size = "BIG".equals(dimension) ? "Big" : "Small";
                    String dir = getDirectionStringFromData(direction);

                    String meteorInfo = size + " from " + dir;
                    sb.append(createContentLine("  " + meteorInfo));
                    meteorCount++;
                }
            }
        }

        // Fallback se non ci sono dati specifici
        if (meteorCount == 0) {
            Integer numBigMeteor = cardData.getNumBigMeteor();
            Integer numSmallMeteor = cardData.getNumSmallMeteor();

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

    private String getDirectionStringFromData(String direction) {
        return switch (direction) {
            case "FRONT" -> "FRONT";
            case "RIGHT" -> "RIGHT";
            case "BACK" -> "BACK";
            case "LEFT" -> "LEFT";
            default -> "UNKNOWN";
        };
    }
}
