package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Vista TUI di default per componenti non riconosciuti
 */
public class DefaultComponentTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        try {
            return renderStandardComponent(component);
        } catch (Exception e) {
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    @Override
    public String renderComponentData(ComponentData componentData) {
        try {
            return renderStandardComponentData(componentData);
        } catch (Exception e) {
            return "┌───┐\n│ER │\n└───┘";
        }
    }

    @Override
    protected String getComponentSymbol(Component component) {
        return "?";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "";
    }
} 