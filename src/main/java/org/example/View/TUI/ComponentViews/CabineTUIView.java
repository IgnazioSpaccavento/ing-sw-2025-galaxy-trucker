package org.example.View.TUI.ComponentViews;

import java.awt.Color;
import org.example.Components.Component;
import org.example.Components.Cabine;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.CabineData;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Vista TUI per il componente Cabine
 */
public class CabineTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        if (component == null) {
            return renderStandardComponent(component);
        }
        
        Cabine cabine = (Cabine) component;
        
        String angolo;
        if (cabine.hasBrownAlien()) {
            angolo = "\u001B[38;5;94mA\u001B[0m"; // marrone
        } else if (cabine.hasPurpleAlien()) {
            angolo = "\u001B[35mA\u001B[0m"; // viola
        } else {
            angolo = "┌";
        }
        
        String result = angolo + "─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + 
                 getComponentSymbol(component) + 
                 getGraphicalConnectionType(component.getRight(), Direction.RIGHT) + "\n";
        String greenAstronauts = "\u001B[32m" + cabine.getNumAstronauts() + "\u001B[0m";
        result += greenAstronauts + "─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘\n";
        return result;
    }

    @Override
    public String renderComponentData(ComponentData componentData) {
        // Controllo di sicurezza e casting
        if (componentData == null) {
            return renderStandardComponentData(componentData);
        }
        
        CabineData cabineData = (CabineData) componentData;
        
        String angolo;
        if (cabineData.isHasBrownAlien()) {
            angolo = "\u001B[38;5;94mA\u001B[0m"; // marrone
        } else if (cabineData.isHasPurpleAlien()) {
            angolo = "\u001B[35mA\u001B[0m"; // viola
        } else {
            angolo = "┌";
        }
        
        String result = angolo + "─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─┐\n";
        result += getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + 
                 getComponentSymbolFromData(componentData) + 
                 getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT) + "\n";
        String greenAstronauts = "\u001B[32m" + cabineData.getNumAstronauts() + "\u001B[0m";
        result += greenAstronauts + "─" + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─┘\n";
        return result;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "🛸 ";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🛸 ";
    }
} 