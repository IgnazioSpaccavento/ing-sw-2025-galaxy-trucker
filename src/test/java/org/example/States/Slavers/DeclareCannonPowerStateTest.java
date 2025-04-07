package org.example.States.Slavers;

import org.example.*;
import org.example.Components.*;
import org.example.AdventureCard.Slavers;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;

import static org.example.EnumerationType.ConnectionType.*;
import static org.junit.jupiter.api.Assertions.*;

class DeclareCannonPowerStateTest {

    private Game game;
    private Player player;
    private Ship ship;
    private Slavers slaversCard;
    private DeclareCannonPowerState state;
    private BatteryComponent battery;
    private DoubleCannon cannon;
    private Point point;

    @BeforeEach
    void setUp() {
        game = new Game(1);

        player = new Player("Michele", Color.RED, 1);

        ship = new ShipOne();
        player.setShip(ship);

        battery = new BatteryComponent(FUNCTION, SMOOTH, SMOOTH, UNIVERSAL, 34, 2);
        battery.setAvailable(1);
        player.getShip().putComponent(1, 1, battery);

        cannon = new DoubleCannon(FUNCTION, SMOOTH, SMOOTH, SINGLE, 35); // front = FUNCTION

        //sistemare perchè le carte hanno un id e un livello
        //slaversCard = new Slavers(1, 1, 1, 2);
        state = new DeclareCannonPowerState(game, slaversCard, 0, 2);

        point = new Point(1, 1);
    }

//    @Test
//    void testDeclareDoubleCannon_WithFunction_IncreasesPowerBy2() {
//        state.declareDoubleCannon(player, cannon, point);
//        assertEquals(0, battery.getAvailability());
//    }
//
//    @Test
//    void testDeselectDoubleCannon_DecreasesPowerBy2() {
//        battery.setAvailable(0);
//        state.deselectDoubleCannon(player, cannon, point);
//        assertEquals(1, battery.getAvailability());
//    }
//
//    @Test
//    void testDeclareCannonPower_Victory() {
//        state.declareDoubleCannon(player, cannon, point);
//        state.declareCannonPower(player);  //questi test funzionano solo mentre la mia funzione getCannonStrenght resituisce 1
//        assertEquals("ChooseToAttackState", game.getCurrState().getClass().getSimpleName());
//    }
//
//    @Test
//    void testDeclareCannonPower_Lose() {
//        DoubleCannon cannon2 = new DoubleCannon(SMOOTH, FUNCTION, SMOOTH, SINGLE, 35); // +1, quindi 2 < 5
//        state.declareDoubleCannon(player, cannon2, point);
//        state.declareCannonPower(player);
//        assertEquals("DefeatSlaversState", game.getCurrState().getClass().getSimpleName());
//    }
//
//    @Test
//    void testDeclareCannonPower_Draw() {
//        Slavers slaversCard2 = new Slavers(1, 1, 1, 1);
//        state = new DeclareCannonPowerState(game, slaversCard2, 0, 1);
//        state.declareCannonPower(player);
//
//    }
}
