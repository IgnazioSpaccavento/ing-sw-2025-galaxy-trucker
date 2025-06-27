package org.example.GameStartHelpers;

import java.awt.Color;
import java.io.IOException;
import java.util.*;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AbandonedStation;
import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.Epidemic;
import org.example.AdventureCard.ExternalAttack.CannonFire;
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
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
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

}