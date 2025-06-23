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
        return renderStandardComponent(component);
    }
    
    @Override
    public String renderComponentData(ComponentData componentData) {
        return renderStandardComponentData(componentData);
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "👽 ";
    }
    
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "👽 ";
    }
} 