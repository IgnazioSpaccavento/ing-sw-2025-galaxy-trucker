package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Network.DTO.AdventureCardData;

public class CombatZoneTUIView extends AdventureCardTUIView {

    public CombatZoneTUIView() {}

    public String renderCard(AdventureCard card) {
        CombatZone combatZone = (CombatZone) card;
        StringBuilder sb = new StringBuilder();
        
        // Header con livello
        sb.append(createCardHeader(combatZone));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Titolo centrato
        sb.append(createCenteredTitle("COMBAT ZONE"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Zona 1
        sb.append(createContentLine("  Zone 1:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneOne().getCause()) + " " + 
                                   combatZone.getZoneOne().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneOne().getEffect()) + " " +
                                   combatZone.getZoneOne().getEffect().toString().substring(0, 3)));
        if (combatZone.getZoneOne().getEffetctParameter() > 0) {
            sb.append(createContentLine("    Days: " + combatZone.getZoneOne().getEffetctParameter()));
        }
        
        // Separatore
        sb.append(createContentLine("  " + "─".repeat(26)));
        
        // Zona 2
        sb.append(createContentLine("  Zone 2:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneTwo().getCause()) + " " + 
                                   combatZone.getZoneTwo().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneTwo().getEffect()) + " " +
                                   combatZone.getZoneTwo().getEffect().toString().substring(0, 3)));
        if (combatZone.getZoneTwo().getEffetctParameter() > 0) {
            sb.append(createContentLine("    Days: " + combatZone.getZoneTwo().getEffetctParameter()));
        }
        
        // Separatore
        sb.append(createContentLine("  " + "─".repeat(26)));
        
        // Zona 3
        sb.append(createContentLine("  Zone 3:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneThree().getCause()) + " " + 
                                   combatZone.getZoneThree().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneThree().getEffect()) + " " +
                                   combatZone.getZoneThree().getEffect().toString().substring(0, 3)));
        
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
        
        // Titolo centrato
        sb.append(createCenteredTitle("COMBAT ZONE"));
        
        // Righe vuote
        sb.append(createEmptyLine());
        
        // Accedi ai dati delle zone usando i metodi corretti
        java.util.Map<String, Object> zoneOne = cardData.getZoneOne();
        java.util.Map<String, Object> zoneTwo = cardData.getZoneTwo();
        java.util.Map<String, Object> zoneThree = cardData.getZoneThree();
        
        if (zoneOne != null || zoneTwo != null || zoneThree != null) {
            // Zone 1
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
            
            // Zone 2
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
            
            // Zone 3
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
            
            // Righe vuote per completare
            sb.append(createEmptyLine());
        } else {
            // Fallback se i dati non sono disponibili
            sb.append(createContentLine("  🥇 Zone 1: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createContentLine("  🥈 Zone 2: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createContentLine("  🥉 Zone 3: Combat rules"));
            sb.append(createEmptyLine());
            sb.append(createEmptyLine());
        }
        
        // Footer
        sb.append(createCardFooter());
        
        return sb.toString();
    }
    
    private String getCauseEmoji(CombatZone.Cause cause) {
        switch (cause) {
            case ASTRONAUT: return "👨‍🚀";
            case CANNON: return "🔫";
            case ENGINE: return "🚀";
            default: return "❓";
        }
    }
    
    private String getEffectEmoji(CombatZone.Effect effect) {
        switch (effect) {
            case DAY: return "📅";
            case ASTRONAUT: return "👨‍🚀";
            case CARGO: return "📦";
            case CANNONFIRE: return "💥";
            default: return "❓";
        }
    }
    
    // Metodi helper per gestire le stringhe dai dati DTO
    private String getCauseEmojiFromString(String cause) {
        if (cause == null) return "❓";
        switch (cause.toUpperCase()) {
            case "ASTRONAUT": return "👨‍🚀";
            case "CANNON": return "🔫";
            case "ENGINE": return "🚀";
            default: return "❓";
        }
    }
    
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
