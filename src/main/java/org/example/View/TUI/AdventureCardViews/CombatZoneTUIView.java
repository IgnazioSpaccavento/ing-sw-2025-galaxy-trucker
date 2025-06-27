package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Network.DTO.AdventureCardData;

/**
 * TUI view for rendering the Combat Zone adventure card.
 * <p>
 * This class provides methods to render the Combat Zone card in a text-based user interface, both from the model and from DTO data.
 * It extends {@link AdventureCardTUIView} and customizes the display for the Combat Zone event, including zone effects and causes.
 */
public class CombatZoneTUIView extends AdventureCardTUIView {

    /**
     * Constructs a CombatZoneTUIView instance.
     */
    public CombatZoneTUIView() {}

    /**
     * Renders the Combat Zone card using the AdventureCard model.
     *
     * @param card the AdventureCard instance (should be of type CombatZone)
     * @return a formatted string representing the Combat Zone card for TUI display
     */
    public String renderCard(AdventureCard card) {
        CombatZone combatZone = (CombatZone) card;
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeader(combatZone));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("COMBAT ZONE"));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createContentLine("  Zone 1:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneOne().getCause()) + " " + 
                                   combatZone.getZoneOne().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneOne().getEffect()) + " " +
                                   combatZone.getZoneOne().getEffect().toString().substring(0, 3)));
        if (combatZone.getZoneOne().getEffetctParameter() > 0) {
            sb.append(createContentLine("    Days: " + combatZone.getZoneOne().getEffetctParameter()));
        }
        
        
        sb.append(createContentLine("  " + "─".repeat(26)));
        
        
        sb.append(createContentLine("  Zone 2:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneTwo().getCause()) + " " + 
                                   combatZone.getZoneTwo().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneTwo().getEffect()) + " " +
                                   combatZone.getZoneTwo().getEffect().toString().substring(0, 3)));
        if (combatZone.getZoneTwo().getEffetctParameter() > 0) {
            sb.append(createContentLine("    Days: " + combatZone.getZoneTwo().getEffetctParameter()));
        }
        
        
        sb.append(createContentLine("  " + "─".repeat(26)));
        
        
        sb.append(createContentLine("  Zone 3:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneThree().getCause()) + " " + 
                                   combatZone.getZoneThree().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneThree().getEffect()) + " " +
                                   combatZone.getZoneThree().getEffect().toString().substring(0, 3)));
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }

    /**
     * Renders the Combat Zone card using AdventureCardData (DTO).
     *
     * @param cardData the AdventureCardData containing card information
     * @return a formatted string representing the Combat Zone card for TUI display
     */
    @Override
    public String renderCardData(AdventureCardData cardData) {
        StringBuilder sb = new StringBuilder();
        
        
        sb.append(createCardHeaderFromData(cardData));
        
        
        sb.append(createEmptyLine());
        
        
        sb.append(createCenteredTitle("COMBAT ZONE"));
        
        
        sb.append(createEmptyLine());
        
        
        java.util.Map<String, Object> zoneOne = cardData.getZoneOne();
        java.util.Map<String, Object> zoneTwo = cardData.getZoneTwo();
        java.util.Map<String, Object> zoneThree = cardData.getZoneThree();
        
        if (zoneOne != null || zoneTwo != null || zoneThree != null) {
            
            if (zoneOne != null) {
                String cause1 = (String) zoneOne.get("cause");
                String effect1 = (String) zoneOne.get("effect");
                Integer param1 = (Integer) zoneOne.get("effectParameter");
                
                sb.append(createContentLine("  🥇 Zone 1:"));
                sb.append(createContentLine("    " + getCauseEmojiFromString(cause1) + " " + 
                                          (cause1 != null ? cause1 : "Unknown") + " → " +
                                          getEffectEmojiFromString(effect1) + " " +
                                          (effect1 != null ? effect1 : "Unknown")));
                if (param1 != null && param1 > 0) {
                    sb.append(createContentLine("    📅 Parameter: " + param1));
                }
            } else {
                sb.append(createContentLine("  🥇 Zone 1: Combat rules"));
            }
            sb.append(createEmptyLine());
            
            
            if (zoneTwo != null) {
                String cause2 = (String) zoneTwo.get("cause");
                String effect2 = (String) zoneTwo.get("effect");
                Integer param2 = (Integer) zoneTwo.get("effectParameter");
                
                sb.append(createContentLine("  🥈 Zone 2:"));
                sb.append(createContentLine("    " + getCauseEmojiFromString(cause2) + " " + 
                                          (cause2 != null ? cause2 : "Unknown") + " → " +
                                          getEffectEmojiFromString(effect2) + " " +
                                          (effect2 != null ? effect2 : "Unknown")));
                if (param2 != null && param2 > 0) {
                    sb.append(createContentLine("    📅 Parameter: " + param2));
                }
            } else {
                sb.append(createContentLine("  🥈 Zone 2: Combat rules"));
            }
            sb.append(createEmptyLine());
            
            
            if (zoneThree != null) {
                String cause3 = (String) zoneThree.get("cause");
                String effect3 = (String) zoneThree.get("effect");
                Integer param3 = (Integer) zoneThree.get("effectParameter");
                
                sb.append(createContentLine("  🥉 Zone 3:"));
                sb.append(createContentLine("    " + getCauseEmojiFromString(cause3) + " " + 
                                          (cause3 != null ? cause3 : "Unknown") + " → " +
                                          getEffectEmojiFromString(effect3) + " " +
                                          (effect3 != null ? effect3 : "Unknown")));
                if (param3 != null && param3 > 0) {
                    sb.append(createContentLine("    📅 Parameter: " + param3));
                }
            } else {
                sb.append(createContentLine("  🥉 Zone 3: Combat rules"));
            }
            
            
            sb.append(createEmptyLine());
        } else {
            
            sb.append(createContentLine("  🥇 Zone 1: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createContentLine("  🥈 Zone 2: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createContentLine("  🥉 Zone 3: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createEmptyLine());
        }
        
        
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    /**
     * Returns the emoji representation for a given CombatZone.Cause.
     *
     * @param cause the cause of the zone effect
     * @return a string containing the emoji for the cause
     */
    private String getCauseEmoji(CombatZone.Cause cause) {
        switch (cause) {
            case ASTRONAUT: return "👨‍🚀";
            case CANNON: return "🔫";
            case ENGINE: return "🚀";
            default: return "❓";
        }
    }
    
    /**
     * Returns the emoji representation for a given CombatZone.Effect.
     *
     * @param effect the effect of the zone
     * @return a string containing the emoji for the effect
     */
    private String getEffectEmoji(CombatZone.Effect effect) {
        switch (effect) {
            case DAY: return "📅";
            case ASTRONAUT: return "👨‍🚀";
            case CARGO: return "📦";
            case CANNONFIRE: return "💥";
            default: return "❓";
        }
    }
    
    
    /**
     * Returns the emoji representation for a cause string (DTO version).
     *
     * @param cause the cause string
     * @return a string containing the emoji for the cause
     */
    private String getCauseEmojiFromString(String cause) {
        if (cause == null) return "❓";
        switch (cause.toUpperCase()) {
            case "ASTRONAUT": return "👨‍🚀";
            case "CANNON": return "🔫";
            case "ENGINE": return "🚀";
            default: return "❓";
        }
    }
    
    /**
     * Returns the emoji representation for an effect string (DTO version).
     *
     * @param effect the effect string
     * @return a string containing the emoji for the effect
     */
    private String getEffectEmojiFromString(String effect) {
        if (effect == null) return "❓";
        switch (effect.toUpperCase()) {
            case "DAY": return "📅";
            case "ASTRONAUT": return "👨‍🚀";
            case "CARGO": return "📦";
            case "CANNONFIRE": return "💥";
            default: return "❓";
        }
    }
}
