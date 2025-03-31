package org.example.GameStartHelpers;

import java.awt.Color;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.Components.VitalSupport;
import org.json.simple.parser.ParseException;

/**
 * Class responsible for setting up the game by loading all components.
 */
public class SetGame {
    private List<Component> allComponents;
    private List<BatteryComponent> batteryComponents;
    private List<CargoHold> cargoHoldComponents;
    private List<VitalSupport> vitalSupportComponents;
    private List<Cabine> cabineComponents;
    private List<SingleCannon> singleCannonComponents;
    private List<DoubleCannon> doubleCannonComponents;
    private List<SingleEngine> singleEngineComponents;
    private List<DoubleEngine> doubleEngineComponents;
    private List<StructuralModules> structuralModulesComponents;
    private List<Shield> shieldComponents;

    /**
     * Initializes a new game setup by loading all components from JSON files.
     * 
     * @throws IOException if there's an error reading the files
     * @throws ParseException if there's an error parsing the JSON
     */
    public SetGame() throws IOException, ParseException {
        allComponents = new ArrayList<>();
        loadAllComponents();
    }

    /**
     * Loads all components from their respective JSON files.
     * 
     * @throws IOException if there's an error reading the files
     * @throws ParseException if there's an error parsing the JSON
     */
    private void loadAllComponents() throws IOException, ParseException {
        // Load battery components
        batteryComponents = ComponentLoader.loadBatteryComponentsFromJson("tiles/battery_tiles.json");
        allComponents.addAll(batteryComponents);
        
        // Load cargo hold components
        cargoHoldComponents = new ArrayList<>();
        cargoHoldComponents.addAll(ComponentLoader.loadCargoHoldComponentsFromJson("tiles/blue_storage_tiles.json"));
        cargoHoldComponents.addAll(ComponentLoader.loadCargoHoldComponentsFromJson("tiles/red_storage_tiles.json"));
        allComponents.addAll(cargoHoldComponents);
        
        // Load vital support components
        vitalSupportComponents = new ArrayList<>();
        vitalSupportComponents.addAll(ComponentLoader.loadVitalSupportComponentsFromJson(
                "tiles/brown_crew_tiles.json", new Color(139, 69, 19)));
        vitalSupportComponents.addAll(ComponentLoader.loadVitalSupportComponentsFromJson(
                "tiles/purple_crew_tiles.json", new Color(128, 0, 128)));
        allComponents.addAll(vitalSupportComponents);
        
        // Load cabin components
        cabineComponents = new ArrayList<>();
        cabineComponents.addAll(ComponentLoader.loadCabineComponentsFromJson("tiles/cabin_tiles.json"));
        cabineComponents.addAll(ComponentLoader.loadCabineComponentsFromJson("tiles/core_tiles.json"));
        allComponents.addAll(cabineComponents);
        
        // Load cannon components
        List<?>[] cannonComponents = ComponentLoader.loadCannonComponentsFromJson("tiles/cannon_tiles.json");
        singleCannonComponents = (List<SingleCannon>) cannonComponents[0];
        doubleCannonComponents = (List<DoubleCannon>) cannonComponents[1];
        allComponents.addAll(singleCannonComponents);
        allComponents.addAll(doubleCannonComponents);
        
        // Load engine components
        List<?>[] engineComponents = ComponentLoader.loadEngineComponentsFromJson("tiles/engine_tiles.json");
        singleEngineComponents = (List<SingleEngine>) engineComponents[0];
        doubleEngineComponents = (List<DoubleEngine>) engineComponents[1];
        allComponents.addAll(singleEngineComponents);
        allComponents.addAll(doubleEngineComponents);
        
        // Load structural modules
        structuralModulesComponents = ComponentLoader.loadStructuralModulesComponentsFromJson("tiles/structural_tiles.json");
        allComponents.addAll(structuralModulesComponents);
        
        // Load shields
        shieldComponents = ComponentLoader.loadShieldComponentsFromJson("tiles/shield_tiles.json");
        allComponents.addAll(shieldComponents);
    }

    /**
     * Gets all components loaded for the game.
     * 
     * @return list of all components
     */
    public List<Component> getAllComponents() {
        return allComponents;
    }

    /**
     * Gets all battery components.
     * 
     * @return list of battery components
     */
    public List<BatteryComponent> getBatteryComponents() {
        return batteryComponents;
    }

    /**
     * Gets all cargo hold components.
     * 
     * @return list of cargo hold components
     */
    public List<CargoHold> getCargoHoldComponents() {
        return cargoHoldComponents;
    }

    /**
     * Gets all vital support components.
     * 
     * @return list of vital support components
     */
    public List<VitalSupport> getVitalSupportComponents() {
        return vitalSupportComponents;
    }

    /**
     * Gets all cabin components.
     * 
     * @return list of cabin components
     */
    public List<Cabine> getCabineComponents() {
        return cabineComponents;
    }

    /**
     * Gets all single cannon components.
     * 
     * @return list of single cannon components
     */
    public List<SingleCannon> getSingleCannonComponents() {
        return singleCannonComponents;
    }

    /**
     * Gets all double cannon components.
     * 
     * @return list of double cannon components
     */
    public List<DoubleCannon> getDoubleCannonComponents() {
        return doubleCannonComponents;
    }

    /**
     * Gets all single engine components.
     * 
     * @return list of single engine components
     */
    public List<SingleEngine> getSingleEngineComponents() {
        return singleEngineComponents;
    }

    /**
     * Gets all double engine components.
     * 
     * @return list of double engine components
     */
    public List<DoubleEngine> getDoubleEngineComponents() {
        return doubleEngineComponents;
    }

    /**
     * Gets all structural module components.
     * 
     * @return list of structural module components
     */
    public List<StructuralModules> getStructuralModulesComponents() {
        return structuralModulesComponents;
    }

    /**
     * Gets all shield components.
     * 
     * @return list of shield components
     */
    public List<Shield> getShieldComponents() {
        return shieldComponents;
    }

    /**
     * Prints information about all loaded components.
     */
    public void printComponentSummary() {
        System.out.println("Game components loaded successfully:");
        System.out.println("Total components: " + allComponents.size());
        System.out.println("- Battery components: " + batteryComponents.size());
        System.out.println("- Cargo Hold components: " + cargoHoldComponents.size());
        System.out.println("- Vital Support components: " + vitalSupportComponents.size());
        System.out.println("- Cabin components: " + cabineComponents.size());
        System.out.println("- Single Cannon components: " + singleCannonComponents.size());
        System.out.println("- Double Cannon components: " + doubleCannonComponents.size());
        System.out.println("- Single Engine components: " + singleEngineComponents.size());
        System.out.println("- Double Engine components: " + doubleEngineComponents.size());
        System.out.println("- Structural Module components: " + structuralModulesComponents.size());
        System.out.println("- Shield components: " + shieldComponents.size());
    }

    /**
     * Main method to demonstrate the functionality by printing detailed information
     * about all loaded components.
     * 
     * @param args command line arguments (not used)
     */
    public static void main(String[] args) {
        try {
            SetGame game = new SetGame();
            
            // Print battery components
            System.out.println("Loaded " + game.getBatteryComponents().size() + " battery components");
            System.out.println("List of all battery components (" + game.getBatteryComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (BatteryComponent component : game.getBatteryComponents()) {
                System.out.println("ID: " + component.getId() + " - Battery component:");
                System.out.println("  Capacity: " + component.getCapacity());
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print cargo hold components
            System.out.println("Loaded " + game.getCargoHoldComponents().size() + " CargoHold components");
            System.out.println("List of all CargoHold components (" + game.getCargoHoldComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (CargoHold component : game.getCargoHoldComponents()) {
                System.out.println("ID: " + component.getId() + " - CargoHold component:");
                System.out.println("  Capacity: " + component.getSize());
                System.out.println("  Special: " + (component.getSpecial() ? "Yes" : "No"));
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print vital support components
            System.out.println("Loaded " + game.getVitalSupportComponents().size() + " VitalSupport components");
            System.out.println("List of all VitalSupport components (" + game.getVitalSupportComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (VitalSupport component : game.getVitalSupportComponents()) {
                System.out.println("ID: " + component.getId() + " - VitalSupport component:");
                
                // Determine color name based on RGB value
                String colorName = "Unknown";
                Color color = component.getAlienColor();
                if (color.equals(new Color(139, 69, 19))) {
                    colorName = "Brown";
                } else if (color.equals(new Color(128, 0, 128))) {
                    colorName = "Purple";
                }
                
                System.out.println("  Alien color: " + colorName);
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print cabin components
            System.out.println("Loaded " + game.getCabineComponents().size() + " Cabin components");
            System.out.println("List of all Cabin components (" + game.getCabineComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (Cabine component : game.getCabineComponents()) {
                System.out.println("ID: " + component.getId() + " - Cabin component:");
                System.out.println("  Central: " + (component.getIsCentral() ? "Yes" : "No"));
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print single cannon components
            System.out.println("Loaded " + game.getSingleCannonComponents().size() + " SingleCannon components");
            System.out.println("List of all SingleCannon components (" + game.getSingleCannonComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (SingleCannon component : game.getSingleCannonComponents()) {
                System.out.println("ID: " + component.getId() + " - SingleCannon component:");
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print double cannon components
            System.out.println("Loaded " + game.getDoubleCannonComponents().size() + " DoubleCannon components");
            System.out.println("List of all DoubleCannon components (" + game.getDoubleCannonComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (DoubleCannon component : game.getDoubleCannonComponents()) {
                System.out.println("ID: " + component.getId() + " - DoubleCannon component:");
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print single engine components
            System.out.println("Loaded " + game.getSingleEngineComponents().size() + " SingleEngine components");
            System.out.println("List of all SingleEngine components (" + game.getSingleEngineComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (SingleEngine component : game.getSingleEngineComponents()) {
                System.out.println("ID: " + component.getId() + " - SingleEngine component:");
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print double engine components
            System.out.println("Loaded " + game.getDoubleEngineComponents().size() + " DoubleEngine components");
            System.out.println("List of all DoubleEngine components (" + game.getDoubleEngineComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (DoubleEngine component : game.getDoubleEngineComponents()) {
                System.out.println("ID: " + component.getId() + " - DoubleEngine component:");
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print structural module components
            System.out.println("Loaded " + game.getStructuralModulesComponents().size() + " StructuralModules components");
            System.out.println("List of all StructuralModules components (" + game.getStructuralModulesComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (StructuralModules component : game.getStructuralModulesComponents()) {
                System.out.println("ID: " + component.getId() + " - StructuralModules component:");
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
            System.out.println("\n");
            
            // Print shield components
            System.out.println("Loaded " + game.getShieldComponents().size() + " Shield components");
            System.out.println("List of all Shield components (" + game.getShieldComponents().size() + " components):");
            System.out.println("------------------------------------------------------");
            
            for (Shield component : game.getShieldComponents()) {
                System.out.println("ID: " + component.getId() + " - Shield component:");
                System.out.println("  Direction 1: " + component.getDir1());
                System.out.println("  Direction 2: " + component.getDir2());
                System.out.println("  Connectors:");
                System.out.println("    Top: " + component.getFront().name() + " (" + component.getFront().getValue() + ")");
                System.out.println("    Right: " + component.getRight().name() + " (" + component.getRight().getValue() + ")");
                System.out.println("    Bottom: " + component.getBack().name() + " (" + component.getBack().getValue() + ")");
                System.out.println("    Left: " + component.getLeft().name() + " (" + component.getLeft().getValue() + ")");
                System.out.println("------------------------------------------------------");
            }
            
        } catch (IOException | ParseException e) {
            System.err.println("Error loading JSON file: " + e.getMessage());
            e.printStackTrace();
        }
    }
} 