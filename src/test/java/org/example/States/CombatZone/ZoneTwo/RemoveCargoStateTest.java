package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class RemoveCargoStateTest {
    private Game game;
    private RemoveCargoState removeCargoState;
    private Player player1, player2, player3;
    private CombatZone combatZone;
    private BatteryComponent battery1, battery2, battery3;
    private CargoHold cargoHold1, cargoHold2;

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

        // Inizializzazione componenti
        battery1 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 3);
        battery2 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery3 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 3, 1);
        
        cargoHold1 = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4, false, 3);
        cargoHold2 = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 5, false, 2);

        // Player1 ha un cargo hold con cargo e batterie
        player1.getShip().putComponent(1, 1, cargoHold1);
        player1.getShip().putComponent(2, 2, battery1);
        
        // Player2 ha cargo hold con cargo e batterie (sarà il playerWeak)
        player2.getShip().putComponent(1, 1, cargoHold2);
        player2.getShip().putComponent(2, 1, battery2);
        player2.getShip().putComponent(2, 2, battery3);
        
        // Aggiungi cargo ai cargo holds
        cargoHold1.addCargo(Color.YELLOW);
        cargoHold1.addCargo(Color.BLUE);
        cargoHold2.addCargo(Color.YELLOW);
        cargoHold2.addCargo(Color.GREEN);

        // Inizializzazione della carta CombatZone
        List<Color> cargoToRemove = new ArrayList<>();
        cargoToRemove.add(Color.YELLOW);
        cargoToRemove.add(Color.GREEN);
        
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 3,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        // Imposta player2 come playerWeak
        combatZone.setPlayerTwo(player2);
        
        // Imposta la lista di cargo da rimuovere
        for (Color c : cargoToRemove) {
            combatZone.getCargoToRemove().add(c);
        }
        
        // Inizializza il RemoveCargoState
        removeCargoState = new RemoveCargoState(game, combatZone);
        
        // Inizializza manualmente cargoRemoved che è null nel costruttore della classe
        removeCargoState.cargoRemoved = new java.util.HashMap<>();
    }

    @Test
    void removeCargo() {
        // Test rimozione cargo con giocatore sbagliato
        assertThrows(IllegalArgumentException.class, () ->
                removeCargoState.removeCargo(player1, Color.GREEN, cargoHold1));
        
        // Test rimozione cargo con colore non presente nel cargo hold
        assertThrows(IllegalArgumentException.class, () ->
                removeCargoState.removeCargo(player2, Color.BLUE, cargoHold2));
        
        // Test rimozione cargo valido
        assertDoesNotThrow(() -> removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2));
        
        // Test rimozione di altro cargo valido
        assertDoesNotThrow(() -> removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2));
        
        // Dopo la rimozione di tutti i cargo, cargoAllRemoved dovrebbe essere true
        assertTrue(removeCargoState.cargoAllRemoved);

        setUp();

        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);

        assertThrows(IllegalArgumentException.class, () -> removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2));
    }
    
    @Test
    void removeBattery() {
        // Rimuovi prima tutti i cargo per permettere la rimozione delle batterie
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        assertThrows(IllegalArgumentException.class, () -> removeCargoState.removeBattery(player2, battery2));
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        
        // Test rimozione batteria con giocatore sbagliato
        assertThrows(IllegalArgumentException.class, () ->
                removeCargoState.removeBattery(player1, battery1));
        
        // Test rimozione batteria quando cargo non sono stati tutti rimossi
        assertTrue(removeCargoState.cargoAllRemoved, "I cargo dovrebbero essere stati tutti rimossi");
        
        // Test rimozione batteria valida
        assertDoesNotThrow(() -> removeCargoState.removeBattery(player2, battery2));
        
        // Test rimozione altra batteria valida
        assertDoesNotThrow(() -> removeCargoState.removeBattery(player2, battery3));
    }
    
    @Test
    void addCargo() {
        // Rimuovi e poi aggiungi cargo
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        
        // Test aggiunta cargo con giocatore sbagliato
        assertThrows(IllegalArgumentException.class, () ->
                removeCargoState.addCargo(player1, Color.GREEN, cargoHold1));
        
        // Test aggiunta cargo che non è stato rimosso
        assertThrows(IllegalArgumentException.class, () ->
                removeCargoState.addCargo(player2, Color.YELLOW, cargoHold2));
        
        // Test aggiunta cargo valida
        assertDoesNotThrow(() -> removeCargoState.addCargo(player2, Color.GREEN, cargoHold2));
    }
    
    @Test
    void ready() {
        // Iniziamo rimuovendo i cargo che servono per soddisfare cargoToRemove
        removeCargoState.removeCargo(player2, Color.GREEN, cargoHold2);
        removeCargoState.removeCargo(player2, Color.YELLOW, cargoHold2);
        
        // Test ready con giocatore sbagliato
        assertThrows(IllegalArgumentException.class, () -> removeCargoState.ready(player1));
        
        // Test ready quando non tutte le batterie sono state rimosse
        assertThrows(IllegalArgumentException.class, () -> removeCargoState.ready(player2));
        
        // Rimuovi il numero richiesto di batterie (3 - 2 cargo = 1 batteria)
        removeCargoState.removeBattery(player2, battery3);

    }
    
    @Test
    void testIllegalMethodCalls() {
        // Test operazioni non valide in questo stato
        assertThrows(IllegalStateException.class, () -> removeCargoState.removeCargo(player1, 0, null, 0, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCabineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.addCargos(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.addBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseBrownAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCabine(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCabineComponent(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCargoHoldComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseEngineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareCabines(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareEnginePower(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declarePurpleAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.declareSingleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.deselectDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.deselectDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> removeCargoState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.endState(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.finishAction(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.goBack(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.land(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.landOnStation(player1, true));
        assertThrows(IllegalStateException.class, () -> removeCargoState.landToShip(player1, true));
        assertThrows(IllegalStateException.class, () -> removeCargoState.pass(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> removeCargoState.throwDices(player1));
    }
}