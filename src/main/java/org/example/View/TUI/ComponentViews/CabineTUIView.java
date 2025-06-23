package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.Cabine;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Vista TUI per il componente Cabine
 */
public class CabineTUIView extends ComponentTUIView {
    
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
        return "🛸 ";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🛸 ";
    }
} 