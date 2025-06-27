package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * TUI view for rendering a not-placeable component slot.
 * <p>
 * This class provides methods to render a not-placeable component slot in a text-based user interface, both from the model and from DTO data.
 * It extends {@link ComponentTUIView} and displays a blocked or forbidden representation.
 */
public class NotPlaceableTUIView extends ComponentTUIView {
    
    /**
     * Renders a not-placeable component slot using the Component model.
     *
     * @param component the Component instance (should be not placeable)
     * @return a formatted string representing a not-placeable component slot for TUI display
     */
    @Override
    public String render(Component component) {
        return "#####\n#####\n#####";
    }

    /**
     * Renders a not-placeable component slot using ComponentData (DTO).
     *
     * @param componentData the ComponentData instance (should be not placeable)
     * @return a formatted string representing a not-placeable component slot for TUI display
     */
    @Override
    public String renderComponentData(ComponentData componentData) {
        return "#####\n#####\n#####";
    }
    
    /**
     * Returns the symbol representing a not-placeable component slot.
     *
     * @param component the Component instance
     * @return a string containing the symbol for a not-placeable component slot
     */
    @Override
    protected String getComponentSymbol(Component component) {
        return "❌";
    }

    /**
     * Returns the symbol representing a not-placeable component slot from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for a not-placeable component slot
     */
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "❌";
    }
} 