package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleEngine;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DeclareEnginePowerStateTest {
    private Game game;
    private DeclareEnginePowerState declareEnginePowerState;
    private Player player1, player2, player3;
    private CombatZone combatZone;
    private BatteryComponent battery1, battery2, battery3;
    private DoubleEngine doubleEngine1, doubleEngine2, doubleEngine3;
    private SingleEngine singleEngine1, singleEngine2;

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
        
        doubleEngine1 = new DoubleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4);
        doubleEngine2 = new DoubleEngine(SMOOTH, UNIVERSAL, FUNCTION, UNIVERSAL, 5);
        doubleEngine3 = new DoubleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 6);
        
        singleEngine1 = new SingleEngine(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 7);
        singleEngine2 = new SingleEngine(SMOOTH, FUNCTION, UNIVERSAL, UNIVERSAL, 8);

        // Player1 ha motori doppi e batterie
        player1.getShip().putComponent(1, 1, doubleEngine1);
        player1.getShip().putComponent(2, 1, doubleEngine3);
        player1.getShip().putComponent(3, 1, battery1);
        player1.getShip().putComponent(4, 1, singleEngine1);
        
        // Player2 ha motori doppi e batterie
        player2.getShip().putComponent(1, 1, doubleEngine2);
        player2.getShip().putComponent(2, 1, battery2);
        player2.getShip().putComponent(3, 1, singleEngine2);
        
        // Player3 non ha motori doppi (ma ha un cannone singolo)
        player3.getShip().putComponent(1, 1, battery3);
        player3.getShip().putComponent(2, 1, singleEngine2);

        // Inizializzazione della carta CombatZone
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 3,
                CombatZone.Cause.CANNON, CombatZone.Effect.CARGO,
                null);

        
        // Inizializza il DeclareEnginePowerState
        declareEnginePowerState = new DeclareEnginePowerState(game, combatZone);

    }

    @Test
    void addBattery() {
        // Test aggiunta batteria quando il giocatore è già pronto
        declareEnginePowerState.ready.add(player1);
        assertThrows(IllegalStateException.class, () ->
                declareEnginePowerState.addBattery(player1, battery1));

        // Reset dello stato ready per i prossimi test
        declareEnginePowerState.ready.remove(player1);

        // Test aggiunta batteria valida
        assertDoesNotThrow(() -> declareEnginePowerState.addBattery(player1, battery1));
        
        // Verifica che la batteria sia stata aggiunta correttamente
        assertEquals(1, declareEnginePowerState.battery.get(player1).size());
        
        // Test aggiunta batteria più volte
        assertDoesNotThrow(() -> declareEnginePowerState.addBattery(player1, battery1));
        
        // Verifica che il valore della batteria sia incrementato
        assertEquals(2, declareEnginePowerState.battery.get(player1).get(0).getValue());
    }

    @Test
    void deselectDoubleEngine() {
        // Test deselezione motore quando il giocatore è già pronto
        declareEnginePowerState.ready.add(player1);
        assertThrows(IllegalStateException.class, () ->
                declareEnginePowerState.deselectDoubleEngine(player1, doubleEngine1));

        // Reset dello stato ready per i prossimi test
        declareEnginePowerState.ready.remove(player1);

        // Test selezione motore (FUNCTION)
        assertDoesNotThrow(() -> declareEnginePowerState.deselectDoubleEngine(player1, doubleEngine1));
        
        // Verifica che il motore sia stato aggiunto e la potenza sia aumentata
        assertEquals(1, declareEnginePowerState.engine.get(player1).size());
        assertEquals(3.0, declareEnginePowerState.power.get(player1)); // 1 (iniziale) + 2 (motore FUNCTION)
        
        // Test deselezione dello stesso motore
        assertDoesNotThrow(() -> declareEnginePowerState.deselectDoubleEngine(player1, doubleEngine1));
        
        // Verifica che il motore sia stato rimosso e la potenza sia diminuita
        assertEquals(0, declareEnginePowerState.engine.get(player1).size());
        assertEquals(1.0, declareEnginePowerState.power.get(player1)); // Torna al valore iniziale
        
        // Test selezione motore (SMOOTH)
        assertDoesNotThrow(() -> declareEnginePowerState.deselectDoubleEngine(player2, doubleEngine2));
        
        // Verifica che il motore sia stato aggiunto e la potenza sia aumentata
        assertEquals(1, declareEnginePowerState.engine.get(player2).size());
        assertEquals(1.5, declareEnginePowerState.power.get(player2)); // 0.5 (iniziale) + 1 (motore SMOOTH)
    }

    @Test
    void ready() {
        // Player3 non ha motori doppi e dovrebbe essere già pronto
        assertTrue(declareEnginePowerState.ready.contains(player3));
        
        // Test ready quando il giocatore è già pronto
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.ready(player3));
        
        // Test ready quando il numero di batterie e motori non coincide
        declareEnginePowerState.deselectDoubleEngine(player1, doubleEngine1);
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.ready(player1));
        
        // Aggiungi batteria per bilanciare
        declareEnginePowerState.addBattery(player1, battery1);
        
        // Ora ready dovrebbe funzionare
        declareEnginePowerState.ready(player1);
        
        // Verifica che il giocatore sia ora pronto
        assertTrue(declareEnginePowerState.ready.contains(player1));
        
        // Aggiungi motore e batteria per player2 e fai ready
        declareEnginePowerState.deselectDoubleEngine(player2, doubleEngine2);
        declareEnginePowerState.addBattery(player2, battery2);
        
    }
    
    @Test
    void playerSelectionLogic() {
        // Test indiretto della logica di selezione attraverso la verifica dei valori nelle Map
        
        // Valore iniziale: Player1 ha potenza 1.0, player2 e player3 hanno potenza 0.5
        assertEquals(1.0, declareEnginePowerState.power.get(player1));
        assertEquals(0.5, declareEnginePowerState.power.get(player2));
        assertEquals(0.5, declareEnginePowerState.power.get(player3));
        
        // Aggiungi motore FUNCTION (potenza +2) a player1
        declareEnginePowerState.deselectDoubleEngine(player1, doubleEngine1);
        assertEquals(3.0, declareEnginePowerState.power.get(player1));
        
        // Aggiungi motore SMOOTH (potenza +1) a player2
        declareEnginePowerState.deselectDoubleEngine(player2, doubleEngine2);
        assertEquals(1.5, declareEnginePowerState.power.get(player2));
        
        // Ora player3 ha la potenza minore (0.5)
        Double minPower = Double.MAX_VALUE;
        Player playerWithMinPower = null;
        
        for (Player p : declareEnginePowerState.power.keySet()) {
            if (declareEnginePowerState.power.get(p) < minPower) {
                minPower = declareEnginePowerState.power.get(p);
                playerWithMinPower = p;
            }
        }
        
        assertEquals(player3, playerWithMinPower);
        
        // Rimuovi il motore da player2 per riportarlo a potenza 0.5
        declareEnginePowerState.deselectDoubleEngine(player2, doubleEngine2);
        assertEquals(0.5, declareEnginePowerState.power.get(player2));
        
        // Ora player2 e player3 hanno la stessa potenza minima
        // La logica di DeclareEnginePowerState dovrebbe selezionare player2 essendo il primo nel ranking
        
        minPower = Double.MAX_VALUE;
        playerWithMinPower = null;
        int minRankingPosition = Integer.MAX_VALUE;
        
        for (int i = 0; i < game.getRanking().size(); i++) {
            Player p = game.getRanking().get(i).getKey();
            Double powerValue = declareEnginePowerState.power.get(p);
            
            if (powerValue < minPower || (powerValue.equals(minPower) && i < minRankingPosition)) {
                minPower = powerValue;
                playerWithMinPower = p;
                minRankingPosition = i;
            }
        }
        
        assertEquals(player2, playerWithMinPower);
    }
    
    @Test
    void testIllegalMethodCalls() {
        // Test operazioni non valide in questo stato
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeCargo(player1, Color.BLUE, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.takeBookedComponent(player1, 0));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.removeCargo(player1, 0, null, 0, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCabineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.addCargos(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseBrownAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCabine(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCabineComponent(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCargoHoldComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseEngineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declareCabines(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declareDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declarePurpleAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.declareSingleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.deselectDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.deselectDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.endState(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.finishAction(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.goBack(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.land(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.landOnStation(player1, true));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.landToShip(player1, true));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.pass(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> declareEnginePowerState.throwDices(player1));
    }
}