package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.CargoHold;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;
import java.awt.Color;

/**
 * Vista TUI per il componente CargoHold
 */
public class CargoHoldTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        // Controllo di sicurezza e casting
        if (component == null || !(component instanceof CargoHold)) {
            return renderStandardComponent(component);
        }
        
        CargoHold cargoHold = (CargoHold) component;
        
        String blue = "\u001B[34m" + cargoHold.getNumOfCargoByColor(Color.BLUE) + "\u001B[0m";
        String green = "\u001B[32m" + cargoHold.getNumOfCargoByColor(Color.GREEN) + "\u001B[0m";
        String yellow = "\u001B[33m" + cargoHold.getNumOfCargoByColor(Color.YELLOW) + "\u001B[0m";
        String red = "\u001B[31m" + cargoHold.getNumOfCargoByColor(Color.RED) + "\u001B[0m";

        String result = blue + "─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─" + green + "\n";
        result += getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + getComponentSymbol(component) + getGraphicalConnectionType(component.getRight(), Direction.RIGHT) + "\n";
        result += yellow + "─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─" + red + "\n";
        return result;
    }

    @Override
    public String renderComponentData(ComponentData componentData) {
        if (componentData == null) {
            return renderStandardComponentData(componentData);
        }
        
        // Per ComponentData di CargoHold, utilizziamo i valori di default per i colori
        String blue = "\u001B[34m0\u001B[0m";
        String green = "\u001B[32m0\u001B[0m";
        String yellow = "\u001B[33m0\u001B[0m";
        String red = "\u001B[31m0\u001B[0m";

        String result = blue + "─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─" + green + "\n";
        result += getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + getComponentSymbolFromData(componentData) + getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT) + "\n";
        result += yellow + "─" + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─" + red + "\n";
        return result;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "📦 ";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "📦 ";
    }
} 