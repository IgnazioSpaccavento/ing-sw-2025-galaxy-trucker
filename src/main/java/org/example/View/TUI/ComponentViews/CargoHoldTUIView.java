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
       return renderStandardComponent(component);
    }
        

    @Override
    public String renderComponentData(ComponentData componentData) {
        return renderStandardComponentData(componentData);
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