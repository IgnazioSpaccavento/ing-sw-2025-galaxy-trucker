package org.example.States.CombatZone;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeclareCannonStateTest {
    private Game game;
    private DeclareCannonState declareCannonState;
    private Player player1, player2, player3;
    private CombatZone combatZone;
    private BatteryComponent battery1, battery3, battery2;
    private DoubleCannon doubleCannon1, doubleCannon2, doubleCannon3;
    private SingleCannon singleCannon, singleCannon1;

    @BeforeEach
    void setUp() {
        game = new Game();
        player1 = new Player("Player1", Color.RED, 1);
        player2 = new Player("Player2", Color.BLUE, 1);
        player3 = new Player("Player3", Color.GREEN, 1);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        ranking.add(new MutablePair<>(player3, 2));
        game.setRanking(ranking);

        // Configurazione delle navi con cannoni e batterie
        // Inizializzazione componenti
        battery3 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 7, 2);
        battery1 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, 2);
        battery2 = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, 1);
        doubleCannon1 = new DoubleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3);
        singleCannon1 = new SingleCannon(ConnectionType.UNIVERSAL, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5);
        doubleCannon2 = new DoubleCannon(ConnectionType.SMOOTH, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4);
        doubleCannon3 = new DoubleCannon(ConnectionType.SMOOTH, ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 6);
        singleCannon = new SingleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 8);

        // Player1 ha un cannone singolo e un cannone doppio
        player1.getShip().putComponent(1, 1, singleCannon);
        player1.getShip().putComponent(2, 2, doubleCannon1);
        player1.getShip().putComponent(4, 2, doubleCannon3);
        player1.getShip().putComponent(3, 3, battery1);
        player1.getShip().putComponent(4, 3, battery3);


        // Player2 ha un cannone doppio
        player2.getShip().putComponent(1, 1, doubleCannon2);
        player2.getShip().putComponent(2, 2, singleCannon1);
        player2.getShip().putComponent(2, 2, battery2);

        // Player3 non ha cannoni doppi

        // Inizializzazione della carta CombatZone
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.ASTRONAUT, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        // Inizializza il campo game della carta
        combatZone.playCard(game);

        // Crea il DeclareCannonState
        declareCannonState = new DeclareCannonState(game, combatZone, 1);
    }

    @Test
    void addBattery() {
        // Test aggiunta batterie quando il giocatore è già pronto
        declareCannonState.ready.add(player1);
        assertThrows(IllegalStateException.class, () ->
                declareCannonState.addBattery(player1, battery1));

        // Reset dello stato per i prossimi test
        setUp();

        // Test aggiunta batteria quando il giocatore non è pronto
        assertThrows(IllegalArgumentException.class, () ->
                declareCannonState.addBattery(player1, battery2));
        assertDoesNotThrow(() -> declareCannonState.addBattery(player1, battery3));
        assertDoesNotThrow(() -> declareCannonState.addBattery(player1, battery1));
        assertDoesNotThrow(() -> declareCannonState.addBattery(player1, battery1));
        assertDoesNotThrow(() -> declareCannonState.addBattery(player1, battery1));

    }

    @Test
    void declareDoubleCannon() {
        // Test dichiarazione cannone quando il giocatore è già pronto
        declareCannonState.ready.add(player1);
        assertThrows(IllegalArgumentException.class, () ->
                declareCannonState.declareDoubleCannon(player1, doubleCannon1));

        assertThrows(IllegalArgumentException.class, () ->
                declareCannonState.declareDoubleCannon(player2, doubleCannon1));

        // Reset dello stato per i prossimi test
        setUp();

        // Test dichiarazione cannone quando il giocatore non è pronto
        // Aggiungiamo il cannone (incremento della potenza)
        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon1));
        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon3));

        // Test rimozione del cannone precedentemente aggiunto (decremento della potenza)
        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player1, doubleCannon1));

        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player2, doubleCannon2));

        // Test rimozione del cannone precedentemente aggiunto (decremento della potenza)
        assertDoesNotThrow(() -> declareCannonState.declareDoubleCannon(player2, doubleCannon2));
    }

    @Test
    void ready() {
        // Test ready quando il giocatore è già pronto
        declareCannonState.ready.add(player1);
        assertThrows(IllegalStateException.class, () -> declareCannonState.ready(player1));

        // Reset dello stato per i prossimi test
        setUp();

        // Test ready quando il numero di batterie e cannoni non coincide
        declareCannonState.declareDoubleCannon(player1, doubleCannon1);
        assertThrows(IllegalStateException.class, () -> declareCannonState.ready(player1));

        // Player3 non ha cannoni doppi e dovrebbe essere già pronto dopo l'inizializzazione
        assertTrue(declareCannonState.ready.contains(player3));
        declareCannonState.ready(player2);

        // Test parziale: testiamo solo che non ci siano eccezioni quando si chiama ready
        // senza testare la completa esecuzione di nextState, che richiede più setup
        setUp();

        declareCannonState = new DeclareCannonState(game, combatZone, 1);

        declareCannonState.declareDoubleCannon(player1, doubleCannon1);
        declareCannonState.addBattery(player1, battery1);

        assertDoesNotThrow(() -> declareCannonState.ready(player1));
    }

    @Test
    public void testAllMethodsThrowIllegalStateException() {

        assertThrows(IllegalStateException.class, () -> declareCannonState.activate(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.addAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.addCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.addCargos(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseBrownAlien(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseCabine(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseCabineComponent(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false), 1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseCabineComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseCargoHoldComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseCargoToAdd(player1, Color.BLUE));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseEngineComponent(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.choosePlanet(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareCannonState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> declareCannonState.declareCabines(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.declareEnginePower(player1, List.of()));
        assertThrows(IllegalStateException.class, () -> declareCannonState.declarePurpleAlien(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.declareSingleCannon(player1, new SingleCannon(FUNCTION, SMOOTH, SMOOTH,SMOOTH, 1)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.deselectDoubleEngine(player1, new DoubleEngine(SMOOTH, SMOOTH, SMOOTH, FUNCTION, 1), new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.endState(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.finishAction(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.goBack(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.land(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.landOnStation(player1, true));
        assertThrows(IllegalStateException.class, () -> declareCannonState.landToShip(player1, true));
        assertThrows(IllegalStateException.class, () -> declareCannonState.pass(player1));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeAstronaut(player1, new Cabine(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeBattery(player1, new BatteryComponent(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeCargo(player1, Color.BLUE, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.removeCargo(player1, 0, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2), 1, new CargoHold(SMOOTH, SMOOTH, SMOOTH, UNIVERSAL, 1, false, 2)));
        assertThrows(IllegalStateException.class, () -> declareCannonState.throwDices(player1));
    }
}