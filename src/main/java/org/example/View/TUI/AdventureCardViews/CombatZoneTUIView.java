package org.example.View.TUI.AdventureCardViews;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;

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
            sb.append(createContentLine("    Count: " + combatZone.getZoneTwo().getEffetctParameter()));
        }
        
        // Separatore
        sb.append(createContentLine("  " + "─".repeat(26)));
        
        // Zona 3
        sb.append(createContentLine("  Zone 3:"));
        sb.append(createContentLine("  " + getCauseEmoji(combatZone.getZoneThree().getCause()) + " " + 
                                   combatZone.getZoneThree().getCause().toString().substring(0, 3) + " → " +
                                   getEffectEmoji(combatZone.getZoneThree().getEffect()) + " " +
                                   combatZone.getZoneThree().getEffect().toString().substring(0, 3)));
        if (!combatZone.getZoneThree().getCannonFires().isEmpty()) {
            sb.append(createContentLine("    Fires: " + combatZone.getZoneThree().getCannonFires().size()));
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
}
