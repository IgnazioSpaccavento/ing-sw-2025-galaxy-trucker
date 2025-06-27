package org.example.View.TUI.AdventureCardViews;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Meteor Swarm adventure card.
 * <p>
 * This class provides methods to render the Meteor Swarm card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Meteor Swarm event, including meteor details and directions.
 */
public class MeteorSwarmTUIView extends AdventureCardTUIView {

    /**
     * Constructs a MeteorSwarmTUIView instance.
     */
    public MeteorSwarmTUIView() {}

    /**
     * Renders the Meteor Swarm card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type MeteorSwarm)
     * @return a formatted string representing the Meteor Swarm card for TUI display
     */
    public String renderCard(AdventureCard card) {
        StringBuilder sb = new StringBuilder();

        
        sb.append(createCardHeader(card));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("METEOR SWARM"));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        List<Meteor> meteorList = new ArrayList<>();

        
        MeteorSwarm meteorSwarm = (MeteorSwarm) card;
        meteorList = new ArrayList<>(meteorSwarm.getMeteorList());

        int meteorCount = 0;
        if (!meteorList.isEmpty()) {
            for (Meteor meteor : meteorList) {
                if (meteorCount >= 6) break; 

                String meteorInfo = getMeteorInfo(meteor);
                sb.append(createContentLine("  " + meteorInfo));
                meteorCount++;
            }
        } else {
            
            sb.append(createContentLine("  Big from FRONT"));
            sb.append(createContentLine("  Small from RIGHT"));
            sb.append(createContentLine("  (Preview Mode)"));
            meteorCount = 3;
        }

        
        int remainingLines = 15 - 1 - 2 - 1 - 2 - meteorCount - 1; 
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }

        
        sb.append(createCardFooter());

        return sb.toString();
    }

    /**
     * Renders the Meteor Swarm card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Meteor Swarm card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();

        
        sb.append(createCardHeaderFromData(cardData));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        sb.append(createCenteredTitle("METEOR SWARM"));

        
        sb.append(createEmptyLine());
        sb.append(createEmptyLine());

        
        Map<String, Object> specificData = cardData.getCardSpecificData();
        int meteorCount = 0;

        if (specificData != null && specificData.containsKey("meteors")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> meteorData = (List<Map<String, Object>>) specificData.get("meteors");

            if (meteorData != null && !meteorData.isEmpty()) {
                for (Map<String, Object> meteor : meteorData) {
                    if (meteorCount >= 6) break; 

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

        
        int remainingLines = 15 - 1 - 2 - 1 - 2 - meteorCount - 1; 
        for (int i = 0; i < remainingLines; i++) {
            sb.append(createEmptyLine());
        }

        
        sb.append(createCardFooter());

        return sb.toString();
    }

    /**
     * Returns a string describing the meteor's size and direction.
     *
     * @param meteor the Meteor object
     * @return a string describing the meteor (e.g., "Big from FRONT")
     */
    private String getMeteorInfo(Meteor meteor) {
        String size = meteor.getDimension() == Dimension.BIG ? "Big" : "Small";
        String direction = getDirectionString(meteor.getDirection());
        return size + " from " + direction;
    }

    /**
     * Returns a string representation of the meteor's direction.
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
     * Returns a string representation of the meteor's direction from a string value (DTO version).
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
