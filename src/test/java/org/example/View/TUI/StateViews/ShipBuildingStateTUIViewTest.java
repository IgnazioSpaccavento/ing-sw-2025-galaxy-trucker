package org.example.View.TUI.StateViews;

import org.example.Components.*;
import org.example.EnumerationType.ConnectionType;
import java.awt.Color;
import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.View.TUI.TUIScreenBuffer;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import org.example.Network.DTO.Component.SingleCannonData;
import org.example.Network.DTO.Component.DoubleEngineData;
import org.example.Network.DTO.Component.BatteryComponentData;

/**
 * Classe di test per ShipBuildingStateTUIView che testa il rendering di uno stato complesso
 * con nave completamente popolata, componenti scoperti, componente in mano e componenti prenotati.
 */
public class ShipBuildingStateTUIViewTest {

    @Test
    public void testComplexShipStateRendering() {
        System.out.println("=== TEST: Rendering di stato complesso della nave ===\n");
        
        // Crea il gioco e il giocatore
        Game game = createMockGame();
        Player player = createTestPlayer();
        
        // Popola completamente la nave
        populateCompleteShip(player.getShip());
        
        // Aggiungi componente in mano
        DoubleCannon componentInHand = new DoubleCannon(FUNCTION, DOUBLE, SMOOTH, SMOOTH, 999);
        player.getShip().takeComponent(componentInHand);
        
        // Aggiungi componenti prenotati
        Shield shield = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 1001);
        BatteryComponent battery = new BatteryComponent(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 1002, 3);
        player.getShip().bookComponent(shield);
        player.getShip().bookComponent(battery);
        
        // Crea snapshot con componenti scoperti
        ShipBuildingStateSnapshot snapshot = createComplexSnapshot();
        
        // Crea la vista e impostala
        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(game, player.getShip(), 1);
        GameStateSnapshot gameSnapshot = new GameStateSnapshot();
        gameSnapshot.setShipBuildingStateSnapshot(snapshot);
        view.setGameSnapshot(gameSnapshot);
        
        // Crea buffer per il rendering
        TUIScreenBuffer buffer = new TUIScreenBuffer(200, 50);
        
        // Renderizza la vista
        view.render(buffer, player, 0, 50);
        
        // Stampa il risultato
        System.out.println("RISULTATO DEL RENDERING:");
        System.out.println("========================");
        System.out.println(buffer.renderToString());
        
        System.out.println("\n=== DETTAGLI DELLO STATO TESTATO ===");
        System.out.println("✅ Nave completamente popolata con diversi tipi di componenti");
        System.out.println("✅ Componente in mano: DoubleCannon");
        System.out.println("✅ Due componenti prenotati: Shield e BatteryComponent");
        System.out.println("✅ Múltiples componenti scoperti disponibili");
        System.out.println("✅ Informazioni giocatore complete");
        System.out.println("✅ Test del rendering polimorfico delle ComponentViews");
    }

    /**
     * Crea un gioco mock per il test
     */
    private Game createMockGame() {
        return new Game();
    }

    /**
     * Crea un giocatore di test con crediti
     */
    private Player createTestPlayer() {
        Player player = new Player("TestPlayer", Color.BLUE, 1);
        player.setCredit(150);
        return player;
    }

    /**
     * Popola completamente la nave con diversi tipi di componenti
     */
    private void populateCompleteShip(Ship ship) {
        // Cabina centrale (5,7)
        Cabine centralCabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, true);
        centralCabin.addAlien(Color.BLACK); // Alieno marrone
        ship.putComponent(5, 7, centralCabin);

        // Cabine laterali con alieni
        Cabine leftCabin = new Cabine(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 2, false);
        leftCabin.addAlien(Color.PINK); // Alieno viola
        ship.putComponent(5, 6, leftCabin);

        Cabine rightCabin = new Cabine(SMOOTH, SMOOTH, UNIVERSAL, SMOOTH, 3, false);
        rightCabin.addAlien(Color.BLACK); // Alieno marrone
        ship.putComponent(5, 8, rightCabin);

        // Motori
        SingleEngine singleEngine = new SingleEngine(SINGLE, SMOOTH, SMOOTH, FUNCTION, 4);
        ship.putComponent(6, 6, singleEngine);

        DoubleEngine doubleEngine = new DoubleEngine(DOUBLE, SMOOTH, SMOOTH, FUNCTION, 5);
        ship.putComponent(6, 8, doubleEngine);

        // Cannoni
        SingleCannon singleCannon = new SingleCannon(FUNCTION, SINGLE, SMOOTH, SMOOTH, 6);
        ship.putComponent(7, 5, singleCannon);

        DoubleCannon doubleCannon = new DoubleCannon(FUNCTION, DOUBLE, SMOOTH, SMOOTH, 7);
        ship.putComponent(7, 9, doubleCannon);

        // Batterie con capacità diverse
        BatteryComponent battery1 = new BatteryComponent(SMOOTH, UNIVERSAL, SMOOTH, SMOOTH, 8, 3);
        battery1.setAvailable(2); // 2/3 disponibile
        ship.putComponent(8, 6, battery1);

        BatteryComponent battery2 = new BatteryComponent(SMOOTH, SMOOTH, UNIVERSAL, SMOOTH, 9, 4);
        battery2.setAvailable(4); // 4/4 disponibile
        ship.putComponent(8, 8, battery2);

        // Scudi con direzioni diverse
        Shield shield1 = new Shield(FUNCTION, FUNCTION, SMOOTH, UNIVERSAL, 10);
        ship.putComponent(9, 7, shield1);

        // Supporto vitale
        VitalSupport vitalSupport = new VitalSupport(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 11, Color.PINK);
        ship.putComponent(6, 7, vitalSupport);

        // Cargo holds con contenuti diversi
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
     * Crea snapshot con componenti scoperti
     */
    private ShipBuildingStateSnapshot createComplexSnapshot() {
        ShipBuildingStateSnapshot snapshot = new ShipBuildingStateSnapshot();
        
        // Crea lista di componenti scoperti
        List<ComponentData> uncoveredComponents = new ArrayList<>();
        
        // Aggiungi alcuni componenti scoperti di esempio usando le implementazioni concrete
        SingleCannonData uncoveredCannon = new SingleCannonData();
        uncoveredCannon.setId(500);
        uncoveredCannon.setType("SingleCannon");
        uncoveredCannon.setDiscovered(true);
        uncoveredComponents.add(uncoveredCannon);
        
        DoubleEngineData uncoveredEngine = new DoubleEngineData();
        uncoveredEngine.setId(501);
        uncoveredEngine.setType("DoubleEngine");
        uncoveredEngine.setDiscovered(true);
        uncoveredComponents.add(uncoveredEngine);
        
        BatteryComponentData uncoveredBattery = new BatteryComponentData();
        uncoveredBattery.setId(502);
        uncoveredBattery.setType("BatteryComponent");
        uncoveredBattery.setDiscovered(true);
        uncoveredBattery.setBatteryCapacity(3);
        uncoveredBattery.setBatteryAvailable(2);
        uncoveredComponents.add(uncoveredBattery);
        
        snapshot.setUncoveredComponents(uncoveredComponents);
        
        return snapshot;
    }
}