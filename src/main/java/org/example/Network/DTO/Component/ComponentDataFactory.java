package org.example.Network.DTO.Component;

import java.awt.Color;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.VitalSupport;
import org.example.Components.Shield;

/**
 * Factory per convertire Component in ComponentData appropriati
 */
public class ComponentDataFactory {

    /**
     * Converte un Component nel suo DTO specifico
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
                default -> new EmptyData(); // Fallback per componenti sconosciuti
            };

            // Imposta gli attributi comuni
            setCommonAttributes(data, component);

            // Imposta gli attributi specifici del tipo
            setSpecificAttributes(data, component);

            return data;

        } catch (Exception e) {
            System.err.println("Error creating component data for " + component.getClass().getSimpleName() + ": " + e.getMessage());
            // Fallback: crea un EmptyData di base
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
     * Imposta gli attributi comuni a tutti i ComponentData
     */
    private static void setCommonAttributes(ComponentData data, Component component) {
        data.setId(component.getId());
        data.setDiscovered(!component.getCovered());
        data.setType(component.getClass().getSimpleName());
        data.setName(component.getClass().getSimpleName());
        setConnections(data, component);
    }

    /**
     * Imposta gli attributi specifici in base al tipo di componente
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
                // Altri componenti non hanno attributi specifici
            }
        }
    }

    /**
     * Imposta le connessioni del componente
     */
    private static void setConnections(ComponentData data, Component component) {
        data.setFrontConnection(component.getFront() != null ? component.getFront().toString() : "SMOOTH");
        data.setRightConnection(component.getRight() != null ? component.getRight().toString() : "SMOOTH");
        data.setBackConnection(component.getBack() != null ? component.getBack().toString() : "SMOOTH");
        data.setLeftConnection(component.getLeft() != null ? component.getLeft().toString() : "SMOOTH");
    }

    /**
     * Converte un Color in stringa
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

    /**
     * Metodo per creare CabineData con posizione specifica
     */
    public static CabineData createCabineDataWithPosition(Cabine cabine, int x, int y) {
        CabineData cabineData = (CabineData) createComponentData(cabine);
        if (cabineData != null) {
            cabineData.setX(x);
            cabineData.setY(y);
        }
        return cabineData;
    }
} 