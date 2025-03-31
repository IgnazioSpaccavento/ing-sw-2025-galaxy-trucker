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
 */
public class ComponentLoader {
    private static final Map<String, ConnectionType> abbreviationMap = new HashMap<>();

    static {
        for (ConnectionType type : ConnectionType.values()) {
            abbreviationMap.put(type.getValue(), type);
        }
    }

    /**
     * Loads battery components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return list of battery components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        return batteryComponents;
    }

    /**
     * Loads cargo hold components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return list of cargo hold components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        return cargoHoldComponents;
    }

    /**
     * Loads vital support components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @param alienColor color of the alien for this vital support
     * @return list of vital support components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        return vitalSupportComponents;
    }

    /**
     * Loads cabin components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return list of cabin components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        return cabineComponents;
    }

    /**
     * Loads cannon components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return array with lists of single and double cannon components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        
        return new List<?>[] {singleCannonComponents, doubleCannonComponents};
    }

    /**
     * Loads engine components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return array with lists of single and double engine components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        
        return new List<?>[] {singleEngineComponents, doubleEngineComponents};
    }

    /**
     * Loads structural module components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return list of structural module components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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
            }
        }
        
        return structuralModulesComponents;
    }

    /**
     * Loads shield components from a JSON file.
     * 
     * @param filePath path to the JSON file
     * @return list of shield components
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON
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

                Shield shield = new Shield(top, left, right, bottom, id);
                shieldComponents.add(shield);
            }
        }
        
        return shieldComponents;
    }

    /**
     * Converts a connection type abbreviation string to its corresponding enum value.
     * 
     * @param abbreviation the string abbreviation of the connection type
     * @return the corresponding ConnectionType enum value
     * @throws IllegalArgumentException if the abbreviation is not recognized
     */
    private static ConnectionType getConnectionTypeFromAbbreviation(String abbreviation) {
        ConnectionType type = abbreviationMap.get(abbreviation);
        if (type == null) {
            throw new IllegalArgumentException("Invalid abbreviation: " + abbreviation);
        }
        return type;
    }
} 