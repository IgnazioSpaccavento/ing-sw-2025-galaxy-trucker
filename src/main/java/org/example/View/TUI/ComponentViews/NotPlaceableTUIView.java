package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Vista TUI per il componente NotPlaceable
 */
public class NotPlaceableTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        return "#####\n#####\n#####";
    }

    @Override
    public String renderComponentData(ComponentData componentData) {
        return "#####\n#####\n#####";
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "❌";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "❌";
    }
} 