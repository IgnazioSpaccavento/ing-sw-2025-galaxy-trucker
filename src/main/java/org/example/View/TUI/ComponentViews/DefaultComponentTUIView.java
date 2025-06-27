package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * TUI view for rendering a default or unknown component.
 * <p>
 * This class provides fallback rendering for components that do not have a specific TUI view implementation.
 * It extends {@link ComponentTUIView} and displays a generic or error representation.
 */
public class DefaultComponentTUIView extends ComponentTUIView {
    /**
     * Renders the component using the Component model, with error handling.
     *
     * @param component the Component instance
     * @return a formatted string representing the component for TUI display, or an error box if rendering fails
     */
    @Override
    public String render(Component component) {
        try {
            return renderStandardComponent(component);
        } catch (Exception e) {
            return "┌───┐\n│ER │\n└───┘";
        }
    }
    /**
     * Renders the component using ComponentData (DTO), with error handling.
     *
     * @param componentData the ComponentData instance
     * @return a formatted string representing the component for TUI display, or an error box if rendering fails
     */
    @Override
    public String renderComponentData(ComponentData componentData) {
        try {
            return renderStandardComponentData(componentData);
        } catch (Exception e) {
            return "┌───┐\n│ER │\n└───┘";
        }
    }
    /**
     * Returns the symbol representing a default or unknown component.
     *
     * @param component the Component instance
     * @return a string containing the symbol for the default component
     */
    @Override
    protected String getComponentSymbol(Component component) {
        return "?";
    }
    /**
     * Returns the symbol representing a default or unknown component from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for the default component
     */
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "";
    }
} 