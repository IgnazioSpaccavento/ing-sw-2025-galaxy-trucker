package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * TUI view for rendering an empty component slot.
 * <p>
 * This class provides methods to render an empty component slot in a text-based user interface, both from the model and from DTO data.
 * It extends {@link ComponentTUIView} and displays a blank or empty representation.
 */
public class EmptyComponentTUIView extends ComponentTUIView {
    /**
     * Renders an empty component slot using the Component model.
     *
     * @param component the Component instance (should be null or empty)
     * @return a formatted string representing an empty component slot for TUI display
     */
    @Override
    public String render(Component component) {
        return ".....\n.....\n.....";
    }
    /**
     * Renders an empty component slot using ComponentData (DTO).
     *
     * @param componentData the ComponentData instance (should be null or empty)
     * @return a formatted string representing an empty component slot for TUI display
     */
    @Override
    public String renderComponentData(ComponentData componentData) {
        return ".....\n.....\n.....";
    }
    /**
     * Returns the symbol representing an empty component slot.
     *
     * @param component the Component instance
     * @return a string containing the symbol for an empty component slot
     */
    @Override
    protected String getComponentSymbol(Component component) {
        return "⬜";
    }
    /**
     * Returns the symbol representing an empty component slot from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for an empty component slot
     */
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "⬜";
    }
} 