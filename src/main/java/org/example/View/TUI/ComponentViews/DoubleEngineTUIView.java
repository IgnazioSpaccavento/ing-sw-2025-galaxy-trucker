package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;
import org.example.EnumerationType.Direction;

/**
 * Vista TUI per il componente DoubleEngine
 */
public class DoubleEngineTUIView extends ComponentTUIView {
    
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
        return "🚂D";
    }
    
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🚂D";
    }
} 