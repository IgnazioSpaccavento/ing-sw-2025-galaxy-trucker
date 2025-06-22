package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.VitalSupport;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.VitalSupportData;
import org.example.EnumerationType.Direction;
import java.awt.Color;

/**
 * Vista TUI per il componente VitalSupport
 */
public class VitalSupportTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        // Controllo di sicurezza e casting
        if (component == null || !(component instanceof VitalSupport)) {
            return renderStandardComponent(component);
        }
        
        VitalSupport vitalSupport = (VitalSupport) component;
        
        String result = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + getComponentSymbol(component) + getGraphicalConnectionType(component.getRight(), Direction.RIGHT) + "\n";
        result += getEmojiColor(vitalSupport.getAlienColor()) + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘\n";
        return result;
    }
    
    @Override
    public String renderComponentData(ComponentData componentData) {
        // Controllo di sicurezza e casting
        if (componentData == null || !(componentData instanceof VitalSupportData)) {
            return renderStandardComponentData(componentData);
        }
        
        VitalSupportData vitalSupportData = (VitalSupportData) componentData;
        
        String result = "┌─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + getComponentSymbolFromData(componentData) + getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT) + "\n";
        result += getEmojiColorFromString(vitalSupportData.getAlienColor()) + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─┘\n";
        return result;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "👽 ";
    }
    
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "👽 ";
    }
    
    private String getEmojiColor(Color alienColor) {
        if (alienColor.equals(Color.BLACK)) {
            return "🟤";
        }
        return "🟣";
    }
    
    private String getEmojiColorFromString(String alienColor) {
        if ("BLACK".equalsIgnoreCase(alienColor) || "BROWN".equalsIgnoreCase(alienColor)) {
            return "🟤";
        }
        return "🟣";
    }
} 