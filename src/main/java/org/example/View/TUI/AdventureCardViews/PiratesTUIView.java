package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PiratesTUIView extends AdventureCardTUIView {

    public PiratesTUIView() {}

    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();

        // Header con livello
        sb.append(createCardHeader(card));

        // Righe vuote
        sb.append(createEmptyLine());

        // Titolo centrato
        sb.append(createCenteredTitle("PIRATES"));

        // Righe vuote
        sb.append(createEmptyLine());

        // Parametri della carta - usa valori di default per il preview
        int cannonStrength = 2;
        int credit = 5;
        List<CannonFire> fireList = new ArrayList<>();

        Pirates pirates = (Pirates) card;
        cannonStrength = pirates.getCannonStrength();
        credit = pirates.getCredit();
        fireList = pirates.getFire();

        sb.append(createContentLine("  🔫 power needed : " + cannonStrength));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + credit));
        sb.append(createEmptyLine());

        // Cannonate
        sb.append(createContentLine("  Cannon fires:"));
        int fireCount = 0;
        for (CannonFire fire : fireList) {
            if (fireCount >= 6) break;
            String fireInfo = getCannonFireInfo(fire);
            sb.append(createContentLine("    " + fireInfo));
            fireCount++;
        }

        // Aggiungi righe vuote per raggiungere 15 righe totali
        int remainingLines = 15 - 1 - 1 - 1 - 1 - 1 - 1 - 1 - fireCount - 1; // header + vuote + titolo + vuote + contenuto + footer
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
        sb.append(createCenteredTitle("PIRATES"));

        // Righe vuote
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        // Parametri della carta usando i dati dal DTO
        Integer cannonStrength = cardData.getCannonStrength();
        Integer credit = cardData.getCredit();
        Integer lostDays = cardData.getLostDays();

        sb.append(createContentLine("  🔫 power needed : " + (cannonStrength != null ? cannonStrength : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + (credit != null ? credit : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + (lostDays != null ? lostDays : "N/A")));
        sb.append(createEmptyLine());

        // Cannonate - usa i dati specifici della carta
        Map<String, Object> specificData = cardData.getCardSpecificData();
        int fireCount = 0;

        if (specificData != null && specificData.containsKey("fire")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fireData = (List<Map<String, Object>>) specificData.get("fire");

            if (fireData != null && !fireData.isEmpty()) {
                sb.append(createContentLine("  Cannon fires:"));
                for (Map<String, Object> fire : fireData) {
                    if (fireCount >= 6) break; // Massimo 6 cannonate per non superare le 15 righe

                    String dimension = (String) fire.get("dimension");
                    String direction = (String) fire.get("direction");

                    String size = "BIG".equals(dimension) ? "Big" : "Small";
                    String dir = getDirectionStringFromData(direction);

                    String fireInfo = size + " from " + dir;
                    sb.append(createContentLine("    " + fireInfo));
                    fireCount++;
                }
            }
        }

        // Fallback se non ci sono dati specifici
        if (fireCount == 0) {
            sb.append(createContentLine("  Cannon fires: N/A"));
            fireCount = 1;
        }

        // Aggiungi righe vuote per raggiungere 15 righe totali
        int remainingLines = 15 - 1 - 2 - 1 - 2 - 1 - 1 - 1 - 1 - fireCount - 1; // header + vuote + titolo + vuote + contenuto + footer
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }

        // Footer
        sb.append(createCardFooter());

        return sb.toString();
    }

    private String getCannonFireInfo(CannonFire fire) {
        String size = fire.getDimension() == Dimension.BIG ? "Big" : "Small";
        String direction = getDirectionString(fire.getDirection());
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
