package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Vista TUI per il componente DoubleCannon
 */
public class DoubleCannonTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        String redD = "\u001B[31mD\u001B[0m";
        String frontStr = getGraphicalConnectionType(component.getFront(), Direction.FRONT);
        frontStr = frontStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
        String result = redD + "─" + frontStr + "─┐\n";
        String leftStr = getGraphicalConnectionType(component.getLeft(), Direction.LEFT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
        String rightStr = getGraphicalConnectionType(component.getRight(), Direction.RIGHT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
        result += leftStr + getComponentSymbol(component) + rightStr + "\n";
        String backStr = getGraphicalConnectionType(component.getBack(), Direction.BACK);
        backStr = backStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
        result += "└─" + backStr + "─┘\n";
        return result;
    }

    @Override
    public String renderComponentData(ComponentData componentData) {
        if (componentData == null) {
            return renderStandardComponentData(componentData);
        }
        
        String redD = "\u001B[31mD\u001B[0m";
        String frontStr = getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT);
        frontStr = frontStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
        String result = redD + "─" + frontStr + "─┐\n";
        String leftStr = getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
        String rightStr = getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT).replace("←", "\u001B[33m←\u001B[0m").replace("→", "\u001B[33m→\u001B[0m");
        result += leftStr + getComponentSymbolFromData(componentData) + rightStr + "\n";
        String backStr = getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK);
        backStr = backStr.replace("↑", "\u001B[33m↑\u001B[0m").replace("↓", "\u001B[33m↓\u001B[0m");
        result += "└─" + backStr + "─┘\n";
        return result;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "🔫 ";
    }

    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🔫 ";
    }
} 