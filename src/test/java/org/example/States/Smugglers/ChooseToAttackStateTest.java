package org.example.States.Smugglers;

import org.example.AdventureCard.Smugglers;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.awt.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class ChooseToAttackStateTest {
    private Game game;
    private Smugglers smugglers;
    private ChooseToAttackState state;
    private Player player1;
    private Player player2;
    List<MutablePair<Player, Integer>> ranking;

    @BeforeEach
    public void setup() {
        game = new Game(1);
        //sistemare perchè le carte hanno un id e un livello
        //smugglers = new Smugglers(2, 3, Arrays.asList(Color.RED, Color.BLUE), 5);
        player1 = new Player("Giovanni", Color.RED, 1);
        player2 = new Player("Allegra", Color.GREEN, 1);
        ranking = new ArrayList<>();
        ranking.add(new MutablePair<>(player1, 0));
        ranking.add(new MutablePair<>(player2, 1));
        game.setRanking(ranking);
        state = new ChooseToAttackState(game, smugglers, 0);
        smugglers.playCard(game);

    }

//    @Test
//    void check(){
//        assertNotNull(game);
//        assertNotNull(game.getRanking());
//    }
//
//    @Test
//    public void testPassWithCorrectPlayerCallsEndCard() {
//        game.setNewGameState(state);
//        state.pass(player1);
//        assertEquals("DrawCardState", game.getCurrState().getClass().getSimpleName(), "Lo stato del gioco non è quello corretto.");
//    }

//    @Test
//    public void testReadyWithCorrectPlayerCallsNextStateAndSetsFinishChoose() {
//        smugglers = new Smugglers(2, 1, 3, 1) {
//            int finishChoose = 0;
//            boolean nextStateCalled = false;
//
//            @Override
//            public void setFinishChoose(int value) {
//                finishChoose = value;
//            }
//
//            @Override
//            public void nextState() {
//                nextStateCalled = true;
//            }
//
//            public int getFinishChoose() {
//                return finishChoose;
//            }
//
//            public boolean wasNextStateCalled() {
//                return nextStateCalled;
//            }
//        };
//
//        state = new ChooseToAttackState(game, smugglers, 0);
//        state.ready(player1);
//
//        assertEquals(1, ((Smugglers) smugglers).getFinishChoose());
//        assertTrue(((Smugglers) smugglers).wasNextStateCalled());
//    }
//
//    @Test
//    public void testPassWithWrongPlayerThrowsException() {
//        Exception exception = assertThrows(IllegalStateException.class, () -> {
//            state.pass(player2);
//        });
//        assertEquals("Not your turn!", exception.getMessage());
//    }
//
//    @Test
//    public void testReadyWithWrongPlayerThrowsException() {
//        Exception exception = assertThrows(IllegalStateException.class, () -> {
//            state.ready(player2);
//        });
//        assertEquals("Not your turn!", exception.getMessage());
//    }
}
