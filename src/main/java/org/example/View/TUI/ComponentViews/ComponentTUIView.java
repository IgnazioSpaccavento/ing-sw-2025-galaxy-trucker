package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Classe astratta per il rendering dei componenti nella TUI.
 * Ogni tipo di componente avrà la sua implementazione specifica.
 */
public abstract class ComponentTUIView {
    
    /**
     * Metodo astratto che ogni sottoclasse deve implementare per renderizzare il componente.
     * @param component Il componente da renderizzare
     * @return Una stringa rappresentante il componente renderizzato (3 righe)
     */
    public abstract String render(Component component);
    
    /**
     * Metodo astratto per renderizzare un ComponentData (per uso con DTO).
     * @param componentData Il ComponentData da renderizzare
     * @return Una stringa rappresentante il componente renderizzato (3 righe)
     */
    public abstract String renderComponentData(ComponentData componentData);
    
    /**
     * Ottiene il simbolo specifico del componente (da implementare nelle sottoclassi)
     * @param component Il componente
     * @return Il simbolo del componente
     */
    protected abstract String getComponentSymbol(Component component);
    
    /**
     * Ottiene il simbolo specifico del componente da ComponentData (da implementare nelle sottoclassi)
     * @param componentData Il ComponentData
     * @return Il simbolo del componente
     */
    protected abstract String getComponentSymbolFromData(ComponentData componentData);
    
    /**
     * Metodo pubblico per ottenere il simbolo del componente
     * @param component Il componente
     * @return Il simbolo del componente
     */
    public String getSymbol(Component component) {
        return getComponentSymbol(component);
    }
    
    /**
     * Metodo pubblico per ottenere il simbolo del componente da ComponentData
     * @param componentData Il ComponentData
     * @return Il simbolo del componente
     */
    public String getSymbolFromData(ComponentData componentData) {
        return getComponentSymbolFromData(componentData);
    }
    
    /**
     * Metodo comune per renderizzare le connessioni di un componente
     */
    protected String getGraphicalConnectionType(ConnectionType type, Direction direction) {
        if (type == null) return " ";

        return switch (type) {
            case UNIVERSAL -> "3";
            case DOUBLE -> "2";
            case SINGLE -> "1";
            case FUNCTION -> switch (direction) {
                case FRONT -> "↑";
                case BACK -> "↓";
                case LEFT -> "←";
                case RIGHT -> "→";
            };
            case SMOOTH -> switch (direction) {
                case FRONT, BACK -> "─";
                case LEFT, RIGHT -> "│";
            };
        };
    }
    
    /**
     * Converte una stringa di ConnectionType in ConnectionType enum
     */
    protected ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null) return ConnectionType.SMOOTH;
        
        try {
            return ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ConnectionType.SMOOTH;
        }
    }
    
    /**
     * Metodo comune per renderizzare le connessioni da stringa (per ComponentData)
     */
    protected String getGraphicalConnectionTypeFromString(String connectionType, Direction direction) {
        return getGraphicalConnectionType(parseConnectionType(connectionType), direction);
    }
    
    /**
     * Renderizza un componente standard con le sue connessioni
     */
    protected String renderStandardComponent(Component component) {
        if (component == null) {
            return "     \n     \n     ";
        }
        
        String topLine = "┌─" + getGraphicalConnectionType(component.getFront(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionType(component.getLeft(), Direction.LEFT) + 
                           getComponentSymbol(component) + 
                           getGraphicalConnectionType(component.getRight(), Direction.RIGHT);
        String bottomLine = "└─" + getGraphicalConnectionType(component.getBack(), Direction.BACK) + "─┘";

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    /**
     * Renderizza un ComponentData standard con le sue connessioni
     */
    protected String renderStandardComponentData(ComponentData componentData) {
        if (componentData == null) {
            return "     \n     \n     ";
        }
        
        String topLine = "┌─" + getGraphicalConnectionTypeFromString(componentData.getFrontConnection(), Direction.FRONT) + "─┐";
        String middleLine = getGraphicalConnectionTypeFromString(componentData.getLeftConnection(), Direction.LEFT) + 
                           getComponentSymbolFromData(componentData) + 
                           getGraphicalConnectionTypeFromString(componentData.getRightConnection(), Direction.RIGHT);
        String bottomLine = "└─" + getGraphicalConnectionTypeFromString(componentData.getBackConnection(), Direction.BACK) + "─┘";

        return topLine + "\n" + middleLine + "\n" + bottomLine;
    }
    
    /**
     * Factory method per creare la vista appropriata per un componente
     */
    public static ComponentTUIView createViewForComponent(Component component) {
        if (component == null) {
            return new EmptyComponentTUIView();
        }
        
        String className = component.getClass().getSimpleName();
        
        return switch (className) {
            case "Cabine" -> new CabineTUIView();
            case "SingleCannon" -> new SingleCannonTUIView();
            case "DoubleCannon" -> new DoubleCannonTUIView();
            case "SingleEngine" -> new SingleEngineTUIView();
            case "DoubleEngine" -> new DoubleEngineTUIView();
            case "BatteryComponent" -> new BatteryComponentTUIView();
            case "Shield" -> new ShieldTUIView();
            case "StructuralModules" -> new StructuralModulesTUIView();
            case "VitalSupport" -> new VitalSupportTUIView();
            case "CargoHold" -> new CargoHoldTUIView();
            case "Empty" -> new EmptyComponentTUIView();
            case "NotPlaceble" -> new NotPlaceableTUIView();
            default -> new DefaultComponentTUIView();
        };
    }
    
    /**
     * Factory method per creare la vista appropriata per un ComponentData
     */
    public static ComponentTUIView createViewForComponentData(ComponentData componentData) {
        if (componentData == null) {
            return new EmptyComponentTUIView();
        }
        
        String typeName = componentData.getType();
        
        return switch (typeName) {
            case "Cabine" -> new CabineTUIView();
            case "SingleCannon" -> new SingleCannonTUIView();
            case "DoubleCannon" -> new DoubleCannonTUIView();
            case "SingleEngine" -> new SingleEngineTUIView();
            case "DoubleEngine" -> new DoubleEngineTUIView();
            case "BatteryComponent" -> new BatteryComponentTUIView();
            case "Shield" -> new ShieldTUIView();
            case "StructuralModules" -> new StructuralModulesTUIView();
            case "VitalSupport" -> new VitalSupportTUIView();
            case "CargoHold" -> new CargoHoldTUIView();
            case "Empty" -> new EmptyComponentTUIView();
            case "NotPlaceble" -> new NotPlaceableTUIView();
            default -> new DefaultComponentTUIView();
        };
    }
} 