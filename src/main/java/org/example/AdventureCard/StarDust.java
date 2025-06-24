package org.example.AdventureCard;

import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.NoActionState;
import org.example.States.StarDustState;

import java.util.HashMap;
import java.util.Map;

public class StarDust extends AdventureCard {

    public StarDust(int id, int level) {
        super(id, level);
    }

    @Override
    public void playCard(Game game) {
        this.game = game;

        game.setNewGameState(new StarDustState(game, this));

        for (int i = game.getRanking().size() - 1; i >= 0; i--) {
            Player player = game.getRanking().get(i).getKey();
            int exposed = player.getShip().getExposedConnectors();
            if (exposed > 0) {
                game.stepBack(player, exposed);
            }
        }
    }
    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(game));
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "starDust");
        specificData.put("description", "Cosmic phenomena affecting exposed connectors");
        return specificData;
    }
}
