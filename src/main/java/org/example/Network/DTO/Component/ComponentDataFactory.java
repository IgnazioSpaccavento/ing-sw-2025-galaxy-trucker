package org.example.Network.DTO.Component;

import java.awt.Color;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.Shield;
import org.example.Components.VitalSupport;


/**
 * Factory class for creating ComponentData objects from Component instances.
 * This class provides static methods to convert various Component objects
 * into their corresponding ComponentData representations for network transmission.
 * 
 * <p>The factory handles the creation of appropriate ComponentData subclasses
 * based on the component type, sets common attributes like ID, type, and connections,
 * and applies component-specific attributes when necessary.</p>
 * 
 * <p>The factory supports all component types including BatteryComponent, CargoHold,
 * VitalSupport, Cabine, DoubleCannon, DoubleEngine, Empty, NotPlaceble, Shield,
 * SingleCannon, SingleEngine, and StructuralModules.</p>
 * 
 * <p>If an error occurs during creation, the factory provides fallback mechanisms
 * to ensure robust component data creation.</p>
 */
public class ComponentDataFactory {


    /**
     * Creates a new ComponentData object based on the given Component instance.
     * Selects the appropriate subclass of ComponentData depending on the specific type
     * of the provided Component and populates it with the necessary attributes.
     *
     * @param component the component for which the ComponentData instance is to be created;
     *                  if null, the method will return null.
     * @return a ComponentData instance corresponding to the given Component;
     *         returns null if the input component is null or if an error occurs during creation.
     */
    public static ComponentData createComponentData(Component component) {
        if (component == null) {
            return null;
        }

        try {
            ComponentData data = switch (component.getClass().getSimpleName()) {
                case "BatteryComponent" -> new BatteryComponentData();
                case "CargoHold" -> new CargoHoldData();
                case "VitalSupport" -> new VitalSupportData();
                case "Cabine" -> new CabineData();
                case "DoubleCannon" -> new DoubleCannonData();
                case "DoubleEngine" -> new DoubleEngineData();
                case "Empty" -> new EmptyData();
                case "NotPlaceble" -> new NotPlacebleData();
                case "Shield" -> new ShieldData();
                case "SingleCannon" -> new SingleCannonData();
                case "SingleEngine" -> new SingleEngineData();
                case "StructuralModules" -> new StructuralModulesData();
                default -> new EmptyData(); 
            };

            
            setCommonAttributes(data, component);

            
            setSpecificAttributes(data, component);

            return data;

        } catch (Exception e) {
            System.err.println("Error creating component data for " + component.getClass().getSimpleName() + ": " + e.getMessage());
            
            try {
                EmptyData fallbackData = new EmptyData();
                setCommonAttributes(fallbackData, component);
                return fallbackData;
            } catch (Exception fallbackError) {
                System.err.println("Fallback creation also failed: " + fallbackError.getMessage());
                return null;
            }
        }
    }


    /**
     * Sets common attributes for a given {@code ComponentData} object using the data from
     * a provided {@code Component} object. This includes setting the ID, type, name,
     * and discovery status, as well as handling connections.
     *
     * @param data the {@code ComponentData} object whose attributes are to be set
     * @param component the {@code Component} object providing the data for setting the attributes
     */
    private static void setCommonAttributes(ComponentData data, Component component) {
        data.setId(component.getId());
        data.setDiscovered(!component.getCovered());
        data.setType(component.getClass().getSimpleName());
        data.setName(component.getClass().getSimpleName());
        setConnections(data, component);
    }


    /**
     * Sets specific attributes of the provided {@code ComponentData} instance based on the type of the given {@code Component}.
     *
     * @param data the {@code ComponentData} object to which specific attributes will be applied
     * @param component the {@code Component} whose attributes are used to update the {@code ComponentData} instance
     */
    private static void setSpecificAttributes(ComponentData data, Component component) {
        switch (component) {
            case BatteryComponent battery -> {
                if (data instanceof BatteryComponentData batteryData) {
                    batteryData.setBatteryCapacity(battery.getCapacity());
                    batteryData.setBatteryAvailable(battery.getAvailability());
                }
            }
            case CargoHold cargoHold -> {
                if (data instanceof CargoHoldData cargoData) {
                    cargoData.setSpecialCargo(cargoHold.getSpecial());
                    cargoData.setCargoSize(cargoHold.getSize());
                    java.util.List<String> cargoColors = new java.util.ArrayList<>();
                    for (Color color : cargoHold.getCargo()) {
                        cargoColors.add(getColorString(color));
                    }
                    cargoData.setCargoColors(cargoColors);
                }
            }
            case VitalSupport vitalSupport -> {
                if (data instanceof VitalSupportData vitalData) {
                    vitalData.setAlienColor(getColorString(vitalSupport.getAlienColor()));
                }
            }
            case Cabine cabine -> {
                if (data instanceof CabineData cabineData) {
                    cabineData.setCentral(cabine.getIsCentral());
                    cabineData.setNumAstronauts(cabine.getNumAstronauts());
                    cabineData.setHasPurpleAlien(cabine.hasPurpleAlien());
                    cabineData.setHasBrownAlien(cabine.hasBrownAlien());
                }
            }
            case Shield shield -> {
                if (data instanceof ShieldData shieldData) {
                    shieldData.setDir1(shield.getDir1());
                    shieldData.setDir2(shield.getDir2());
                }
            }
            default -> {
                
            }
        }
    }


    /**
     * Updates the connection attributes of the provided ComponentData based on the given Component's connections.
     * If a connection in the Component is null, the default value "SMOOTH" is set for the respective connection attribute
     * in the ComponentData.
     *
     * @param data the ComponentData object whose connection attributes are to be updated
     * @param component the Component object containing the connection information
     */
    private static void setConnections(ComponentData data, Component component) {
        data.setFrontConnection(component.getFront() != null ? component.getFront().toString() : "SMOOTH");
        data.setRightConnection(component.getRight() != null ? component.getRight().toString() : "SMOOTH");
        data.setBackConnection(component.getBack() != null ? component.getBack().toString() : "SMOOTH");
        data.setLeftConnection(component.getLeft() != null ? component.getLeft().toString() : "SMOOTH");
    }


    /**
     * Returns a string representation of the given color.
     * If the color is null or does not match a predefined set of colors, the method returns "unknown".
     * Predefined colors include RED, BLUE, GREEN, YELLOW, BLACK, and WHITE.
     *
     * @param color the Color object to be converted to a string
     * @return a string representation of the color, or "unknown" if the color is null or unrecognized
     */
    private static String getColorString(Color color) {
        if (color == null) return "unknown";
        
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.BLACK)) return "black";
        if (color.equals(Color.WHITE)) return "white";
        
        return "unknown";
    }

} 