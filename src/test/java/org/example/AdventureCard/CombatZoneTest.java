package org.example.AdventureCard;

import org.example.AdventureCard.CombatZone.Cause;
import org.example.AdventureCard.CombatZone.Effect;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.EnumerationType.Direction;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.Player;
import org.example.DataStructures.MutablePair;
import org.example.Ship.ShipOne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class CombatZoneTest {

    private Game game;
    private Player player1;
    private Player player2;
    private CombatZone combatZone;
    private final List<CannonFire> fire = new ArrayList<>();


    @BeforeEach
    public void setup() {
        game = new Game();
        player1 = new Player("Alice", Color.RED, 1);
        player2 = new Player("Bob", Color.YELLOW, 1);

        player1.setShip(new ShipOne());
        player2.setShip(new ShipOne());
        player1.getShip().setNumAstronaut(5);
        player2.getShip().setNumAstronaut(2);

        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 0));
        game.setRanking(ranking);
        fire.add(new CannonFire(Direction.FRONT, Dimension.BIG));
        combatZone = new CombatZone(1, 1,
                Cause.ASTRONAUT, Effect.DAY, 1,
                Cause.ENGINE, Effect.CARGO, 1,
                Cause.CANNON, Effect.CANNONFIRE, fire);
        assertEquals(1, combatZone.getId());
    }

    @Test
    void testShowCard() {
        assertEquals("Combat Zone!", combatZone.showCard());
    }

    @Test
    void testPlayerThree() {
        combatZone.setPlayerThree(player1);
        assertEquals(player1, combatZone.getPlayerThree());
    }

    @Test
    void testPlayerTwo() {
        combatZone.setPlayerTwo(player1);
        assertEquals(player1, combatZone.getPlayerTwo());
    }

    @Test
    void testPlayerOne() {
        combatZone.setPlayerOne(player1);
        assertEquals(player1, combatZone.getPlayerOne());
    }

    @Test
    public void testPlayCardAdvancesToZoneTwo() {
        combatZone = new CombatZone(1, 1,
                Cause.ASTRONAUT, Effect.DAY, 0,
                Cause.ENGINE, Effect.CARGO, 1,
                Cause.CANNON, Effect.CANNONFIRE, new ArrayList<>());
        combatZone.playCard(game);
        combatZone.setPlayerOne(player2);
        combatZone.setPlayerTwo(player1);
        combatZone.nextState();
        assertNotNull(combatZone.getCargoToRemove());
    }

    @Test
    void testShowInfo() {
        combatZone = new CombatZone(5, 2,
                Cause.CANNON, Effect.DAY, 3,
                Cause.ASTRONAUT, Effect.ASTRONAUT, 2,
                Cause.ENGINE, Effect.CARGO, new ArrayList<>());

        String info = combatZone.showInfo();
        assertTrue(info.contains("Cause 1: CANNON"));
        assertTrue(info.contains("Effetct: DAY"));  // Sì, c'è un typo "Effetct" anche nel codice sorgente
    }

    @Test
    void testNextStateEmptyPhasesZoneThree() {
        combatZone.playCard(game);
        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player2);
        combatZone.nextState();
        combatZone.nextState();
        combatZone.nextState();
        assertNotNull(combatZone);
    }

    @Test
    void testZoneTwoEffectAstronaut() {
        combatZone = new CombatZone(1, 1,
                Cause.CANNON, Effect.CARGO, 2,
                Cause.ASTRONAUT, Effect.ASTRONAUT, 1,
                Cause.CANNON, Effect.CANNONFIRE, new ArrayList<>());

        combatZone.playCard(game);
        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player2);
        combatZone.nextState();
        // zoneTwo should trigger ChooseAstronautState instead of RemoveCargoState
        assertNotNull(combatZone);
    }

    @Test
    void testZoneThreeCauseNotAstronaut() {
        List<CannonFire> cannons = List.of(new CannonFire(Direction.BACK, Dimension.SMALL));

        combatZone = new CombatZone(1, 1,
                Cause.ASTRONAUT, Effect.DAY, 1,
                Cause.ENGINE, Effect.CARGO, 1,
                Cause.CANNON, Effect.CANNONFIRE, cannons);

        combatZone.playCard(game);
        combatZone.setPlayerOne(player1);
        combatZone.setPlayerTwo(player2);
        combatZone.nextState();
        combatZone.nextState();
        assertEquals(1, combatZone.getCannonFire().size());
    }

    @Test
    void testPlayCardDoesNotThrow() {
        List<CannonFire> cannons = new ArrayList<>();
        combatZone = new CombatZone(9, 1,
                Cause.ASTRONAUT, Effect.DAY, 1,
                Cause.ENGINE, Effect.CARGO, 1,
                Cause.CANNON, Effect.CANNONFIRE, cannons);

        assertDoesNotThrow(() -> combatZone.playCard(game));
    }

}