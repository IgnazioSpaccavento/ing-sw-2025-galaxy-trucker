package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * TUI view for rendering the Double Engine Component.
 * <p>
 * This class provides methods to render the Double Engine Component in a text-based user interface, both from the model and from DTO data.
 * It extends {@link ComponentTUIView} and customizes the display for the Double Engine Component.
 */
public class DoubleEngineTUIView extends ComponentTUIView {
    /**
     * Renders the Double Engine Component using the Component model.
     *
     * @param component the Component instance (should be of type DoubleEngine)
     * @return a formatted string representing the Double Engine Component for TUI display
     */
    @Override
    public String render(Component component) {
        return renderStandardComponent(component);
    }
    /**
     * Renders the Double Engine Component using ComponentData (DTO).
     *
     * @param componentData the ComponentData containing component information
     * @return a formatted string representing the Double Engine Component for TUI display
     */
    @Override
    public String renderComponentData(ComponentData componentData) {
        return renderStandardComponentData(componentData);
    }
    /**
     * Returns the symbol representing the Double Engine Component.
     *
     * @param component the Component instance
     * @return a string containing the symbol for the Double Engine Component
     */
    @Override
    protected String getComponentSymbol(Component component) {
        return "🚂D";
    }
    /**
     * Returns the symbol representing the Double Engine Component from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for the Double Engine Component
     */
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🚂D";
    }
} 