package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.Player;
import org.example.States.EpidemicState;

import java.awt.*;
import java.util.List;

public class Epidemic extends AdventureCard {

    @Override
    public void playCard(Game game, GameController controller) {
        game.setNewGameState(new EpidemicState(game, controller));
    }
}