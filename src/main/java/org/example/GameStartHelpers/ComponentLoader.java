package org.example.GameStartHelpers;

import java.awt.Color;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.Components.VitalSupport;
import org.example.EnumerationType.ConnectionType;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 * Utility class for loading game components from JSON files.
 *
 * <p>This class provides static methods to deserialize and instantiate game components
 * from structured JSON data files. It serves as the primary data access layer for the
 * component subsystem of the game, handling the conversion from persisted data to
 * runtime objects.
 *
 * <p>ComponentLoader supports loading various types of ship components:
 * <ul>
 *   <li>Energy components (batteries)
 *   <li>Storage components (cargo holds)
 *   <li>Life support systems (vital support modules)
 *   <li>Habitation modules (cabins and central compartments)
 *   <li>Weapons systems (single and double cannons)
 *   <li>Propulsion systems (single and double engines)
 *   <li>Structural elements (connecting modules)
 *   <li>Defensive systems (shields)
 * </ul>
 *
 * <p>Each loading method reads a specific format of JSON file, extracts the
 * necessary attributes, and constructs the appropriate component objects.
 *
 * <p>The class maintains an internal mapping from string abbreviations to
 * {@link org.example.EnumerationType.ConnectionType} enum values to translate
 * connection configurations from the data format.
 *
 * @see org.example.Components.Component
 * @see org.example.GameStartHelpers.SetGame
 */
public class ComponentLoader {
    /** Maps string abbreviations to their corresponding ConnectionType enum values. */
    private static final Map<String, ConnectionType> abbreviationMap = new HashMap<>();
    
    /** Maps component IDs to their image paths for GUI rendering. */
    private static final Map<Integer, String> componentImagePaths = new HashMap<>();

    /* Initialize the static abbreviation map with all ConnectionType values. */
    static {
        for (ConnectionType type : ConnectionType.values()) {
            abbreviationMap.put(type.getValue(), type);
        }
    }

    /**
     * Gets the image path for a component by its ID.
     *
     * @param componentId the ID of the component
     * @return the image path for the component, or null if not found
     */
    public static String getComponentImagePath(int componentId) {
        return componentImagePaths.get(componentId);
    }

    /**
     * Loads battery components from a JSON file.
     *
     * <p>Battery components are energy sources for the ship, providing power
     * to various systems. Each battery has a specific capacity and connection
     * configuration.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "battery" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>chargeSlotCount - Number of charge slots (capacity)
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing battery component definitions
     * @return list of instantiated battery components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<BatteryComponent> loadBatteryComponentsFromJson(String filePath) throws IOException, ParseException {
        List<BatteryComponent> batteryComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("battery".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int capacity = ((Long) tileObject.get("chargeSlotCount")).intValue();
                int id = ((Long) tileObject.get("id")).intValue();

                BatteryComponent batteryComponent = new BatteryComponent(top, left, right, bottom, id, capacity);
                batteryComponents.add(batteryComponent);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }
        return batteryComponents;
    }

    /**
     * Loads cargo hold components from a JSON file.
     *
     * <p>Cargo hold components provide storage space for goods and resources.
     * They have a specific capacity and may have special properties.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "cargoHold" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>capacity - Maximum storage capacity
     *   <li>isSpecial - Flag indicating if this is a special cargo hold
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing cargo hold component definitions
     * @return list of instantiated cargo hold components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<CargoHold> loadCargoHoldComponentsFromJson(String filePath) throws IOException, ParseException {
        List<CargoHold> cargoHoldComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("cargoHold".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int capacity = ((Long) tileObject.get("capacity")).intValue();
                boolean isSpecial = (Boolean) tileObject.get("isSpecial");
                int id = ((Long) tileObject.get("id")).intValue();

                CargoHold cargoHold = new CargoHold(top, left, right, bottom, id, isSpecial, capacity);
                cargoHoldComponents.add(cargoHold);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }
        return cargoHoldComponents;
    }

    /**
     * Loads vital support components from a JSON file.
     *
     * <p>Vital support components provide life support for the crew, with different
     * types potentially supporting different alien species (represented by color).
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "brownAlien" or "purpleAlien" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing vital support component definitions
     * @param alienColor color associated with the alien species supported by these components
     * @return list of instantiated vital support components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<VitalSupport> loadVitalSupportComponentsFromJson(String filePath, Color alienColor) throws IOException, ParseException {
        List<VitalSupport> vitalSupportComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            // Check for both "brownAlien" and "purpleAlien"
            if ("brownAlien".equals(tileObject.get("@type")) || "purpleAlien".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int id = ((Long) tileObject.get("id")).intValue();

                VitalSupport vitalSupport = new VitalSupport(top, left, right, bottom, id, alienColor);
                vitalSupportComponents.add(vitalSupport);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }
        return vitalSupportComponents;
    }

    /**
     * Loads cabin components from a JSON file.
     *
     * <p>Cabin components provide living quarters for the crew. Some cabins
     * may be designated as central (core) compartments.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "cabin" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>isCentral - Flag indicating if this is a central cabin/core
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing cabin component definitions
     * @return list of instantiated cabin components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Cabine> loadCabineComponentsFromJson(String filePath) throws IOException, ParseException {
        List<Cabine> cabineComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("cabin".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                boolean isCentral = (Boolean) tileObject.get("isCentral");
                int id = ((Long) tileObject.get("id")).intValue();

                Cabine cabine = new Cabine(top, left, right, bottom, id, isCentral);
                cabineComponents.add(cabine);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }
        return cabineComponents;
    }

    /**
     * Loads cannon components from a JSON file.
     *
     * <p>Cannon components provide offensive capabilities. This method handles both
     * single and double cannons, which are differentiated by their power requirements
     * and effectiveness.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "cannon" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>isDouble - Value of 1 indicates a double cannon, 0 indicates a single cannon
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing cannon component definitions
     * @return array containing two lists: single cannon components at index 0 and double cannon components at index 1
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<?>[] loadCannonComponentsFromJson(String filePath) throws IOException, ParseException {
        List<SingleCannon> singleCannonComponents = new ArrayList<>();
        List<DoubleCannon> doubleCannonComponents = new ArrayList<>();

        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("cannon".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int id = ((Long) tileObject.get("id")).intValue();
                boolean isDouble = ((Long) tileObject.get("isDouble")).intValue() == 1;

                if (isDouble) {
                    DoubleCannon doubleCannon = new DoubleCannon(top, left, right, bottom, id);
                    doubleCannonComponents.add(doubleCannon);
                } else {
                    SingleCannon singleCannon = new SingleCannon(top, left, right, bottom, id);
                    singleCannonComponents.add(singleCannon);
                }

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }

        return new List<?>[] {singleCannonComponents, doubleCannonComponents};
    }

    /**
     * Loads engine components from a JSON file.
     *
     * <p>Engine components provide propulsion capabilities. This method handles both
     * single and double engines, which are differentiated by their power requirements
     * and thrust output.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "engine" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>isDouble - Value of 1 indicates a double engine, 0 indicates a single engine
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing engine component definitions
     * @return array containing two lists: single engine components at index 0 and double engine components at index 1
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<?>[] loadEngineComponentsFromJson(String filePath) throws IOException, ParseException {
        List<SingleEngine> singleEngineComponents = new ArrayList<>();
        List<DoubleEngine> doubleEngineComponents = new ArrayList<>();

        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("engine".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int id = ((Long) tileObject.get("id")).intValue();
                boolean isDouble = ((Long) tileObject.get("isDouble")).intValue() == 1;

                if (isDouble) {
                    DoubleEngine doubleEngine = new DoubleEngine(top, left, right, bottom, id);
                    doubleEngineComponents.add(doubleEngine);
                } else {
                    SingleEngine singleEngine = new SingleEngine(top, left, right, bottom, id);
                    singleEngineComponents.add(singleEngine);
                }

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }

        return new List<?>[] {singleEngineComponents, doubleEngineComponents};
    }

    /**
     * Loads structural module components from a JSON file.
     *
     * <p>Structural modules form the framework of the ship, providing
     * connective elements between other functional components.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "structural" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing structural module component definitions
     * @return list of instantiated structural module components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<StructuralModules> loadStructuralModulesComponentsFromJson(String filePath) throws IOException, ParseException {
        List<StructuralModules> structuralModulesComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("structural".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int id = ((Long) tileObject.get("id")).intValue();

                StructuralModules structuralModules = new StructuralModules(top, left, right, bottom, id);
                structuralModulesComponents.add(structuralModules);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }
        return structuralModulesComponents;
    }

    /**
     * Loads shield components from a JSON file.
     *
     * <p>Shield components provide defensive capabilities, protecting the ship
     * from various hazards and attacks.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>@type - Must be "shield" to be processed
     *   <li>topConnector, rightConnector, bottomConnector, leftConnector - Connection types
     *   <li>id - Unique identifier for the component
     *   <li>imagePath - Path to the component's image file
     * </ul>
     *
     * @param filePath path to the JSON file containing shield component definitions
     * @return list of instantiated shield components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Shield> loadShieldComponentsFromJson(String filePath) throws IOException, ParseException {
        List<Shield> shieldComponents = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject tileObject = (JSONObject) obj;

            if ("shield".equals(tileObject.get("@type"))) {
                ConnectionType top = getConnectionTypeFromAbbreviation((String) tileObject.get("topConnector"));
                ConnectionType right = getConnectionTypeFromAbbreviation((String) tileObject.get("rightConnector"));
                ConnectionType bottom = getConnectionTypeFromAbbreviation((String) tileObject.get("bottomConnector"));
                ConnectionType left = getConnectionTypeFromAbbreviation((String) tileObject.get("leftConnector"));

                int id = ((Long) tileObject.get("id")).intValue();

                //Shield shield = new Shield(top, left, right, bottom, id);
                //shieldComponents.add(shield);

                // Store the image path for GUI rendering
                String imagePath = (String) tileObject.get("imagePath");
                if (imagePath != null) {
                    componentImagePaths.put(id, imagePath);
                }
            }
        }

        return shieldComponents;
    }

    /**
     * Converts a string abbreviation to its corresponding ConnectionType enum value.
     *
     * @param abbreviation the string abbreviation to convert
     * @return the corresponding ConnectionType, or SMOOTH if not found
     */
    private static ConnectionType getConnectionTypeFromAbbreviation(String abbreviation) {
        if (abbreviation == null || abbreviation.trim().isEmpty()) {
            return ConnectionType.SMOOTH;
        }
        return abbreviationMap.getOrDefault(abbreviation, ConnectionType.SMOOTH);
    }
} 