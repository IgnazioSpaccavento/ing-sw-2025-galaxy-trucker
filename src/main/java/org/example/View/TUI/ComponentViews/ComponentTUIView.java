package org.example.View.TUI.ComponentViews;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Network.DTO.Component.ComponentData;

/**
 * Abstract base class for TUI views of ship components.
 * <p>
 * Provides utility methods for rendering components in a text-based user interface, including graphical representations, connection types, and symbols.
 * Subclasses must implement methods to render components from both model and DTO data.
 */
public abstract class ComponentTUIView {
 
    /**
     * Renders the component using the Component model.
     *
     * @param component the Component instance to render
     * @return a formatted string representing the component for TUI display
     */
    public abstract String render(Component component);
    
    /**
     * Renders the component using ComponentData (DTO).
     *
     * @param componentData the ComponentData instance to render
     * @return a formatted string representing the component for TUI display
     */
    public abstract String renderComponentData(ComponentData componentData);
    
    /**
     * Returns the symbol representing the component.
     *
     * @param component the Component instance
     * @return a string containing the symbol for the component
     */
    protected abstract String getComponentSymbol(Component component);
    
    /**
     * Returns the symbol representing the component from DTO data.
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for the component
     */
    protected abstract String getComponentSymbolFromData(ComponentData componentData);
    
    /**
     * Returns the symbol for the given component (public API).
     *
     * @param component the Component instance
     * @return a string containing the symbol for the component
     */
    public String getSymbol(Component component) {
        return getComponentSymbol(component);
    }
 
    /**
     * Returns the symbol for the given component from DTO data (public API).
     *
     * @param componentData the ComponentData instance
     * @return a string containing the symbol for the component
     */
    public String getSymbolFromData(ComponentData componentData) {
        return getComponentSymbolFromData(componentData);
    }
    
    /**
     * Returns the graphical representation of a connection type in a given direction.
     *
     * @param type the ConnectionType
     * @param direction the Direction
     * @return a string representing the graphical connection type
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
     * Parses a string to a ConnectionType, defaulting to SMOOTH if invalid.
     *
     * @param connectionStr the string representing the connection type
     * @return the parsed ConnectionType, or SMOOTH if invalid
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
     * Returns the graphical representation of a connection type from a string in a given direction.
     *
     * @param connectionType the string representing the connection type
     * @param direction the Direction
     * @return a string representing the graphical connection type
     */
    protected String getGraphicalConnectionTypeFromString(String connectionType, Direction direction) {
        return getGraphicalConnectionType(parseConnectionType(connectionType), direction);
    }
    
    /**
     * Renders a standard component using the Component model.
     *
     * @param component the Component instance
     * @return a formatted string representing the component for TUI display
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
     * Renders a standard component using ComponentData (DTO).
     *
     * @param componentData the ComponentData instance
     * @return a formatted string representing the component for TUI display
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
     * Factory method to create a TUIView for a given Component instance.
     *
     * @param component the Component instance
     * @return a ComponentTUIView suitable for the component type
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
     * Factory method to create a TUIView for a given ComponentData instance.
     *
     * @param componentData the ComponentData instance
     * @return a ComponentTUIView suitable for the component type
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