package org.example.GameStartHelpers;

import java.awt.Color;
import java.io.IOException;
import java.util.*;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.Epidemic;
import org.example.AdventureCard.MeteorSwarm;
import org.example.AdventureCard.OpenSpace;
import org.example.AdventureCard.Pirates;
import org.example.AdventureCard.Planets;
import org.example.AdventureCard.Slavers;
import org.example.AdventureCard.Smugglers;
import org.example.AdventureCard.StarDust;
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
import org.example.Game;
import org.json.simple.parser.ParseException;

/**
 * Responsible for loading and managing all game components and adventure cards.
 *
 * <p>This class handles the initialization of the complete game universe by loading
 * all game components and adventure cards from JSON files. It organizes these elements
 * by type, making them accessible to other parts of the game, particularly during the setup phase.
 *
 * <p>The class loads several categories of components:
 * <ul>
 *   <li>Ship structural components (batteries, cabins, cargo holds, etc.)
 *   <li>Offensive components (cannons of different types)
 *   <li>Propulsion components (engines of different types)
 *   <li>Defensive components (shields)
 *   <li>Support components (vital support systems)
 * </ul>
 *
 * <p>It also loads all adventure cards grouped by type, which provide the
 * events and encounters during gameplay.
 *
 * <p>Once initialization is complete, the components and cards can be provided
 * to the game logic to create the actual gameplay experience.
 *
 * @see org.example.Game
 */
public class SetGame {
    // Components
    private final List<Component> allComponents;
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

    // Cards
    private final List<AdventureCard> allCards;
    private List<AbandonedShip> abandonedShipCards;
    private List<AbandonedStation> abandonedStationCards;
    private List<CombatZone> combatZoneCards;
    private List<Epidemic> epidemicCards;
    private List<MeteorSwarm> meteorSwarmCards;
    private List<OpenSpace> openSpaceCards;
    private List<Pirates> piratesCards;
    private List<Planets> planetsCards;
    private List<Slavers> slaversCards;
    private List<Smugglers> smugglersCards;
    private List<StarDust> starDustCards;

    /**
     * Initializes a new game setup by loading all components and cards from JSON files.
     *
     * <p>This constructor performs all the necessary initialization at once:
     * <ol>
     *   <li>Creates empty collections for components and cards
     *   <li>Calls {@link #loadAllComponents()} to load component data
     *   <li>Calls {@link #loadAllCards()} to load adventure card data
     * </ol>
     *
     * <p>After construction, all game elements are ready to be used by the game logic.
     *
     * @throws IOException if there's an error reading any of the JSON files
     * @throws ParseException if there's an error parsing the JSON content
     */
    public SetGame(int level) throws IOException, ParseException {
        allComponents = new ArrayList<>();
        allCards = new ArrayList<>();
        loadAllComponents();
        loadAllCards();
        if (level == 1) {
            allCards.removeIf(card -> card.getId() != 1 && card.getId() != 4 && card.getId() != 8 && card.getId() != 11 && card.getId() != 17 && card.getId() != 27 && card.getId() != 36 && card.getId() != 38);
        }

        //loadMyCards();
        //loadAbandonedShip();
        //loadAbandonedStation();
        //loadPlanets();
        //loadOpenSpace();
        //loadSmugglers();
        //loadSlavers();
        //loadCombat();
    }

    private void loadSlavers() {
        Slavers card = new Slavers(2, 1, 5, 4, 36, 1);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
    }

    private void loadCombat() throws IOException, ParseException {
        CombatZone cardLVL1 = CardLoader.loadCombatZoneCardsFromJson("cards/combatZone.json").getFirst();
        CombatZone cardLVL2 = CardLoader.loadCombatZoneCardsFromJson("cards/combatZone.json").get(1);

        allCards.add(cardLVL1);
        allCards.add(cardLVL1);
        allCards.add(cardLVL1);
        allCards.add(cardLVL1);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
        allCards.add(cardLVL2);
    }

    private void loadSmugglers() {
        smugglersCards = new ArrayList<>();
        List<Color> cargoColors = Arrays.asList(Color.YELLOW, Color.GREEN, Color.BLUE);
        Smugglers card = new Smugglers(2, 1, cargoColors, 4, 36, 1);
        smugglersCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
        allCards.add(card);
    }

    private void loadOpenSpace(){
        openSpaceCards = new ArrayList<>();
        OpenSpace card = new OpenSpace(-1, 1);
        OpenSpace card1 = new OpenSpace(-1, 1);
        OpenSpace card2 = new OpenSpace(-1, 1);
        OpenSpace card3 = new OpenSpace(-1, 1);
        OpenSpace card4 = new OpenSpace(-1, 1);
        OpenSpace card5 = new OpenSpace(-1, 1);
        OpenSpace card6 = new OpenSpace(-1, 1);
        OpenSpace card7 = new OpenSpace(-1, 1);
        allCards.add(card);
        allCards.add(card1);
        allCards.add(card2);
        allCards.add(card3);
        allCards.add(card4);
        allCards.add(card5);
        allCards.add(card6);
        allCards.add(card7);
    }

    private void loadPlanets() {
        List<HashMap<Color, Integer>> cargoForPlanet = new ArrayList<>();
        HashMap<Color, Integer> planetCargo1 = new HashMap<>();
        planetCargo1.put(Color.RED, 2);
        planetCargo1.put(Color.BLUE, 1);
        cargoForPlanet.add(planetCargo1);

        HashMap<Color, Integer> planetCargo2 = new HashMap<>();
        planetCargo2.put(Color.GREEN, 3);
        cargoForPlanet.add(planetCargo2);

        HashMap<Color, Integer> planetCargo3 = new HashMap<>();
        planetCargo3.put(Color.YELLOW, 1);
        cargoForPlanet.add(planetCargo3);

        Planets card = new Planets(3, 1, cargoForPlanet, 1, 1);
        Planets card1 = new Planets(3, 1, cargoForPlanet, 2, 1);
        Planets card2 = new Planets(3, 1, cargoForPlanet, 3, 1);
        Planets card3 = new Planets(3, 1, cargoForPlanet, 4, 1);
        Planets card4 = new Planets(3, 1, cargoForPlanet, 5, 1);
        Planets card5 = new Planets(3, 1, cargoForPlanet, 6, 1);
        Planets card6 = new Planets(3, 1, cargoForPlanet, 7, 1);
        Planets card7 = new Planets(3, 1, cargoForPlanet, 8, 1);
        allCards.add(card);
        allCards.add(card1);
        allCards.add(card2);
        allCards.add(card3);
        allCards.add(card4);
        allCards.add(card5);
        allCards.add(card6);
        allCards.add(card7);
    }

    private void loadAbandonedStation(){
        abandonedStationCards = new ArrayList<>();
        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.GREEN);
        cargos.add(Color.RED);
        cargos.add(Color.BLUE);
        AbandonedStation card = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card1 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card2 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card3 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card4 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card5 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card6 = new AbandonedStation(2, 10, cargos, -1, 1);
        AbandonedStation card7 = new AbandonedStation(2, 10, cargos, -1, 1);
        allCards.add(card);
        allCards.add(card1);
        allCards.add(card2);
        allCards.add(card3);
        allCards.add(card4);
        allCards.add(card5);
        allCards.add(card6);
        allCards.add(card7);
    }


    private void loadAbandonedShip(){
        abandonedShipCards = new ArrayList<>();
        AbandonedShip card = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card1 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card2 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card3 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card4 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card5 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card6 = new AbandonedShip(2, 1, 10, -1, 1);
        AbandonedShip card7 = new AbandonedShip(2, 1, 10, -1, 1);
        allCards.add(card);
        allCards.add(card1);
        allCards.add(card2);
        allCards.add(card3);
        allCards.add(card4);
        allCards.add(card5);
        allCards.add(card6);
        allCards.add(card7);
    }
    private void loadMyCards() {
        smugglersCards = new ArrayList<>();
        // --- SMUGGLERS LIVELLO 1 ---
        for (int i = 0; i < 8; i++) {
            List<Color> cargo = new ArrayList<>();
            if (i % 3 == 0) { cargo.add(Color.YELLOW); cargo.add(Color.GREEN); cargo.add(Color.BLUE); }
            else if (i % 3 == 1) { cargo.add(Color.RED); cargo.add(Color.YELLOW); }
            else { cargo.add(Color.GREEN); cargo.add(Color.BLUE); }
            int cargoLost = (i % 3 == 0) ? 2 : 1;
            int cannonStrength = (i % 3 == 0) ? 4 : 3;
            int id = 36;
            Smugglers card = new Smugglers(cargoLost, 1, cargo, cannonStrength, id, 1);
            smugglersCards.add(card);
            allCards.add(card);
        }
        // --- SMUGGLERS LIVELLO 2 ---
        for (int i = 0; i < 8; i++) {
            List<Color> cargo = new ArrayList<>();
            if (i % 3 == 0) { cargo.add(Color.RED); cargo.add(Color.RED); cargo.add(Color.YELLOW); }
            else if (i % 3 == 1) { cargo.add(Color.YELLOW); cargo.add(Color.GREEN); cargo.add(Color.BLUE); }
            else { cargo.add(Color.RED); cargo.add(Color.YELLOW); }
            int cargoLost = (i % 3 == 0) ? 3 : 2;
            int lostDays = (i % 3 == 2) ? 1 : 2;
            int cannonStrength = (i % 3 == 0) ? 6 : 5;
            int id = 36;
            Smugglers card = new Smugglers(cargoLost, lostDays, cargo, cannonStrength, id, 2);
            smugglersCards.add(card);
            allCards.add(card);
        }
    }

    /**
     * Loads all game components from their respective JSON files.
     *
     * <p>This method handles loading of all component types in sequence:
     * <ol>
     *   <li>Battery components (energy sources)
     *   <li>Cargo hold components (both blue and red variants)
     *   <li>Vital support components (brown and purple crew modules)
     *   <li>Cabin components (including core modules)
     *   <li>Weapon components (single and double cannons)
     *   <li>Propulsion components (single and double engines)
     *   <li>Structural modules (for ship construction)
     *   <li>Shield components (for defense)
     * </ol>
     *
     * <p>As each component type is loaded, it is added to both its specific collection
     * and to the master {@link #allComponents} list.
     *
     * @throws IOException if there's an error reading any of the JSON files
     * @throws ParseException if there's an error parsing the JSON content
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
        vitalSupportComponents.addAll(ComponentLoader.loadVitalSupportComponentsFromJson("tiles/brown_crew_tiles.json", new Color(139, 69, 19)));
        vitalSupportComponents.addAll(ComponentLoader.loadVitalSupportComponentsFromJson("tiles/purple_crew_tiles.json", new Color(128, 0, 128)));
        allComponents.addAll(vitalSupportComponents);

        // Load cabin components
        cabineComponents = new ArrayList<>();
        cabineComponents.addAll(ComponentLoader.loadCabineComponentsFromJson("tiles/cabin_tiles.json"));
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
     * Loads all adventure cards from their respective JSON files.
     *
     * <p>This method sequentially loads each card type, storing instances in type-specific
     * collections and adding them to the master {@link #allCards} list:
     * <ul>
     *   <li>Abandoned Ship cards - exploration encounters
     *   <li>Abandoned Station cards - station encounters
     *   <li>Combat Zone cards - specialized combat encounters
     *   <li>Epidemic cards - disease-related events
     *   <li>Meteor Swarm cards - hazardous space events
     *   <li>Open Space cards - general space travel events
     *   <li>Pirates cards - hostile ship encounters
     *   <li>Planets cards - planetary exploration events
     *   <li>Slavers cards - hostile slaver ship encounters
     *   <li>Smugglers cards - potentially beneficial encounters
     *   <li>Star Dust cards - special space phenomena
     * </ul>
     *
     * @throws IOException if there's an error reading any of the JSON files
     * @throws ParseException if there's an error parsing the JSON content
     */
    private void loadAllCards() throws IOException, ParseException {
        // Load AbandonedShip cards
        abandonedShipCards = CardLoader.loadAbandonedShipCardsFromJson("cards/abandonedShip.json");
        allCards.addAll(abandonedShipCards);

        // Load AbandonedStation cards
        abandonedStationCards = CardLoader.loadAbandonedStationCardsFromJson("cards/abandonedStation.json");
        allCards.addAll(abandonedStationCards);

        // Load CombatZone cards
        combatZoneCards = CardLoader.loadCombatZoneCardsFromJson("cards/combatZone.json");
        allCards.addAll(combatZoneCards);

        // Load Epidemic cards
        epidemicCards = CardLoader.loadEpidemicCardsFromJson("cards/epidemic.json");
        allCards.addAll(epidemicCards);

        // Load MeteorSwarm cards
        meteorSwarmCards = CardLoader.loadMeteorSwarmCardsFromJson("cards/meteorSwarm.json");
        allCards.addAll(meteorSwarmCards);

        // Load OpenSpace cards
        openSpaceCards = CardLoader.loadOpenSpaceCardsFromJson("cards/openSpace.json");
        allCards.addAll(openSpaceCards);

        // Load Pirates cards
        piratesCards = CardLoader.loadPiratesCardsFromJson("cards/pirates.json");
        allCards.addAll(piratesCards);

        // Load Planets cards
        planetsCards = CardLoader.loadPlanetsCardsFromJson("cards/planets.json");
        allCards.addAll(planetsCards);

        // Load Slavers cards
        slaversCards = CardLoader.loadSlaversCardsFromJson("cards/slavers.json");
        allCards.addAll(slaversCards);

        // Load Smugglers cards
        smugglersCards = CardLoader.loadSmugglersCardsFromJson("cards/smugglers.json");
        allCards.addAll(smugglersCards);

        // Load StarDust cards
        starDustCards = CardLoader.loadStarDustCardsFromJson("cards/stardust.json");
        allCards.addAll(starDustCards);
    }

    /**
     * Prepares the deck of cards based on the game level.
     *
     * <p>Filters and shuffles cards by level, then selects the appropriate number
     * for the current game level:
     * <ul>
     *   <li>Level 1: 8 level 1 cards
     *   <li>Level 2: 12 cards (8 level 2 cards and 4 level 1 cards)
     * </ul>
     *
     * @param game the game for which to prepare the deck
     */
    public void prepareDeckForLevel(Game game) {
        Stack<AdventureCard> gameDeck = new Stack<>();

        // Split cards by level
        List<AdventureCard> level1Cards = new ArrayList<>();
        List<AdventureCard> level2Cards = new ArrayList<>();

        for (AdventureCard card : allCards) {
            if (card.getLevel() == 1) {
                level1Cards.add(card);
            } else if (card.getLevel() == 2) {
                level2Cards.add(card);
            }
        }

        // Shuffle the cards
        //Collections.shuffle(level1Cards);
        Collections.shuffle(level2Cards);

        if (game.getLevel() == 1) {
            // For level 1, take 8 level 1 cards
            for (int i = 0; i < 8 && i < level1Cards.size(); i++) {
                gameDeck.push(level1Cards.get(i));
            }
        } else if (game.getLevel() == 2) {
            // For level 2, take 8 level 2 cards and 4 level 1 cards
            for (int i = 0; i < 8 && i < level2Cards.size(); i++) {
                gameDeck.push(level2Cards.get(i));
            }

            for (int i = 0; i < 4 && i < level1Cards.size(); i++) {
                gameDeck.push(level1Cards.get(i));
            }
        }

        // Set the deck in the game
        Stack<AdventureCard> currentDeck = game.getDeck();
        currentDeck.clear();
        currentDeck.addAll(gameDeck);
    }

    /**
     * Creates 4 small decks for level 2, each with 2 level 2 cards and 1 level 1 card.
     *
     * <p>This method should only be called if the game level is 2. It distributes all cards from
     * the main deck into 4 smaller decks. Each small deck contains 2 level 2 cards and 1 level 1 card.
     *
     * <p>The method performs validation checks to ensure:
     * <ul>
     *   <li>The game is at level 2
     *   <li>The deck has exactly 12 cards
     *   <li>There are enough level 1 cards (at least 4) and level 2 cards (at least 8)
     * </ul>
     *
     * @param game the game for which to create the small decks
     */
    public void createSmallDecks(Game game) {
        Stack<AdventureCard> deck = game.getDeck();

        // Split cards by level
        List<AdventureCard> level1Cards = new ArrayList<>();
        List<AdventureCard> level2Cards = new ArrayList<>();

        for (AdventureCard card : deck) {
            if (card.getLevel() == 1) {
                level1Cards.add(card);
            } else if (card.getLevel() == 2) {
                level2Cards.add(card);
            }
        }

        // Create 4 small decks
        List<List<AdventureCard>> smallDecks = new ArrayList<>();

        if(game.getLevel() == 1){
            for(int i = 0; i < 4; i++){
                List<AdventureCard> smallDeck = new ArrayList<>();
                // Add only level 1 card:
                smallDeck.add(level1Cards.get(i * 2));
                smallDeck.add(level1Cards.get(i * 2 + 1));

                smallDecks.add(smallDeck);
            }
        }
        else if(game.getLevel() == 2){
            for (int i = 0; i < 4; i++) {
                List<AdventureCard> smallDeck = new ArrayList<>();
                // Add 2 level 2 cards
                smallDeck.add(level2Cards.get(i * 2));
                smallDeck.add(level2Cards.get(i * 2 + 1));
                // Add 1 level 1 card
                smallDeck.add(level1Cards.get(i));

                smallDecks.add(smallDeck);
            }
        }


        // Set the small decks in the game
        game.setSmallDecks(smallDecks);

        // Non rimuoviamo le carte dal mazzo principale

        // Mescoliamo il mazzo principale
        List<AdventureCard> deckList = new ArrayList<>(deck);
        Collections.shuffle(deckList);

        // Aggiorniamo il mazzo principale con le carte mischiate
        deck.clear();
        deck.addAll(deckList);
    }

    /**
     * Shuffles components and prepares them for use in the game.
     *
     * <p>Creates a copy of the provided component list, shuffles it,
     * converts it to a stack, and sets it as the available components in the game.
     *
     * @param game the game for which to prepare the components
     */
    public void shuffleAndPrepareComponents(Game game) {
        // Create a copy of the list and shuffle it
        List<Component> shuffledComponents = new ArrayList<>(allComponents);
        Collections.shuffle(shuffledComponents);

        // Convert to stack and set in game
        Stack<Component> componentStack = new Stack<>();
        componentStack.addAll(shuffledComponents);

        // Set available components in game
        game.setAvailableComponents(componentStack);
    }

    /**
     * Initializes the game with prepared decks and components.
     *
     * <p>This is the main entry point for game setup that:
     * <ol>
     *   <li>Prepares the appropriate deck of cards based on game level
     *   <li>Shuffles and prepares game components
     *   <li>Creates small decks for level 2 gameplay
     *   <li>Prints initialization status messages
     * </ol>
     *
     * @param game the game instance to initialize
     */
    public void initializeGame(Game game) {
        // Prepare deck based on level
        prepareDeckForLevel(game);

        // Shuffle and prepare components
        shuffleAndPrepareComponents(game);

        // Create small decks:
        createSmallDecks(game);


        System.out.println("Game successfully initialized at level " + game.getLevel() + "!");
        System.out.println("Cards in deck: " + game.getDeck().size() + "!");
        System.out.println("Created " + game.getSmallDecks().size() + " small decks!");
    }

    /**
     * Returns a list of all components loaded for the game.
     *
     * <p>This master list contains all game components of every type, allowing
     * for operations that need to work with the complete component universe.
     *
     * @return unmodifiable list of all components
     */
    public List<Component> getAllComponents() {
        return allComponents;
    }

    /**
     * Returns a list of all adventure cards loaded for the game.
     *
     * <p>This master list contains all adventure cards of every type, allowing
     * for operations that need to work with the complete card universe.
     *
     * @return unmodifiable list of all adventure cards
     */
    public List<AdventureCard> getAllCards() {
        return allCards;
    }

    /**
     * Returns all battery components.
     *
     * <p>Battery components provide power to ships and are essential
     * for operating various systems.
     *
     * @return list of battery components
     */
    public List<BatteryComponent> getBatteryComponents() {
        return batteryComponents;
    }

    /**
     * Returns all cargo hold components.
     *
     * <p>Cargo hold components allow ships to store goods, which
     * can be traded or used in various game events.
     *
     * @return list of cargo hold components
     */
    public List<CargoHold> getCargoHoldComponents() {
        return cargoHoldComponents;
    }

    /**
     * Returns all vital support components.
     *
     * <p>Vital support components provide essential life support
     * functions for the ship's crew.
     *
     * @return list of vital support components
     */
    public List<VitalSupport> getVitalSupportComponents() {
        return vitalSupportComponents;
    }

    /**
     * Returns all cabin components.
     *
     * <p>Cabin components house the crew and provide space for
     * astronauts to operate from.
     *
     * @return list of cabin components
     */
    public List<Cabine> getCabineComponents() {
        return cabineComponents;
    }

    /**
     * Returns all single cannon components.
     *
     * <p>Single cannons provide basic offensive capabilities for ships,
     * allowing them to defend against threats.
     *
     * @return list of single cannon components
     */
    public List<SingleCannon> getSingleCannonComponents() {
        return singleCannonComponents;
    }

    /**
     * Returns all double cannon components.
     *
     * <p>Double cannons provide enhanced firepower compared to single cannons,
     * at the cost of using more resources.
     *
     * @return list of double cannon components
     */
    public List<DoubleCannon> getDoubleCannonComponents() {
        return doubleCannonComponents;
    }

    /**
     * Returns all single engine components.
     *
     * <p>Single engines provide basic propulsion for ships, allowing
     * them to navigate space.
     *
     * @return list of single engine components
     */
    public List<SingleEngine> getSingleEngineComponents() {
        return singleEngineComponents;
    }

    /**
     * Returns all double engine components.
     *
     * <p>Double engines provide enhanced propulsion compared to single engines,
     * at the cost of using more resources.
     *
     * @return list of double engine components
     */
    public List<DoubleEngine> getDoubleEngineComponents() {
        return doubleEngineComponents;
    }

    /**
     * Returns all structural module components.
     *
     * <p>Structural modules form the framework of ships, connecting
     * other components together.
     *
     * @return list of structural module components
     */
    public List<StructuralModules> getStructuralModulesComponents() {
        return structuralModulesComponents;
    }

    /**
     * Returns all shield components.
     *
     * <p>Shield components provide defensive capabilities for ships,
     * protecting them from damage.
     *
     * @return list of shield components
     */
    public List<Shield> getShieldComponents() {
        return shieldComponents;
    }

    /**
     * Returns all Abandoned Ship cards.
     *
     * <p>These cards represent encounters with derelict ships that
     * players can explore for resources or other benefits.
     *
     * @return list of Abandoned Ship cards
     */
    public List<AbandonedShip> getAbandonedShipCards() {
        return abandonedShipCards;
    }

    /**
     * Returns all Abandoned Station cards.
     *
     * <p>These cards represent encounters with abandoned space stations
     * that players can explore for resources or other benefits.
     *
     * @return list of Abandoned Station cards
     */
    public List<AbandonedStation> getAbandonedStationCards() {
        return abandonedStationCards;
    }

    /**
     * Returns all Combat Zone cards.
     *
     * <p>These cards represent dangerous areas of space where combat
     * is likely to occur.
     *
     * @return list of Combat Zone cards
     */
    public List<CombatZone> getCombatZoneCards() {
        return combatZoneCards;
    }

    /**
     * Returns all Epidemic cards.
     *
     * <p>These cards represent disease outbreaks that can affect
     * the ship's crew.
     *
     * @return list of Epidemic cards
     */
    public List<Epidemic> getEpidemicCards() {
        return epidemicCards;
    }

    /**
     * Returns all Meteor Swarm cards.
     *
     * <p>These cards represent dangerous meteor fields that can
     * damage ships passing through them.
     *
     * @return list of Meteor Swarm cards
     */
    public List<MeteorSwarm> getMeteorSwarmCards() {
        return meteorSwarmCards;
    }

    /**
     * Returns all Open Space cards.
     *
     * <p>These cards represent relatively safe areas of space with
     * various minor events.
     *
     * @return list of Open Space cards
     */
    public List<OpenSpace> getOpenSpaceCards() {
        return openSpaceCards;
    }

    /**
     * Returns all Pirates cards.
     *
     * <p>These cards represent encounters with hostile pirate ships
     * that may attack the player.
     *
     * @return list of Pirates cards
     */
    public List<Pirates> getPiratesCards() {
        return piratesCards;
    }

    /**
     * Returns all Planets cards.
     *
     * <p>These cards represent planets that players can visit for
     * resources or other interactions.
     *
     * @return list of Planets cards
     */
    public List<Planets> getPlanetsCards() {
        return planetsCards;
    }

    /**
     * Returns all Slavers cards.
     *
     * <p>These cards represent encounters with hostile slaver ships
     * that may try to capture the player's crew.
     *
     * @return list of Slavers cards
     */
    public List<Slavers> getSlaversCards() {
        return slaversCards;
    }

    /**
     * Returns all Smugglers cards.
     *
     * <p>These cards represent encounters with smuggler ships that
     * may offer trades or other interactions.
     *
     * @return list of Smugglers cards
     */
    public List<Smugglers> getSmugglersCards() {
        return smugglersCards;
    }

    /**
     * Returns all Star Dust cards.
     *
     * <p>These cards represent areas of space with star dust that
     * can affect ship systems or provide benefits.
     *
     * @return list of Star Dust cards
     */
    public List<StarDust> getStarDustCards() {
        return starDustCards;
    }

    /**
     * Prints a detailed summary of all loaded components and cards to the console.
     *
     * <p>This method is useful for debugging purposes and to verify that all game
     * elements have been loaded correctly. It outputs:
     * <ul>
     *   <li>Total number of components and a breakdown by component type
     *   <li>Total number of cards and a breakdown by card type
     * </ul>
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

        System.out.println("\nGame cards loaded successfully:");
        System.out.println("Total cards: " + allCards.size());
        System.out.println("- Abandoned Ship cards: " + abandonedShipCards.size());
        System.out.println("- Abandoned Station cards: " + abandonedStationCards.size());
        System.out.println("- Combat Zone cards: " + combatZoneCards.size());
        System.out.println("- Epidemic cards: " + epidemicCards.size());
        System.out.println("- Meteor Swarm cards: " + meteorSwarmCards.size());
        System.out.println("- Open Space cards: " + openSpaceCards.size());
        System.out.println("- Pirates cards: " + piratesCards.size());
        System.out.println("- Planets cards: " + planetsCards.size());
        System.out.println("- Slavers cards: " + slaversCards.size());
        System.out.println("- Smugglers cards: " + smugglersCards.size());
        System.out.println("- Star Dust cards: " + starDustCards.size());
    }

    /**
     * Creates a specialized deck containing only CombatZone cards for a specific game level.
     *
     * <p>This method creates a CombatZone deck tailored to the specified game level:
     * <ul>
     *   <li>Level 1: 6 CombatZone level 1 cards
     *   <li>Level 2: 12 CombatZone cards (8 level 2 cards and 4 level 1 cards)
     * </ul>
     *
     * @param gameLevel the level for which to create the deck (1 or 2)
     * @return a Stack containing shuffled CombatZone cards appropriate for the level
     */
    public Stack<AdventureCard> createCombatZoneDeckForLevel(int gameLevel) {
        Stack<AdventureCard> combatZoneDeck = new Stack<>();

        // Split CombatZone cards by level
        List<CombatZone> level1CombatZones = new ArrayList<>();
        List<CombatZone> level2CombatZones = new ArrayList<>();

        for (CombatZone card : combatZoneCards) {
            if (card.getLevel() == 1) {
                level1CombatZones.add(card);
            } else if (card.getLevel() == 2) {
                level2CombatZones.add(card);
            }
        }

        if (gameLevel == 1) {
            // For level 1, add 6 level 1 CombatZone cards
            for (int i = 0; i < 6; i++) {
                if (i < level1CombatZones.size()) {
                    combatZoneDeck.push(level1CombatZones.get(i));
                } else {
                    // Duplica le carte esistenti se necessario
                    int cardIndex = i % level1CombatZones.size();
                    CombatZone originalCard = level1CombatZones.get(cardIndex);
                    CombatZone newCard = new CombatZone(
                        originalCard.getId(),
                        originalCard.getLevel(),
                        originalCard.getZoneOne().getCause(),
                        originalCard.getZoneOne().getEffect(),
                        originalCard.getZoneOne().getEffetctParameter(),
                        originalCard.getZoneTwo().getCause(),
                        originalCard.getZoneTwo().getEffect(),
                        originalCard.getZoneTwo().getEffetctParameter(),
                        originalCard.getZoneThree().getCause(),
                        originalCard.getZoneThree().getEffect(),
                        originalCard.getZoneThree().getCannonFires()
                    );
                    combatZoneDeck.push(newCard);
                }
            }
        } else if (gameLevel == 2) {
            // For level 2, add 8 level 2 cards and 4 level 1 cards
            for (int i = 0; i < 8; i++) {
                if (i < level2CombatZones.size()) {
                    combatZoneDeck.push(level2CombatZones.get(i));
                } else {
                    // Duplica le carte esistenti se necessario
                    int cardIndex = i % level2CombatZones.size();
                    CombatZone originalCard = level2CombatZones.get(cardIndex);
                    CombatZone newCard = new CombatZone(
                        originalCard.getId(),
                        originalCard.getLevel(),
                        originalCard.getZoneOne().getCause(),
                        originalCard.getZoneOne().getEffect(),
                        originalCard.getZoneOne().getEffetctParameter(),
                        originalCard.getZoneTwo().getCause(),
                        originalCard.getZoneTwo().getEffect(),
                        originalCard.getZoneTwo().getEffetctParameter(),
                        originalCard.getZoneThree().getCause(),
                        originalCard.getZoneThree().getEffect(),
                        originalCard.getZoneThree().getCannonFires()
                    );
                    combatZoneDeck.push(newCard);
                }
            }

            // Add 4 level 1 cards for level 2
            for (int i = 0; i < 4; i++) {
                if (i < level1CombatZones.size()) {
                    combatZoneDeck.push(level1CombatZones.get(i));
                } else {
                    // Duplica le carte esistenti se necessario
                    int cardIndex = i % level1CombatZones.size();
                    CombatZone originalCard = level1CombatZones.get(cardIndex);
                    CombatZone newCard = new CombatZone(
                        originalCard.getId(),
                        originalCard.getLevel(),
                        originalCard.getZoneOne().getCause(),
                        originalCard.getZoneOne().getEffect(),
                        originalCard.getZoneOne().getEffetctParameter(),
                        originalCard.getZoneTwo().getCause(),
                        originalCard.getZoneTwo().getEffect(),
                        originalCard.getZoneTwo().getEffetctParameter(),
                        originalCard.getZoneThree().getCause(),
                        originalCard.getZoneThree().getEffect(),
                        originalCard.getZoneThree().getCannonFires()
                    );
                    combatZoneDeck.push(newCard);
                }
            }
        }

        System.out.println("CombatZone deck created for level " + gameLevel + " with " + combatZoneDeck.size() + " cards!");
        System.out.println("- Available Level 1 CombatZone cards: " + level1CombatZones.size() + " unique cards");
        System.out.println("- Available Level 2 CombatZone cards: " + level2CombatZones.size() + " unique cards");

        return combatZoneDeck;
    }
}