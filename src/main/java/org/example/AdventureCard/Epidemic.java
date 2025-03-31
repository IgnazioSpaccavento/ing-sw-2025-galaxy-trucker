package org.example.AdventureCard;

import org.example.Game;
import org.example.GameController;
import org.example.States.EpidemicState;


public class Epidemic extends AdventureCard {

    @Override
    public void playCard(Game game, GameController controller) {
        game.setNewGameState(new EpidemicState(game, controller));
    }
}