package org.example.AdventureCard;

import org.example.Components.Component;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.DrawCardState;
import org.example.States.NoActionState;

public class StarDust extends AdventureCard {

    public StarDust(int id, int level) {
        super(id, level);
    }

    @Override
    public void playCard(Game game) {
        this.game = game;

        game.setNewGameState(new NoActionState(game));

        for (int i = game.getRanking().size() - 1; i >= 0; i--) {
            Player player = game.getRanking().get(i).getKey();
            int exposed = player.getShip().getExposedConnectors();
            if (exposed > 0) {
                game.stepBack(player, exposed);
            }
        }

        nextState();
    }

    @Override
    public String showCard(){
        return "Stardust!";
    }

    @Override
    public String showInfo(){
        return "POI LO SISTEMO";
    }

    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(this.game));
    }
}
