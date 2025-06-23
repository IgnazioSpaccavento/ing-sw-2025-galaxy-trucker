package org.example.GameStartHelpers;

import java.awt.Color;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.Epidemic;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.AdventureCard.MeteorSwarm;
import org.example.AdventureCard.OpenSpace;
import org.example.AdventureCard.Pirates;
import org.example.AdventureCard.Planets;
import org.example.AdventureCard.Slavers;
import org.example.AdventureCard.Smugglers;
import org.example.AdventureCard.StarDust;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

/**
 * Utility class for loading game cards from JSON files.
 *
 * <p>This class provides static methods to deserialize and instantiate adventure cards
 * from structured JSON data files. It serves as the primary data access layer for the
 * card subsystem of the game, handling the conversion from persisted data to
 * runtime objects.
 *
 * <p>CardLoader supports loading various types of adventure cards:
 * <ul>
 *   <li>Exploration cards (Abandoned Ships, Abandoned Stations)
 *   <li>Hazard cards (Epidemics, Meteor Swarms)
 *   <li>Space cards (Open Space, Star Dust)
 *   <li>Encounter cards (Pirates, Slavers, Smugglers)
 *   <li>Resource cards (Planets)
 *   <li>Special cards (Combat Zones)
 * </ul>
 *
 * <p>Each loading method reads a specific format of JSON file, extracts the
 * necessary attributes, and constructs the appropriate card objects.
 *
 * <p>Some card types are provided with overloaded methods that accept a Game
 * instance parameter to associate the cards with the current game context.
 *
 * @see org.example.Game
 * @see org.example.AdventureCard.AdventureCard
 */
public class CardLoader {

    /** Maps component IDs to their image paths for GUI rendering. */
    private static final Map<Integer, String> componentImagePaths = new HashMap<>();

    /** Maps card IDs to their image paths for GUI rendering. */
    private static final Map<Integer, String> cardImagePaths = new HashMap<>();

    /** Maps card names to their IDs for easy lookup. */
    private static final Map<String, Integer> cardNameToId = new HashMap<>();

    /**
     * Gets the image path for a card by its ID.
     *
     * @param cardId the ID of the card
     * @return the image path for the card, or null if not found
     */
    public static String getCardImagePath(int cardId) {
        return cardImagePaths.get(cardId);
    }

    /**
     * Gets the ID for a card by its name.
     *
     * @param cardName the name of the card
     * @return the ID of the card, or null if not found
     */
    public static Integer getCardIdByName(String cardName) {
        return cardNameToId.get(cardName);
    }

    static {
        try {
            loadAbandonedShipCardsFromJson("cards/abandonedShip.json");
            loadAbandonedStationCardsFromJson("cards/abandonedStation.json");
            loadCombatZoneCardsFromJson("cards/combatZone.json");
            loadEpidemicCardsFromJson("cards/epidemic.json");
            loadMeteorSwarmCardsFromJson("cards/meteorSwarm.json");
            loadOpenSpaceCardsFromJson("cards/openSpace.json");
            loadPiratesCardsFromJson("cards/pirates.json");
            loadPlanetsCardsFromJson("cards/planets.json");
            loadSlaversCardsFromJson("cards/slavers.json");
            loadSmugglersCardsFromJson("cards/smugglers.json");
            loadStarDustCardsFromJson("cards/stardust.json");
        } catch (IOException | ParseException e) {
            System.err.println("Failed to load card data on client side.");
            e.printStackTrace();
        }
    }

    /**
     * Loads AbandonedShip cards from a JSON file without initializing the Game reference.
     * The Game reference will need to be set later when the card is played.
     *
     * <p>Abandoned Ship cards represent derelict vessels that players can explore for
     * astronauts and credits. Each card has a time cost (days) and rewards.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>numAstronaut - Number of astronauts that can be rescued
     *   <li>credit - Number of credits that can be obtained
     *   <li>days - Number of days required to explore the ship
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing abandoned ship card definitions
     * @return list of instantiated abandoned ship cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<AbandonedShip> loadAbandonedShipCardsFromJson(String filePath) throws IOException, ParseException {
        List<AbandonedShip> abandonedShipCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int numAstronaut = ((Long) cardObject.get("numAstronaut")).intValue();
            int credit = ((Long) cardObject.get("credit")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            AbandonedShip abandonedShip = new AbandonedShip(numAstronaut, credit, days, id, level);
            abandonedShipCards.add(abandonedShip);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return abandonedShipCards;
    }

    /**
     * Loads AbandonedShip cards from a JSON file with a reference to the Game instance.
     *
     * <p>Abandoned Ship cards represent derelict vessels that players can explore for
     * astronauts and credits. Each card has a time cost (days) and rewards.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>numAstronaut - Number of astronauts that can be rescued
     *   <li>credit - Number of credits that can be obtained
     *   <li>days - Number of days required to explore the ship
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing abandoned ship card definitions
     * @param game instance of the Game class to associate with the loaded cards
     * @return list of instantiated abandoned ship cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<AbandonedShip> loadAbandonedShipCardsFromJson(String filePath, Game game) throws IOException, ParseException {
        List<AbandonedShip> abandonedShipCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int numAstronaut = ((Long) cardObject.get("numAstronaut")).intValue();
            int credit = ((Long) cardObject.get("credit")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            AbandonedShip abandonedShip = new AbandonedShip(numAstronaut, credit, days, id, level);
            // Imposta il riferimento al gioco quando la carta viene giocata con playCard(game)
            abandonedShipCards.add(abandonedShip);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return abandonedShipCards;
    }

    /**
     * Loads AbandonedStation cards from a JSON file without initializing the Game reference.
     * The Game reference will need to be set later when the card is played.
     *
     * <p>Abandoned Station cards represent derelict space stations that players can explore
     * for astronauts and cargo. Each card has a time cost (days) and rewards.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>numAstronaut - Number of astronauts that can be rescued
     *   <li>days - Number of days required to explore the station
     *   <li>cargo - Array of color names representing cargo types available
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing abandoned station card definitions
     * @return list of instantiated abandoned station cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<AbandonedStation> loadAbandonedStationCardsFromJson(String filePath) throws IOException, ParseException {
        List<AbandonedStation> abandonedStationCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int numAstronaut = ((Long) cardObject.get("numAstronaut")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            // Caricamento dell'array di cargo colors
            JSONArray cargosArray = (JSONArray) cardObject.get("cargo");
            List<Color> cargos = new ArrayList<>();

            for (Object cargoObj : cargosArray) {
                String colorName = (String) cargoObj;

                // Converti la stringa del colore in un oggetto Color
                Color color = null;
                switch (colorName) {
                    case "RED":
                        color = Color.RED;
                        break;
                    case "GREEN":
                        color = Color.GREEN;
                        break;
                    case "YELLOW":
                        color = Color.YELLOW;
                        break;
                    // Aggiungi altri colori se necessario
                }

                if (color != null) {
                    cargos.add(color);
                }
            }

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            AbandonedStation abandonedStation = new AbandonedStation(numAstronaut, days, cargos, id, level);
            abandonedStationCards.add(abandonedStation);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return abandonedStationCards;
    }

    /**
     * Loads AbandonedStation cards from a JSON file with a reference to the Game instance.
     *
     * <p>Abandoned Station cards represent derelict space stations that players can explore
     * for astronauts and cargo. Each card has a time cost (days) and rewards.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>numAstronaut - Number of astronauts that can be rescued
     *   <li>days - Number of days required to explore the station
     *   <li>cargo - Array of color names representing cargo types available
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing abandoned station card definitions
     * @param game instance of the Game class to associate with the loaded cards
     * @return list of instantiated abandoned station cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<AbandonedStation> loadAbandonedStationCardsFromJson(String filePath, Game game) throws IOException, ParseException {
        List<AbandonedStation> abandonedStationCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int numAstronaut = ((Long) cardObject.get("numAstronaut")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            // Caricamento dell'array di cargo colors
            JSONArray cargosArray = (JSONArray) cardObject.get("cargo");
            List<Color> cargos = new ArrayList<>();

            for (Object cargoObj : cargosArray) {
                String colorName = (String) cargoObj;

                // Converti la stringa del colore in un oggetto Color
                Color color = null;
                switch (colorName) {
                    case "RED":
                        color = Color.RED;
                        break;
                    case "GREEN":
                        color = Color.GREEN;
                        break;
                    case "YELLOW":
                        color = Color.YELLOW;
                        break;
                    // Aggiungi altri colori se necessario
                }

                if (color != null) {
                    cargos.add(color);
                }
            }

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            AbandonedStation abandonedStation = new AbandonedStation(numAstronaut, days, cargos, id, level);
            // Imposta il riferimento al gioco quando la carta viene giocata con playCard(game)
            abandonedStationCards.add(abandonedStation);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return abandonedStationCards;
    }

    /**
     * Loads Epidemic cards from a JSON file.
     *
     * <p>Epidemic cards represent disease outbreaks that affect the crew.
     * These cards typically have negative effects on the player's astronauts.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing epidemic card definitions
     * @return list of instantiated epidemic cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Epidemic> loadEpidemicCardsFromJson(String filePath) throws IOException, ParseException {
        List<Epidemic> epidemicCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            Epidemic epidemic = new Epidemic(id, level);
            epidemicCards.add(epidemic);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return epidemicCards;
    }

    /**
     * Loads OpenSpace cards from a JSON file.
     *
     * <p>OpenSpace cards represent empty regions of space with no notable
     * features or encounters. These cards typically have minimal or no effect.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing open space card definitions
     * @return list of instantiated open space cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<OpenSpace> loadOpenSpaceCardsFromJson(String filePath) throws IOException, ParseException {
        List<OpenSpace> openSpaceCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            OpenSpace openSpace = new OpenSpace(id, level);
            openSpaceCards.add(openSpace);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return openSpaceCards;
    }

    /**
     * Loads MeteorSwarm cards from a JSON file.
     *
     * <p>MeteorSwarm cards represent dangerous clusters of space debris
     * that can damage the ship. Each card defines a set of meteors with
     * specific directions and sizes.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>meteor - Array of meteor objects, each containing:
     *     <ul>
     *       <li>direction - Integer representing the direction (mapped to Direction enum)
     *       <li>dimension - Integer representing the size (0 for SMALL, other values for BIG)
     *     </ul>
     * </ul>
     *
     * @param filePath path to the JSON file containing meteor swarm card definitions
     * @return list of instantiated meteor swarm cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<MeteorSwarm> loadMeteorSwarmCardsFromJson(String filePath) throws IOException, ParseException {
        List<MeteorSwarm> meteorSwarmCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            // Caricamento dell'array di meteore
            JSONArray meteorsArray = (JSONArray) cardObject.get("meteor");
            Deque<Meteor> meteors = new ArrayDeque<>();

            for (Object meteorObj : meteorsArray) {
                JSONObject meteorObject = (JSONObject) meteorObj;

                int direction = ((Long) meteorObject.get("direction")).intValue();
                int dimension = ((Long) meteorObject.get("dimension")).intValue();

                // Converti i valori numerici in enum
                Direction dir = Direction.values()[direction];
                Dimension dim = dimension == 0 ? Dimension.SMALL : Dimension.BIG;

                Meteor meteor = new Meteor(dir, dim);
                meteors.add(meteor);
            }

            MeteorSwarm meteorSwarm = new MeteorSwarm(meteors, id, level);
            meteorSwarmCards.add(meteorSwarm);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return meteorSwarmCards;
    }

    /**
     * Loads Planets cards from a JSON file.
     *
     * <p>Planets cards represent celestial bodies that players can visit to trade
     * cargo. Each planet has specific cargo requirements and preferences.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>days - Number of days required to visit the planets
     *   <li>planets - Array of planet objects, each containing:
     *     <ul>
     *       <li>Array of color names representing cargo types accepted by the planet
     *     </ul>
     * </ul>
     *
     * @param filePath path to the JSON file containing planets card definitions
     * @return list of instantiated planets cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Planets> loadPlanetsCardsFromJson(String filePath) throws IOException, ParseException {
        List<Planets> planetsCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            // Caricamento dell'array di pianeti con cargo
            JSONArray planetsArray = (JSONArray) cardObject.get("planets");
            List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();

            for (Object planetObj : planetsArray) {
                JSONArray planetCargos = (JSONArray) planetObj;
                HashMap<Color, Integer> cargoCounts = new HashMap<>();

                for (Object cargoObj : planetCargos) {
                    String colorName = (String) cargoObj;

                    Color color = null;
                    switch (colorName) {
                        case "RED":
                            color = Color.RED;
                            break;
                        case "GREEN":
                            color = Color.GREEN;
                            break;
                        case "YELLOW":
                            color = Color.YELLOW;
                            break;
                        case "BLUE":
                            color = Color.BLUE;
                            break;
                        // Aggiungi altri colori se necessario
                    }

                    if (color != null) {
                        cargoCounts.put(color, cargoCounts.getOrDefault(color, 0) + 1);
                    }
                }

                cargoForPlanet.add(cargoCounts);
            }

            Planets planets = new Planets(cargoForPlanet.size(), days, cargoForPlanet, id, level);
            planetsCards.add(planets);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return planetsCards;
    }

    /**
     * Loads Pirates cards from a JSON file.
     *
     * <p>Pirates cards represent hostile ships that attack the player.
     * They have specific cannon power, potential reward (credits), and
     * attack patterns defined by cannon fire directions.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>cannonPower - The cannon strength of the pirate ship
     *   <li>credit - Number of credits that can be obtained by defeating the pirates
     *   <li>days - Number of days the encounter lasts
     *   <li>cannonFire - Array of cannon fire objects, each containing:
     *     <ul>
     *       <li>direction - Integer representing the direction (mapped to Direction enum)
     *       <li>dimension - Integer representing the size (0 for SMALL, other values for BIG)
     *     </ul>
     * </ul>
     *
     * @param filePath path to the JSON file containing pirates card definitions
     * @return list of instantiated pirates cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Pirates> loadPiratesCardsFromJson(String filePath) throws IOException, ParseException {
        List<Pirates> piratesCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();
            int cannonPower = ((Long) cardObject.get("cannonPower")).intValue();
            int credit = ((Long) cardObject.get("credit")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();

            // Caricamento dell'array di cannon fire
            JSONArray cannonFireArray = (JSONArray) cardObject.get("cannonFire");
            List<CannonFire> cannonFires = new ArrayList<>();

            for (Object fireObj : cannonFireArray) {
                JSONObject fireObject = (JSONObject) fireObj;

                int direction = ((Long) fireObject.get("direction")).intValue();
                int dimension = ((Long) fireObject.get("dimension")).intValue();

                // Converti i valori numerici in enum
                Direction dir = Direction.values()[direction];
                Dimension dim = dimension == 0 ? Dimension.SMALL : Dimension.BIG;

                CannonFire cannonFire = new CannonFire(dir, dim);
                cannonFires.add(cannonFire);
            }

            Pirates pirates = new Pirates(cannonPower, credit, cannonFires, days, id, level);
            piratesCards.add(pirates);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return piratesCards;
    }

    /**
     * Loads Slavers cards from a JSON file.
     *
     * <p>Slavers cards represent hostile ships that capture crew members.
     * They have specific cannon power, potential losses (astronauts),
     * and potential rewards (credits).
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>astronauts - Number of astronauts at risk
     *   <li>days - Number of days the encounter lasts
     *   <li>credit - Number of credits that can be obtained by defeating the slavers
     *   <li>cannonPower - The cannon strength of the slaver ship
     * </ul>
     *
     * @param filePath path to the JSON file containing slavers card definitions
     * @return list of instantiated slavers cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Slavers> loadSlaversCardsFromJson(String filePath) throws IOException, ParseException {
        List<Slavers> slaversCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();
            int astronauts = ((Long) cardObject.get("astronauts")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();
            int credit = ((Long) cardObject.get("credit")).intValue();
            int cannonPower = ((Long) cardObject.get("cannonPower")).intValue();

            Slavers slavers = new Slavers(astronauts, days, credit, cannonPower, id, level);
            slaversCards.add(slavers);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return slaversCards;
    }

    /**
     * Loads Smugglers cards from a JSON file.
     *
     * <p>Smugglers cards represent encounters with illegal traders
     * who may steal cargo or offer trades. They have specific cannon power
     * and potential cargo losses or types.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>cargoLost - Number of cargo units at risk
     *   <li>days - Number of days the encounter lasts
     *   <li>cannonPower - The cannon strength of the smuggler ship
     *   <li>cargo - Array of color names representing cargo types involved
     * </ul>
     *
     * @param filePath path to the JSON file containing smugglers card definitions
     * @return list of instantiated smugglers cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<Smugglers> loadSmugglersCardsFromJson(String filePath) throws IOException, ParseException {
        List<Smugglers> smugglersCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();
            int cargoLost = ((Long) cardObject.get("cargoLost")).intValue();
            int days = ((Long) cardObject.get("days")).intValue();
            int cannonPower = ((Long) cardObject.get("cannonPower")).intValue();

            // Caricamento dell'array di cargo colors
            JSONArray cargoArray = (JSONArray) cardObject.get("cargo");
            List<Color> cargo = new ArrayList<>();

            for (Object cargoObj : cargoArray) {
                String colorName = (String) cargoObj;

                // Converti la stringa del colore in un oggetto Color
                Color color = null;
                switch (colorName) {
                    case "RED":
                        color = Color.RED;
                        break;
                    case "GREEN":
                        color = Color.GREEN;
                        break;
                    case "YELLOW":
                        color = Color.YELLOW;
                        break;
                    case "BLUE":
                        color = Color.BLUE;
                        break;
                    // Aggiungi altri colori se necessario
                }

                if (color != null) {
                    cargo.add(color);
                }
            }

            Smugglers smugglers = new Smugglers(cargoLost, days, cargo, cannonPower, id, level);
            smugglersCards.add(smugglers);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return smugglersCards;
    }

    /**
     * Loads StarDust cards from a JSON file.
     *
     * <p>StarDust cards represent cosmic phenomena that can
     * affect the ship's systems or navigation.
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     * </ul>
     *
     * @param filePath path to the JSON file containing star dust card definitions
     * @return list of instantiated star dust cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<StarDust> loadStarDustCardsFromJson(String filePath) throws IOException, ParseException {
        List<StarDust> starDustCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            StarDust starDust = new StarDust(id, level);
            starDustCards.add(starDust);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return starDustCards;
    }

    /**
     * Loads CombatZone cards from a JSON file.
     *
     * <p>CombatZone cards represent special encounter areas with multiple
     * conditions and effects. Each zone has a cause (requirement) and effect (result).
     *
     * <p>The JSON structure is expected to contain:
     * <ul>
     *   <li>id - Unique identifier for the card
     *   <li>level - Difficulty level of the card
     *   <li>zoneOne, zoneTwo, zoneThree - Objects representing each combat zone, each containing:
     *     <ul>
     *       <li>cause - String representing the requirement type (mapped to Cause enum)
     *       <li>effect - String representing the effect type (mapped to Effect enum)
     *       <li>CannonFire - Optional array of cannon fire objects (if effect is CANNONFIRE), each containing:
     *         <ul>
     *           <li>direction - Integer representing the direction (mapped to Direction enum)
     *           <li>dimension - Integer representing the size (0 for SMALL, other values for BIG)
     *         </ul>
     *     </ul>
     * </ul>
     *
     * @param filePath path to the JSON file containing combat zone card definitions
     * @return list of instantiated combat zone cards
     * @throws IOException if there's an error reading the file
     * @throws ParseException if there's an error parsing the JSON structure
     */
    public static List<CombatZone> loadCombatZoneCardsFromJson(String filePath) throws IOException, ParseException {
        List<CombatZone> combatZoneCards = new ArrayList<>();
        JSONParser parser = new JSONParser();

        JSONArray jsonArray = (JSONArray) parser.parse(new FileReader(filePath));

        for (Object obj : jsonArray) {
            JSONObject cardObject = (JSONObject) obj;

            int id = ((Long) cardObject.get("id")).intValue();
            int level = ((Long) cardObject.get("level")).intValue();

            // Parse Zone One
            JSONObject zoneOneObj = (JSONObject) cardObject.get("zoneOne");
            String zoneOneCauseStr = (String) zoneOneObj.get("cause");
            String zoneOneEffectStr = (String) zoneOneObj.get("effect");
            int days = 0;
            if (zoneOneObj.containsKey("days")) {
                days = ((Long) zoneOneObj.get("days")).intValue();
            }

            // Parse Zone Two
            JSONObject zoneTwoObj = (JSONObject) cardObject.get("zoneTwo");
            String zoneTwoCauseStr = (String) zoneTwoObj.get("cause");
            String zoneTwoEffectStr = (String) zoneTwoObj.get("effect");
            int numZoneTwo = 0;
            if (zoneTwoObj.containsKey("numZoneTwo")) {
                numZoneTwo = ((Long) zoneTwoObj.get("numZoneTwo")).intValue();
            }

            // Parse Zone Three
            JSONObject zoneThreeObj = (JSONObject) cardObject.get("zoneThree");
            String zoneThreeCauseStr = (String) zoneThreeObj.get("cause");
            String zoneThreeEffectStr = (String) zoneThreeObj.get("effect");

            // Convert strings to enum values
            CombatZone.Cause zoneOneCause = getCauseFromString(zoneOneCauseStr);
            CombatZone.Effect zoneOneEffect = getEffectFromString(zoneOneEffectStr);
            CombatZone.Cause zoneTwoCause = getCauseFromString(zoneTwoCauseStr);
            CombatZone.Effect zoneTwoEffect = getEffectFromString(zoneTwoEffectStr);
            CombatZone.Cause zoneThreeCause = getCauseFromString(zoneThreeCauseStr);
            CombatZone.Effect zoneThreeEffect = getEffectFromString(zoneThreeEffectStr);

            // Parse cannon fires if present
            List<CannonFire> cannonFires = null;
            if (zoneThreeEffect == CombatZone.Effect.CANNONFIRE) {
                cannonFires = new ArrayList<>();
                JSONArray cannonFireArray = (JSONArray) zoneThreeObj.get("CannonFire");

                if (cannonFireArray != null) {
                    for (Object fireObj : cannonFireArray) {
                        JSONObject fireObject = (JSONObject) fireObj;

                        int direction = ((Long) fireObject.get("direction")).intValue();
                        int dimension = ((Long) fireObject.get("dimension")).intValue();

                        // Convert numeric values to enums
                        Direction dir = Direction.values()[direction];
                        Dimension dim = dimension == 0 ? Dimension.SMALL : Dimension.BIG;

                        CannonFire cannonFire = new CannonFire(dir, dim);
                        cannonFires.add(cannonFire);
                    }
                }
            }

            // Create the CombatZone card with the new constructor that supports days and numZoneTwo
            CombatZone combatZone = new CombatZone(id, level,
                    zoneOneCause, zoneOneEffect, days,
                    zoneTwoCause, zoneTwoEffect, numZoneTwo,
                    zoneThreeCause, zoneThreeEffect,
                    cannonFires);
            combatZoneCards.add(combatZone);

            // Store the image path and name-to-ID mapping for GUI rendering
            String imagePath = (String) cardObject.get("imagePath");
            String cardName = (String) cardObject.get("name");
            if (imagePath != null) {
                cardImagePaths.put(id, imagePath);
            }
            if (cardName != null) {
                cardNameToId.put(cardName, id);
            }
        }

        return combatZoneCards;
    }

    /**
     * Helper method to convert string to CombatZone.Cause enum.
     *
     * <p>Maps standardized string representations to the corresponding enum values
     * for combat zone causes.
     *
     * @param causeStr string representation of the cause
     * @return the corresponding CombatZone.Cause enum value
     * @throws IllegalArgumentException if the string doesn't match any known cause
     */
    private static CombatZone.Cause getCauseFromString(String causeStr) {
        switch (causeStr.toUpperCase()) {
            case "ASTRONAUT":
                return CombatZone.Cause.ASTRONAUT;
            case "CANNON":
                return CombatZone.Cause.CANNON;
            case "ENGINE":
                return CombatZone.Cause.ENGINE;
            default:
                throw new IllegalArgumentException("Unknown cause: " + causeStr);
        }
    }

    /**
     * Helper method to convert string to CombatZone.Effect enum.
     *
     * <p>Maps standardized string representations to the corresponding enum values
     * for combat zone effects.
     *
     * @param effectStr string representation of the effect
     * @return the corresponding CombatZone.Effect enum value
     * @throws IllegalArgumentException if the string doesn't match any known effect
     */
    private static CombatZone.Effect getEffectFromString(String effectStr) {
        switch (effectStr.toUpperCase()) {
            case "DAY":
                return CombatZone.Effect.DAY;
            case "ASTRONAUT":
                return CombatZone.Effect.ASTRONAUT;
            case "CARGO":
                return CombatZone.Effect.CARGO;
            case "CANNONFIRE":
                return CombatZone.Effect.CANNONFIRE;
            default:
                throw new IllegalArgumentException("Unknown effect: " + effectStr);
        }
    }
} 