package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ShieldData;
import org.example.EnumerationType.Direction;

/**
 * Vista TUI per il componente Shield
 */
public class ShieldTUIView extends ComponentTUIView {
    
    @Override
    public String render(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }
        
        // Casting sicuro a Shield
        Shield shield = (Shield) component;
        
        String topLine = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + 
                           getComponentSymbol(component) + 
                           getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        String bottomLine = "└─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

        // Aggiungo i pallini verdi per le direzioni coperte
        String greenDot = "\u001B[32m●\u001B[0m"; // Pallino verde con ANSI escape code
        
        // Controllo le direzioni coperte e aggiungo i pallini verdi
        // 0 e 1 -> in alto a destra (posizione [0][4])
        if ((shield.getDir1() == 0 && shield.getDir2() == 1) || (shield.getDir1() == 1 && shield.getDir2() == 0)) {
            topLine = topLine.substring(0, 4) + greenDot;
        }
        // 1 e 2 -> in basso a destra (posizione [2][4])
        else if ((shield.getDir1() == 1 && shield.getDir2() == 2) || (shield.getDir1() == 2 && shield.getDir2() == 1)) {
            bottomLine = bottomLine.substring(0, 4) + greenDot;
        }
        // 2 e 3 -> in basso a sinistra (posizione [2][0])
        else if ((shield.getDir1() == 2 && shield.getDir2() == 3) || (shield.getDir1() == 3 && shield.getDir2() == 2)) {
            bottomLine = greenDot + bottomLine.substring(1);
        }
        // 3 e 0 -> in alto a sinistra (posizione [0][0])
        else if ((shield.getDir1() == 3 && shield.getDir2() == 0) || (shield.getDir1() == 0 && shield.getDir2() == 3)) {
            topLine = greenDot + topLine.substring(1);
        }

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    @Override
    public String renderComponentData(ComponentData componentData) {
        if (componentData == null) {
            return "     \n     \n     ";
        }
        
        String topLine = "┌─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + 
                           getComponentSymbolFromData(componentData) + 
                           getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT);
        String bottomLine = "└─" + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─┘";

        // Per ComponentData non abbiamo accesso ai dir1/dir2, quindi rendering standard
        // Se in futuro si aggiungono questi campi a ShieldData, si può implementare la logica
        
        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    @Override
    protected String getComponentSymbol(Component component) {
        return "🛡";
    }
    
    @Override
    protected String getComponentSymbolFromData(ComponentData componentData) {
        return "🛡";
    }
} 