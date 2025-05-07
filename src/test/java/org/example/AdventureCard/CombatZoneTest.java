package org.example.AdventureCard;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;
import org.example.Player;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import static org.example.AdventureCard.CombatZone.Cause.*;
import static org.example.AdventureCard.CombatZone.Cause.ASTRONAUT;
import static org.example.AdventureCard.CombatZone.Effect.*;
import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class CombatZoneTest {
    private CombatZone combatZone;
    private Game game;
    private List<CannonFire> fire;
    Player player;

    @BeforeEach
    void setUp() {
        game = new Game();
        fire = new ArrayList<>();
        fire.add(new CannonFire(FRONT, BIG));
        player = new Player("Giovanni", Color.RED, 1);
        combatZone = new CombatZone(1, 1, CANNON, DAY, 1, ASTRONAUT, CARGO, 1, ENGINE, DAY, fire);
    }

    @Test
    void testShowCard() {
        assertEquals("Combat Zone!", combatZone.showCard());
    }

    @Test
    void testPlayerThree() {
        combatZone.setPlayerThree(player);
        assertEquals(player, combatZone.getPlayerThree());
    }

    @Test
    void testPlayerTwo() {
        combatZone.setPlayerTwo(player);
        assertEquals(player, combatZone.getPlayerTwo());
    }

    @Test
    void testPlayerOne() {
        combatZone.setPlayerOne(player);
        assertEquals(player, combatZone.getPlayerOne());
    }

}