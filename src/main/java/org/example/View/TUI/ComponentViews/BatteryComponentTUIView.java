package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.BatteryComponent;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.BatteryComponentData;
import org.example.EnumerationType.Direction;

/**
 * Vista TUI per il componente BatteryComponent
 */
public class BatteryComponentTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        // Controllo di sicurezza e casting
        if (component == null) {
            return renderStandardComponent(component);
        }
        
        BatteryComponent battery = (BatteryComponent) component;
        
        String topLine = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + 
                           getComponentSymbol(component) + 
                           getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        
        // Availability in verde nell'angolo in basso a sinistra
        String availability = "\u001B[32m" + battery.getAvailability() + "\u001B[0m";
        String bottomLine = availability + "─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    @Override
    public String renderComponentData(ComponentData componentData) {
        // Controllo di sicurezza e casting
        if (componentData == null) {
            return renderStandardComponentData(componentData);
        }
        
        BatteryComponentData batteryData = (BatteryComponentData) componentData;
        
        String topLine = "┌─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + 
                           getComponentSymbolFromData(componentData) + 
                           getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT);
        
        // Availability in verde nell'angolo in basso a sinistra
        String availability = "\u001B[32m" + batteryData.getBatteryAvailable() + "\u001B[0m";
        String bottomLine = availability + "─" + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─┘";

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "🔋 ";
    }
    
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🔋 ";
    }
} 