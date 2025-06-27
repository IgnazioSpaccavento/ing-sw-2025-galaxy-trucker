package org.example.View.TUI.AdventureCardViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Pirates adventure card.
 * <p>
 * This class provides methods to render the Pirates card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Pirates event, including cannon fire details and directions.
 */
public class PiratesTUIView extends AdventureCardTUIView {

    /**
     * Constructs a PiratesTUIView instance.
     */
    public PiratesTUIView() {}

    /**
     * Renders the Pirates card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type Pirates)
     * @return a formatted string representing the Pirates card for TUI display
     */
    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();

        
        sb.append(createCardHeader(card));

        
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("PIRATES"));

        
        sb.append(createEmptyLine());

        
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

        
        sb.append(createContentLine("  Cannon fires:"));
        int fireCount = 0;
        for (CannonFire fire : fireList) {
            if (fireCount >= 6) break;
            String fireInfo = getCannonFireInfo(fire);
            sb.append(createContentLine("    " + fireInfo));
            fireCount++;
        }

        
        int remainingLines = 15 - 1 - 1 - 1 - 1 - 1 - 1 - 1 - fireCount - 1; 
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }

        
        sb.append(createCardFooter());

        return sb.toString();
    }

    /**
     * Renders the Pirates card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Pirates card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();

        
        sb.append(createCardHeaderFromData(cardData));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("PIRATES"));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        Integer cannonStrength = cardData.getCannonStrength();
        Integer credit = cardData.getCredit();
        Integer lostDays = cardData.getLostDays();

        sb.append(createContentLine("  🔫 power needed : " + (cannonStrength != null ? cannonStrength : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Reward : " + (credit != null ? credit : "N/A")));
        sb.append(createEmptyLine());
        sb.append(createContentLine("  Lost days : " + (lostDays != null ? lostDays : "N/A")));
        sb.append(createEmptyLine());

        
        Map<String, Object> specificData = cardData.getCardSpecificData();
        int fireCount = 0;

        if (specificData != null && specificData.containsKey("fire")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> fireData = (List<Map<String, Object>>) specificData.get("fire");

            if (fireData != null && !fireData.isEmpty()) {
                sb.append(createContentLine("  Cannon fires:"));
                for (Map<String, Object> fire : fireData) {
                    if (fireCount >= 6) break; 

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

        
        if (fireCount == 0) {
            sb.append(createContentLine("  Cannon fires: N/A"));
            fireCount = 1;
        }

        
        int remainingLines = 15 - 1 - 2 - 1 - 2 - 1 - 1 - 1 - 1 - fireCount - 1; 
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }

        
        sb.append(createCardFooter());

        return sb.toString();
    }

    /**
     * Returns a string describing the cannon fire's size and direction.
     *
     * @param fire the CannonFire object
     * @return a string describing the cannon fire (e.g., "Big from FRONT")
     */
    private String getCannonFireInfo(CannonFire fire) {
        String size = fire.getDimension() == Dimension.BIG ? "Big" : "Small";
        String direction = getDirectionString(fire.getDirection());
        return size + " from " + direction;
    }

    /**
     * Returns a string representation of the cannon fire's direction.
     *
     * @param direction the Direction enum value
     * @return a string representing the direction (e.g., "FRONT")
     */
    private String getDirectionString(Direction direction) {
        switch (direction) {
            case FRONT: return "FRONT";
            case RIGHT: return "RIGHT";
            case BACK: return "BACK";
            case LEFT: return "LEFT";
            default: return "UNKNOWN";
        }
    }

    /**
     * Returns a string representation of the cannon fire's direction from a string value (DTO version).
     *
     * @param direction the direction as a string
     * @return a string representing the direction (e.g., "FRONT")
     */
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
