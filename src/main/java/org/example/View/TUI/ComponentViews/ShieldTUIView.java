package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ShieldData;

/**
 * TUI view for rendering the Shield Component.
 * <p>
 * This class provides methods to render the Shield Component in a text-based user interface, both from the model and from DTO data.
 * It extends {@link ComponentTUIView} and customizes the display for the Shield Component, including shield direction and graphical representation.
 */
public class ShieldTUIView extends ComponentTUIView {
    /**
     * Renders the Shield Component using the Component model, including shield direction.
     *
     * @param component the Component instance (should be of type Shield)
     * @return a formatted string representing the Shield Component for TUI display
     */
    @Override
    public String render(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }

        Shield shield = (Shield) component;

        String topLeft = "┌";
        String topRight = "┐";
        String bottomLeft = "└";
        String bottomRight = "┘";

        if (shield.getDir1() == 0 && shield.getDir2() == 1) {
            topRight = "●";
        }else if (shield.getDir1() == 1 && shield.getDir2() == 2) {
            bottomRight = "●";
        }else if (shield.getDir1() == 2 && shield.getDir2() == 3) {
            bottomLeft = "●";
        }else{
            topLeft = "●";
        }

        String topLine = topLeft + "─" + getGraphicalConnectionType(shield.getFront(), Direction.FRONT) + "─" + topRight;
        String middleLine = getGraphicalConnectionType(shield.getLeft(), Direction.LEFT) +
                getComponentSymbol(shield) +
                getGraphicalConnectionType(shield.getRight(), Direction.RIGHT);
        String bottomLine = bottomLeft + "─" + getGraphicalConnectionType(shield.getBack(), Direction.BACK) + "─" + bottomRight;

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    /**
     * Renders the Shield Component using ShieldData (DTO), including shield direction.
     *
     * @param componentData the ShieldData instance (should be of type ShieldData)
     * @return a formatted string representing the Shield Component for TUI display
     */
    @Override
    public String renderComponentData(ComponentData componentData) {
        if (componentData == null) {
            return "     \n     \n     ";
        }

        ShieldData shieldData = (ShieldData) componentData;
        String topLeft = "┌";
        String topRight = "┐";
        String bottomLeft = "└";
        String bottomRight = "┘";

        if (shieldData.getDir1() == 0 && shieldData.getDir2() == 1) {
            topRight = "●";
        }else if (shieldData.getDir1() == 1 && shieldData.getDir2() == 2) {
            bottomRight = "●";
        }else if (shieldData.getDir1() == 2 && shieldData.getDir2() == 3) {
            bottomLeft = "●";
        }else{
            topLeft = "●";
        }

        String topLine = topLeft + "─" + getGraphicalConnectionTypeFromString(shieldData.getFrontConnection(), Direction.FRONT) + "─" + topRight;
        String middleLine = getGraphicalConnectionTypeFromString(shieldData.getLeftConnection(), Direction.LEFT) +
                getComponentSymbolFromData(shieldData) +
                getGraphicalConnectionTypeFromString(shieldData.getRightConnection(), Direction.RIGHT);
        String bottomLine = bottomLeft + "─" + getGraphicalConnectionTypeFromString(shieldData.getBackConnection(), Direction.BACK) + "─" + bottomRight;

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    /**
     * Returns the symbol representing the Shield Component.
     *
     * @param component the Component instance
     * @return a string containing the symbol for the Shield Component
     */
    @Override
    protected String getComponentSymbol(Component component) {
        return "🪖 ";    
    }
    /**
     * Returns the symbol representing the Shield Component from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for the Shield Component
     */
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🪖 ";
    }
} 