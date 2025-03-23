//package org.example.AdventureCard;
//
//import org.example.Components.CargoHold;
//import org.example.Components.Component;
//import org.example.Components.SpecialCargoHold;
//import org.example.DataStructures.MutablePair;
//import org.example.Player;
//import org.example.Ship.Ship;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//import java.awt.*;
//import java.util.ArrayList;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.*;
//
//class SmugglersTest {
//    private Smugglers smugglers;
//    private Player mockPlayer;
//    private Ship mockShip;
//
//    @BeforeEach
//    void setUp() {
//        mockPlayer = mock(Player.class);
//        mockShip = mock(Ship.class);
//        when(mockPlayer.getShip()).thenReturn(mockShip);
//
//        List<Color> cargo = new ArrayList<>();
//        cargo.add(Color.RED);
//        smugglers = new Smugglers(2, 1, cargo, 3);
//    }
//
//    @Test
//    void testConstructor_ValidValues() {
//        assertEquals(2, smugglers.getLostCargo());
//        assertEquals(3, smugglers.getCannonStrength());
//        assertEquals(1, smugglers.getCargo().size());
//    }
//
//    @Test
//    void testConstructor_InvalidLostCargo() {
//        assertThrows(IllegalArgumentException.class, () -> new Smugglers(0, 1, new ArrayList<>(), 2));
//    }
//
//    @Test
//    void testConstructor_InvalidLostDays() {
//        assertThrows(IllegalArgumentException.class, () -> new Smugglers(2, 0, new ArrayList<>(), 2));
//    }
//
//    @Test
//    void testPlayCard_OutcomeZero() {
//        List<MutablePair<Point, Integer>> batteries = new ArrayList<>();
//        batteries.add(new MutablePair<>(new Point(0, 0), 1));
//
//        List<MutablePair<Point, List<Color>>> cargo = new ArrayList<>();
//        List<Color> cargoList = new ArrayList<>();
//        cargoList.add(Color.RED);
//        cargo.add(new MutablePair<>(new Point(1, 1), cargoList));
//
//        CargoHold mockCargoHold = mock(CargoHold.class);
//        when(mockShip.getComponent(1, 1)).thenReturn(mockCargoHold);
//
//        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
//        ranking.add(new MutablePair<>(mockPlayer, 5));
//
//        smugglers.playCard(0, 0, batteries, cargo, new ArrayList<>(), ranking);
//
//        verify(mockShip, times(1)).removeBatteries(0, 0, 1);
//        verify(mockCargoHold, times(1)).removeCargo(Color.RED);
//    }
//
//    @Test
//    void testPlayCard_OutcomeOne() {
//        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
//        ranking.add(new MutablePair<>(mockPlayer, 5));
//
//        List<MutablePair<Point, List<Color>>> cargo = new ArrayList<>();
//        List<Color> cargoList = new ArrayList<>();
//        cargoList.add(Color.RED);
//        cargo.add(new MutablePair<>(new Point(1, 1), cargoList));
//
//        CargoHold mockCargoHold = mock(CargoHold.class);
//        when(mockShip.getComponent(1, 1)).thenReturn(mockCargoHold);
//
//        smugglers.playCard(0, 1, new ArrayList<>(), cargo, new ArrayList<>(), ranking);
//        verify(mockCargoHold, times(1)).addCargo(Color.RED);
//    }
//
//    @Test
//    void testStepBack() {
//        List<MutablePair<Player, Integer>> ranking = new ArrayList<>();
//        ranking.add(new MutablePair<>(mockPlayer, 5));
//
//        smugglers.stepBack(0, ranking);
//        assertEquals(4, ranking.get(0).getValue());
//    }
//}
