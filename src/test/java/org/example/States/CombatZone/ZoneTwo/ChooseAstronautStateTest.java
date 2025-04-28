package org.example.States.CombatZone.ZoneTwo;

import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.CombatZone;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.DrawCardState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChooseAstronautStateTest {
    private Game game;
    private ChooseAstronautState chooseAstronautState;
    private Player player1;
    private Player player2;
    private Player player3;
    private CombatZone combatZone;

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

        // Configurazione delle navi con cabine e astronauti
        Ship ship1 = player1.getShip();
        Ship ship2 = player2.getShip();
        Ship ship3 = player3.getShip();

        // Player1 ha 2 astronauti (1 viola e 1 marrone)
        Cabine cabine1 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, false);
        Cabine cabine2 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2, false);
        cabine1.addAlien(Color.PINK); // Astronauta viola
        cabine2.addAlien(Color.BLACK); // Astronauta marrone
        ship1.putComponent(2, 2, cabine1);
        ship1.putComponent(1, 2, cabine2);
        ship1.setNumAstronaut(2);

        // Player2 ha 1 astronauta
        Cabine cabine3 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 3, false);
        cabine3.setNumAstronauts(1);
        ship2.putComponent(2, 2, cabine3);
        ship2.setNumAstronaut(1);

        // Player3 ha 3 astronauti
        Cabine cabine4 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4, false);
        Cabine cabine5 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5, false);
        Cabine cabine6 = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 6, false);
        cabine4.setNumAstronauts(2);
        cabine5.setNumAstronauts(1);
        ship3.putComponent(2, 2, cabine4);
        ship3.putComponent(1, 2, cabine5);
        ship3.putComponent(3, 2, cabine6);
        ship3.setNumAstronaut(3);

        // Inizializzazione della carta CombatZone
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 2,
                CombatZone.Cause.CANNON, CombatZone.Effect.CANNONFIRE,
                null);

        // Impostazione dei giocatori nella CombatZone
        combatZone.setPlayerTwo(player1);

        chooseAstronautState = new ChooseAstronautState(game, combatZone);
    }

    @Test
    void testRemoveAstronaut() {
        // Test rimozione astronauta quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () ->
                chooseAstronautState.removeAstronaut(player2, (Cabine) player1.getShip().getComponent(2, 2)));

        setUp();
        // Test rimozione astronauta quando è il turno del giocatore
        assertDoesNotThrow(() -> chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2)));
        chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
        chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
    }

    @Test
    void testReady() {
        // Test ready quando non è il turno del giocatore
        assertThrows(IllegalArgumentException.class, () -> chooseAstronautState.ready(player2));

        // Test ready quando il giocatore non ha rimosso abbastanza astronauti
        chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.ready(player1));

        setUp();
        // Test ready quando il giocatore ha rimosso abbastanza astronauti
        chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(2, 2));
        chooseAstronautState.removeAstronaut(player1, (Cabine) player1.getShip().getComponent(1, 2));
    }

    @Test
    void testInvalidOperations() {
        // Test operazioni non valide in questo stato
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeCargo(player1, 0, null, 0, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseCabineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addCargos(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.activate(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseBrownAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseCabine(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseCabineComponent(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseCargoHoldComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseEngineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareCabines(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareEnginePower(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declarePurpleAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.declareSingleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.deselectDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.deselectDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.endState(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.finishAction(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.goBack(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.land(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.landOnStation(player1, true));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.landToShip(player1, true));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.pass(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.removeCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.takeComponent(player1));
        assertThrows(IllegalStateException.class, () -> chooseAstronautState.throwDices(player1));
    }
}