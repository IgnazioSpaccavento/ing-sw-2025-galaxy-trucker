package org.example.AdventureCard;

import org.example.*;
import org.example.Components.Cabine;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static java.awt.Color.*;
import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

public class AbandonedStationTest {
    private Game game;
    private AbandonedStation card;
    private List<MutablePair<Player, Integer>> ranking;
    private Player player1;
    private Player player2;

    @BeforeEach
    void setUp(){
        player1 = new Player("Michele", red, 1);
        player2 = new Player("Lorna", green, 1);

        MutablePair<Player, Integer> p1 = new MutablePair<>(player1, 1);
        ranking = new ArrayList<>();
        ranking.add(p1);

        game = new Game();
        game.setRanking(ranking);

        List<Color> cargos = new ArrayList<>();
        cargos.add(Color.RED);
        cargos.add(Color.GREEN);
        cargos.add(Color.BLUE);
        card = new AbandonedStation(3, 1, cargos, 3, 1);
    }

    @Test
    void testPlayCardWithNoQualifiedPlayers(){
        card.playCard(this.game);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPlayCardWithQualifiedPlayers(){
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        ranking.add(p2);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        Cabine cabine2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship1.putComponent(7, 6, cabine1);
        ship2.putComponent(7, 6, cabine2);

        cabine1.setNumAstronauts(3);
        cabine2.setNumAstronauts(4);

        card.playCard(game);
        assertEquals("LandStation", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testPhases(){
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        ranking.add(p2);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        Cabine cabine2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship1.putComponent(7, 6, cabine1);
        ship2.putComponent(7, 6, cabine2);

        cabine1.setNumAstronauts(3);
        cabine2.setNumAstronauts(4);

        card.playCard(game);
        assertEquals("LandStation", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("CargoStation", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testNextStateWithEmptyPhases() {
        card.playCard(game);
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testGetLostDays(){
        assertEquals(1, card.getLostDays());
    }

    @Test
    void testGetNeededAstros() {
        assertEquals(3, card.getNeededAstros());
    }

    @Test
    void testGetCargoList() {
        List<Color> expectedCargos = List.of(Color.RED, Color.GREEN, Color.BLUE);
        assertEquals(expectedCargos, card.getCargoList());
    }

    @Test
    void testSetAndGetCurrentLandingPlayer() {
        assertEquals(-1, card.getCurrentLandingPlayer());

        card.setCurrentLandingPlayer(0);
        assertEquals(0, card.getCurrentLandingPlayer());

        card.setCurrentLandingPlayer(5);
        assertEquals(5, card.getCurrentLandingPlayer());
    }

    @Test
    void testCreateSpecificData() {
        Map<String, Object> data = card.createSpecificData();

        assertNotNull(data);
        assertEquals(3, data.get("neededAstros"));
        assertEquals(1, data.get("lostDays"));

        @SuppressWarnings("unchecked")
        List<String> cargoNames = (List<String>) data.get("cargos");
        assertNotNull(cargoNames);
        assertEquals(3, cargoNames.size());
        assertTrue(cargoNames.contains("java.awt.Color[r=255,g=0,b=0]"));
        assertTrue(cargoNames.contains("java.awt.Color[r=0,g=255,b=0]"));
        assertTrue(cargoNames.contains("java.awt.Color[r=0,g=0,b=255]"));
    }

    @Test
    void testConstructorWithEmptyCargos() {
        List<Color> emptyCargos = new ArrayList<>();
        AbandonedStation emptyCard = new AbandonedStation(2, 3, emptyCargos, 5, 2);

        assertEquals(2, emptyCard.getNeededAstros());
        assertEquals(3, emptyCard.getLostDays());
        assertTrue(emptyCard.getCargoList().isEmpty());
        assertEquals(-1, emptyCard.getCurrentLandingPlayer());
    }

    @Test
    void testPlayCardSetsGameReference() {
        assertNull(card.game);
        card.playCard(game);
        assertEquals(game, card.game);
    }

    @Test
    void testPlayCardWithPartiallyQualifiedPlayers() {
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        ranking.add(p2);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        Cabine cabine2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship1.putComponent(7, 6, cabine1);
        ship2.putComponent(7, 6, cabine2);

        cabine1.setNumAstronauts(3);
        cabine2.setNumAstronauts(1);

        card.playCard(game);
        assertEquals("LandStation", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testCargoListIsIndependent() {
        List<Color> originalCargos = new ArrayList<>();
        originalCargos.add(Color.RED);
        originalCargos.add(Color.BLUE);

        AbandonedStation testCard = new AbandonedStation(1, 1, originalCargos, 10, 1);

        originalCargos.add(Color.GREEN);

        assertEquals(2, testCard.getCargoList().size());
        assertFalse(testCard.getCargoList().contains(Color.GREEN));
    }

    @Test
    void testMultipleNextStateCalls() {
        MutablePair<Player, Integer> p2 = new MutablePair<>(player2, 2);
        ranking.add(p2);

        Ship ship1 = new ShipOne();
        Ship ship2 = new ShipOne();
        player1.setShip(ship1);
        player2.setShip(ship2);

        Cabine cabine1 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        Cabine cabine2 = new Cabine(SMOOTH, SMOOTH, SMOOTH, SMOOTH, -1, false);
        ship1.putComponent(7, 6, cabine1);
        ship2.putComponent(7, 6, cabine2);

        cabine1.setNumAstronauts(3);
        cabine2.setNumAstronauts(4);

        card.playCard(game);
        assertEquals("LandStation", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("CargoStation", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());

        card.nextState();
        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName());
    }

    @Test
    void testDifferentAstroRequirements() {
        List<Color> testCargos = List.of(Color.YELLOW);

        AbandonedStation lowReqCard = new AbandonedStation(1, 2, testCargos, 20, 3);
        assertEquals(1, lowReqCard.getNeededAstros());

        AbandonedStation highReqCard = new AbandonedStation(10, 5, testCargos, 21, 3);
        assertEquals(10, highReqCard.getNeededAstros());
    }
}