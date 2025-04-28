package org.example.States.CombatZone.ZoneThree;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Dimension.SMALL;
import static org.example.EnumerationType.Direction.BACK;
import static org.example.EnumerationType.Direction.FRONT;
import static org.example.EnumerationType.Direction.RIGHT;
import org.example.Game;
import org.example.Player;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class DefendCannonFireStateTest {
    private Game game;
    private DefendCannonFireState defendCannonFireState;
    private Player player1, player2, player3;
    private CombatZone combatZone;
    private BatteryComponent battery1, battery2, battery3, battery4, battery5;
    private Shield shield1, shield2;
    private List<CannonFire> cannonFires;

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
        battery1 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 1);
        battery2 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery3 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery4 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);
        battery5 = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, 2);


        shield1 = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 3);
        shield2 = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4);
        shield2.shiftClockWise90();
        shield2.shiftClockWise90();

        player3.getShip().putComponent(5, 8, battery1);
        player3.getShip().putComponent(6, 8, battery2);
        player3.getShip().putComponent(6, 9, battery3);
        player3.getShip().putComponent(7, 9, battery4);
        player3.getShip().putComponent(7, 8, battery5);

        player3.getShip().putComponent(5, 7, shield1);
        player3.getShip().putComponent(8, 8, shield2);

        // Inizializzazione cannonFires
        cannonFires = new ArrayList<>();
        cannonFires.add(new CannonFire(FRONT, BIG));
        cannonFires.add(new CannonFire(FRONT, SMALL));
        cannonFires.add(new CannonFire(RIGHT, SMALL));
        cannonFires.add(new CannonFire(BACK, BIG));

        // Inizializzazione della carta CombatZone
        combatZone = new CombatZone(1, 1,
                CombatZone.Cause.CANNON, CombatZone.Effect.DAY, 2,
                CombatZone.Cause.ENGINE, CombatZone.Effect.CARGO, 3,
                CombatZone.Cause.CANNON, CombatZone.Effect.CANNONFIRE,
                cannonFires);

        // Impostazione dei giocatori nella CombatZone
        combatZone.setPlayerThree(player3);
        
        // Inizializzazione dello stato
        defendCannonFireState = new DefendCannonFireState(game, combatZone);
    }

    @Test
    void activate() {
        assertThrows(IllegalArgumentException.class, () -> defendCannonFireState.activate(player1, battery1));
        assertThrows(IllegalArgumentException.class, () -> defendCannonFireState.activate(player3, battery1));
        defendCannonFireState.dices = 1;
        assertDoesNotThrow(() -> defendCannonFireState.activate(player3, battery1));
        defendCannonFireState.dices = 1;
        assertThrows(IllegalArgumentException.class,() -> defendCannonFireState.activate(player3, battery1));

    }

    @Test
    void throwDices() {
        assertThrows(IllegalArgumentException.class, () -> defendCannonFireState.throwDices(player1));

    }

    @Test
    void testInvalidOperations() {
        // Test operazioni non valide in questo stato
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.removeCargo(player1, 0, null, 0, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseCabineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.addCargos(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.addAstronaut(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.addBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.addCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.bookComponent(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseBrownAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseCabine(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseCabineComponent(player1, null, 1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseCargoHoldComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseCargoToAdd(player1, Color.RED));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseEngineComponent(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.choosePlanet(player1, 1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.chooseToAttack(player1, true));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declareCabines(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declareCannonPower(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declareDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declareEnginePower(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declarePurpleAlien(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.declareSingleCannon(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.deselectDoubleCannon(player1, null, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.deselectDoubleEngine(player1, null, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.drawCard(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.endState(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.finishAction(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.goBack(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.land(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.landOnStation(player1, true));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.landToShip(player1, true));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.pass(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.pickDeck(player1, 1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.putComponent(player1, 1, 1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.removeBattery(player1, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.removeCargo(player1, Color.RED, null));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.shiftClockWise90(player1));
        assertThrows(IllegalStateException.class, () -> defendCannonFireState.takeComponent(player1));
    }

}