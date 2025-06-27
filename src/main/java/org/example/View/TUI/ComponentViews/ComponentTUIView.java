package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;

public abstract class ComponentTUIView {
 
    public abstract String render(Component component);
    
 
    public abstract String renderComponentData(ComponentData componentData);
    

    protected abstract String getComponentSymbol(Component component);
    

    protected abstract String getComponentSymbolFromData(ComponentData componentData);
    

    public String getSymbol(Component component) {
        return getComponentSymbol(component);
    }
 
    public String getSymbolFromData(ComponentData componentData) {
        return getComponentSymbolFromData(componentData);
    }
    
  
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
    

    protected ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null) return ConnectionType.SMOOTH;
        
        try {
            return ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ConnectionType.SMOOTH;
        }
    }
    

    protected String getGraphicalConnectionTypeFromString(String connectionType, Direction direction) {
        return getGraphicalConnectionType(parseConnectionType(connectionType), direction);
    }
    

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