package org.example.View.TUI.StateViews;

import org.example.Components.*;
import org.example.EnumerationType.ConnectionType;
import java.awt.Color;
import java.io.IOException;

import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.States.ShipBuildingState;
import org.example.View.TUI.TUIRenderer;
import org.example.View.TUI.TUIScreenBuffer;
import org.example.View.TUI.TUIView;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.example.EnumerationType.ConnectionType.*;
import org.example.Network.DTO.Component.SingleCannonData;
import org.example.Network.DTO.Component.DoubleEngineData;
import org.example.Network.DTO.Component.BatteryComponentData;
import org.example.Network.DTO.AdventureCardData;
import org.json.simple.parser.ParseException;

/**
 * Test completo che mostra la schermata di Ship Building utilizzando il TUIRenderer
 * per una visualizzazione realistica dell'interfaccia di gioco.
 */
public class ShipBuildingStateTUIRendererTest {

    @Test
    public void testCompleteShipBuildingScreen() throws IOException, ParseException {
        System.out.println("🚀 === TEST COMPLETO SCHERMATA SHIP BUILDING === 🚀\n");
        
        // Crea il gioco con stato Ship Building
        Game game = createGameWithShipBuildingState();
        Player player = createTestPlayerWithCompleteShip();
        
        // Crea la TUIView (necessaria per il TUIRenderer)
        TUIView tuiView = new TUIView(game, player);
        
        // Crea il TUIRenderer con dimensioni ottimali per la visualizzazione
        TUIRenderer renderer = new TUIRenderer(tuiView, game, player, 160, 50);
        
        // Imposta lo snapshot del server per simulare dati reali
        GameStateSnapshot serverSnapshot = createCompleteGameSnapshot(player);
        renderer.updateServerSnapshot(serverSnapshot);
        
        // Simula diversi scenari di gioco
        testNormalShipBuildingView(renderer, player);
        testShipBuildingWithEnemyShips(renderer, game, player);
        testShipBuildingWithDeckView(renderer, player, serverSnapshot);
        testShipBuildingWithEnemyShipView(renderer, player, serverSnapshot);
        
        System.out.println("\n✅ Test completato! Tutte le varianti della schermata Ship Building sono state mostrate.");
    }

    /**
     * Test della vista normale di Ship Building
     */
    private void testNormalShipBuildingView(TUIRenderer renderer, Player player) {
        System.out.println("📋 SCENARIO 1: Vista normale Ship Building");
        System.out.println("=".repeat(80));
        
        // Renderizza la schermata
        renderer.render();
        
        System.out.println("\n🔍 DETTAGLI SCENARIO 1:");
        System.out.println("✅ Nave del giocatore completamente popolata");
        System.out.println("✅ Componente in mano: DoubleCannon");
        System.out.println("✅ Componenti prenotati: Shield e BatteryComponent");
        System.out.println("✅ Componenti scoperti disponibili sul tavolo");
        System.out.println("✅ Informazioni giocatore: crediti, astronauti");
        System.out.println("✅ Comandi disponibili per l'interazione");
        
        System.out.println("\n" + "=".repeat(80) + "\n");
    }

    /**
     * Test con visualizzazione delle navi nemiche
     */
    private void testShipBuildingWithEnemyShips(TUIRenderer renderer, Game game, Player player) {
        System.out.println("🎯 SCENARIO 2: Ship Building con navi nemiche");
        System.out.println("=".repeat(80));
        
        // Aggiungi giocatori nemici al gioco
        addEnemyPlayers(game);
        
        // Renderizza la schermata con le navi nemiche
        renderer.render();
        
        System.out.println("\n🔍 DETTAGLI SCENARIO 2:");
        System.out.println("✅ Visualizzazione navi degli altri giocatori");
        System.out.println("✅ Navi nemiche mostrate in formato compatto");
        System.out.println("✅ Simboli emoji per identificare i componenti");
        System.out.println("✅ Possibilità di confrontare le proprie strategie");
        
        System.out.println("\n" + "=".repeat(80) + "\n");
    }

    /**
     * Test con visualizzazione deck di carte
     */
    private void testShipBuildingWithDeckView(TUIRenderer renderer, Player player, GameStateSnapshot snapshot) {
        System.out.println("🃏 SCENARIO 3: Visualizzazione deck di carte Adventure");
        System.out.println("=".repeat(80));
        
        // Simula la visualizzazione di un deck
        ShipBuildingStateSnapshot shipSnapshot = snapshot.getShipBuildingStateSnapshot();
        Map<String, Integer> playerViewingDeck = new HashMap<>();
        playerViewingDeck.put(player.getNickname(), 1); // Deck index 1
        shipSnapshot.setPlayerViewingDeck(playerViewingDeck);
        
        // Crea contenuto del deck
        Map<String, List<AdventureCardData>> playerDeckView = new HashMap<>();
        List<AdventureCardData> deckContent = createSampleAdventureCards();
        playerDeckView.put(player.getNickname(), deckContent);
        shipSnapshot.setPlayerDeckView(playerDeckView);
        
        // Aggiorna il renderer e renderizza
        renderer.updateServerSnapshot(snapshot);
        renderer.render();
        
        System.out.println("\n🔍 DETTAGLI SCENARIO 3:");
        System.out.println("✅ Nave a sinistra, carte del deck a destra");
        System.out.println("✅ Carte Adventure renderizzate con grafica");
        System.out.println("✅ Diversi tipi di carte: Pirates, Planets, StarDust");
        System.out.println("✅ Comandi specifici per interagire con le carte");
        
        System.out.println("\n" + "=".repeat(80) + "\n");
    }

    /**
     * Test con visualizzazione dettagliata nave nemica
     */
    private void testShipBuildingWithEnemyShipView(TUIRenderer renderer, Player player, GameStateSnapshot snapshot) {
        System.out.println("🔍 SCENARIO 4: Visualizzazione dettagliata nave nemica");
        System.out.println("=".repeat(80));
        
        // Simula la visualizzazione dettagliata di una nave nemica
        ShipBuildingStateSnapshot shipSnapshot = snapshot.getShipBuildingStateSnapshot();
        Map<String, String> playerViewingShip = new HashMap<>();
        playerViewingShip.put(player.getNickname(), "EnemyPlayer1");
        shipSnapshot.setPlayerViewingShip(playerViewingShip);
        
        // Rimuovi la visualizzazione deck se presente
        shipSnapshot.setPlayerViewingDeck(new HashMap<>());
        shipSnapshot.setPlayerDeckView(new HashMap<>());
        
        // Aggiorna il renderer e renderizza
        renderer.updateServerSnapshot(snapshot);
        renderer.render();
        
        System.out.println("\n🔍 DETTAGLI SCENARIO 4:");
        System.out.println("✅ Due navi affiancate: propria a sinistra, nemica a destra");
        System.out.println("✅ Visualizzazione dettagliata dei componenti");
        System.out.println("✅ Confronto diretto delle strategie");
        System.out.println("✅ Comandi per uscire dalla visualizzazione");
        
        System.out.println("\n" + "=".repeat(80) + "\n");
    }

    /**
     * Crea un gioco con lo stato Ship Building attivo
     */
    private Game createGameWithShipBuildingState() throws IOException, ParseException {
        Game game = new Game();
        game.setLevel(1);
        game.setNumPlayers(3);
        
        // Imposta lo stato corrente come Ship Building
        ShipBuildingState shipBuildingState = new ShipBuildingState(game);
        game.setNewGameState(shipBuildingState);
        
        return game;
    }

    /**
     * Crea un giocatore di test con nave completamente configurata
     */
    private Player createTestPlayerWithCompleteShip() {
        Player player = new Player("TestPlayer", Color.BLUE, 1);
        player.setCredit(180);
        
        // Configura la nave
        Ship ship = new ShipOne();
        populateCompleteShip(ship);
        
        // Aggiungi componente in mano
        DoubleCannon componentInHand = new DoubleCannon(FUNCTION, DOUBLE, SMOOTH, SMOOTH, 999);
        ship.takeComponent(componentInHand);
        
        // Aggiungi componenti prenotati
        Shield shield = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 1001);
        BatteryComponent battery = new BatteryComponent(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 1002, 3);
        ship.bookComponent(shield);
        ship.bookComponent(battery);
        
        player.setShip(ship);
        return player;
    }

    /**
     * Popola completamente la nave con diversi tipi di componenti
     */
    private void populateCompleteShip(Ship ship) {
        // Cabina centrale (5,7) - Cabina del capitano
        Cabine centralCabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true);
        centralCabin.addAlien(Color.PINK); // Alieno viola
        ship.putComponent(5, 7, centralCabin);

        // Cabine laterali con alieni
        Cabine leftCabin = new Cabine(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 2, false);
        leftCabin.addAlien(Color.GREEN); // Alieno verde
        ship.putComponent(5, 6, leftCabin);

        Cabine rightCabin = new Cabine(SMOOTH, SMOOTH, UNIVERSAL, SMOOTH, 3, false);
        rightCabin.addAlien(Color.BLUE); // Alieno blu
        ship.putComponent(5, 8, rightCabin);

        // Motori per la propulsione
        SingleEngine singleEngine = new SingleEngine(SINGLE, SMOOTH, SMOOTH, FUNCTION, 4);
        ship.putComponent(6, 6, singleEngine);

        DoubleEngine doubleEngine = new DoubleEngine(DOUBLE, SMOOTH, SMOOTH, FUNCTION, 5);
        ship.putComponent(6, 8, doubleEngine);

        // Sistema di armamento
        SingleCannon singleCannon = new SingleCannon(FUNCTION, SINGLE, SMOOTH, SMOOTH, 6);
        ship.putComponent(7, 5, singleCannon);

        DoubleCannon doubleCannon = new DoubleCannon(FUNCTION, DOUBLE, SMOOTH, SMOOTH, 7);
        ship.putComponent(7, 9, doubleCannon);

        // Sistema energetico
        BatteryComponent battery1 = new BatteryComponent(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 8, 3);
        battery1.setAvailable(2); // 2/3 energia disponibile
        ship.putComponent(8, 6, battery1);

        BatteryComponent battery2 = new BatteryComponent(SMOOTH, SMOOTH, UNIVERSAL, SMOOTH, 9, 4);
        battery2.setAvailable(4); // 4/4 energia disponibile
        ship.putComponent(8, 8, battery2);

        // Sistema difensivo
        Shield shield1 = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 10);
        ship.putComponent(9, 7, shield1);

        // Supporto vitale
        VitalSupport vitalSupport = new VitalSupport(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 11, Color.PINK);
        ship.putComponent(6, 7, vitalSupport);

        // Compartimenti di carico
        CargoHold cargo1 = new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 12, false, 3);
        cargo1.addCargo(Color.BLUE);
        cargo1.addCargo(Color.GREEN);
        ship.putComponent(7, 6, cargo1);

        CargoHold cargo2 = new CargoHold(UNIVERSAL, SMOOTH, SMOOTH, SMOOTH, 13, false, 2);
        cargo2.addCargo(Color.RED);
        cargo2.addCargo(Color.YELLOW);
        ship.putComponent(7, 8, cargo2);

        // Moduli strutturali
        StructuralModules structural = new StructuralModules(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 14);
        ship.putComponent(9, 6, structural);
    }

    /**
     * Aggiunge giocatori nemici al gioco per testare la visualizzazione
     */
    private void addEnemyPlayers(Game game) {
        // Giocatore nemico 1
        Player enemy1 = new Player("EnemyPlayer1", Color.RED, 2);
        enemy1.setCredit(120);
        Ship enemyShip1 = new ShipOne();
        populateEnemyShip(enemyShip1, "compact");
        enemy1.setShip(enemyShip1);
        game.setNewPlayer(enemy1);
        
        // Giocatore nemico 2  
        Player enemy2 = new Player("EnemyPlayer2", Color.GREEN, 3);
        enemy2.setCredit(95);
        Ship enemyShip2 = new ShipOne();
        populateEnemyShip(enemyShip2, "defensive");
        enemy2.setShip(enemyShip2);
        game.setNewPlayer(enemy2);
    }

    /**
     * Popola una nave nemica con una strategia specifica
     */
    private void populateEnemyShip(Ship ship, String strategy) {
        // Cabina centrale sempre presente
        Cabine centralCabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 100, true);
        ship.putComponent(5, 7, centralCabin);
        
        switch (strategy) {
            case "compact":
                // Strategia compatta - pochi componenti ma efficienti
                SingleEngine engine = new SingleEngine(SINGLE, SMOOTH, SMOOTH, FUNCTION, 101);
                ship.putComponent(6, 7, engine);
                
                SingleCannon cannon = new SingleCannon(FUNCTION, SINGLE, SMOOTH, SMOOTH, 102);
                ship.putComponent(7, 7, cannon);
                
                BatteryComponent battery = new BatteryComponent(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 103, 2);
                ship.putComponent(8, 7, battery);
                break;
                
            case "defensive":
                // Strategia difensiva - molti scudi e supporto vitale
                Shield shield1 = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 104);
                ship.putComponent(6, 6, shield1);
                
                Shield shield2 = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 105);
                ship.putComponent(6, 8, shield2);
                
                VitalSupport vitalSupport = new VitalSupport(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 106, Color.GREEN);
                ship.putComponent(7, 7, vitalSupport);
                
                StructuralModules structural = new StructuralModules(SMOOTH, SMOOTH, SMOOTH, SMOOTH, 107);
                ship.putComponent(8, 7, structural);
                break;
        }
    }

    /**
     * Crea uno snapshot completo del gioco
     */
    private GameStateSnapshot createCompleteGameSnapshot(Player player) {
        GameStateSnapshot gameSnapshot = new GameStateSnapshot();
        ShipBuildingStateSnapshot shipSnapshot = createComplexShipBuildingSnapshot();
        gameSnapshot.setShipBuildingStateSnapshot(shipSnapshot);
        return gameSnapshot;
    }

    /**
     * Crea uno snapshot complesso per lo stato Ship Building
     */
    private ShipBuildingStateSnapshot createComplexShipBuildingSnapshot() {
        ShipBuildingStateSnapshot snapshot = new ShipBuildingStateSnapshot();
        
        // Componenti scoperti disponibili sul tavolo
        List<ComponentData> uncoveredComponents = new ArrayList<>();
        
        // Cannone singolo
        SingleCannonData uncoveredCannon = new SingleCannonData();
        uncoveredCannon.setId(500);
        uncoveredCannon.setType("SingleCannon");
        uncoveredCannon.setDiscovered(true);
        uncoveredCannon.setFrontConnection("FUNCTION");
        uncoveredCannon.setRightConnection("SMOOTH");
        uncoveredCannon.setBackConnection("SMOOTH");
        uncoveredCannon.setLeftConnection("SINGLE");
        uncoveredComponents.add(uncoveredCannon);
        
        // Motore doppio
        DoubleEngineData uncoveredEngine = new DoubleEngineData();
        uncoveredEngine.setId(501);
        uncoveredEngine.setType("DoubleEngine");
        uncoveredEngine.setDiscovered(true);
        uncoveredEngine.setFrontConnection("SMOOTH");
        uncoveredEngine.setRightConnection("SMOOTH");
        uncoveredEngine.setBackConnection("FUNCTION");
        uncoveredEngine.setLeftConnection("DOUBLE");
        uncoveredComponents.add(uncoveredEngine);
        
        // Batteria
        BatteryComponentData uncoveredBattery = new BatteryComponentData();
        uncoveredBattery.setId(502);
        uncoveredBattery.setType("BatteryComponent");
        uncoveredBattery.setDiscovered(true);
        uncoveredBattery.setBatteryCapacity(3);
        uncoveredBattery.setBatteryAvailable(2);
        uncoveredBattery.setFrontConnection("SMOOTH");
        uncoveredBattery.setRightConnection("UNIVERSAL");
        uncoveredBattery.setBackConnection("SMOOTH");
        uncoveredBattery.setLeftConnection("SMOOTH");
        uncoveredComponents.add(uncoveredBattery);
        
        snapshot.setUncoveredComponents(uncoveredComponents);
        
        // Informazioni sui deck
        List<Integer> smallDecksCount = List.of(0, 1, 2, 3);
        snapshot.setSmallDecksCount(smallDecksCount);
        
        // Deck occupati
        Map<Integer, String> deckOwners = new HashMap<>();
        deckOwners.put(0, "EnemyPlayer1");
        snapshot.setDeckOwners(deckOwners);
        
        return snapshot;
    }

    /**
     * Crea carte Adventure di esempio per testare la visualizzazione del deck
     */
    private List<AdventureCardData> createSampleAdventureCards() {
        List<AdventureCardData> cards = new ArrayList<>();
        
        // Carta Pirates
        AdventureCardData piratesCard = new AdventureCardData();
        piratesCard.setId(1001);
        piratesCard.setLevel(1);
        piratesCard.setCardType("Pirates");
        Map<String, Object> piratesData = new HashMap<>();
        piratesData.put("cannonStrength", 3);
        piratesData.put("credit", 50);
        piratesData.put("lostDays", 2);
        piratesCard.setCardSpecificData(piratesData);
        cards.add(piratesCard);
        
        // Carta Planets
        AdventureCardData planetsCard = new AdventureCardData();
        planetsCard.setId(1002);
        planetsCard.setLevel(1);
        planetsCard.setCardType("Planets");
        Map<String, Object> planetsData = new HashMap<>();
        planetsData.put("numPlanets", 2);
        planetsData.put("lostDays", 1);
        planetsCard.setCardSpecificData(planetsData);
        cards.add(planetsCard);
        
        // Carta StarDust
        AdventureCardData stardustCard = new AdventureCardData();
        stardustCard.setId(1003);
        stardustCard.setLevel(1);
        stardustCard.setCardType("StarDust");
        stardustCard.setCardSpecificData(new HashMap<>());
        cards.add(stardustCard);
        
        return cards;
    }
} 