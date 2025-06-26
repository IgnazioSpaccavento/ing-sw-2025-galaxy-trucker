package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.HashMap;
import java.util.Map;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.EndGameState;
import org.example.States.OpenSpace.ActivateEngineState;

public class OpenSpace extends AdventureCard {
    private final Deque<GameState> phases;
    private final List<Player> eliminatedPlayers = new ArrayList<>();

    public OpenSpace(int id, int level){
        super(id, level);
        this.phases = new ArrayDeque<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        this.phases.add(new ActivateEngineState(game, this));
        nextState();
    }

    @Override
    public void nextState() {
        if(phases.peek() != null)
            game.setNewGameState(phases.pop());
        else {
            for(Player player : eliminatedPlayers) {
                game.lostPlayer(player);
                List<MutablePair<Player, Integer>> newRanking = game.getRanking();
                newRanking.remove(game.getPlayerIndex(player));
                game.setRanking(newRanking);
                if (game.getRanking().isEmpty()) {
                    game.setNewGameState(new EndGameState(game));
                    return;
                }
            }
            game.setNewGameState(new DrawCardState(game));
        }
    }

    public void addEliminatedPlayer(Player player) {
        eliminatedPlayers.add(player);
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "openSpace");
        specificData.put("description", "Safe passage through space");
        return specificData;
    }

    public List<Player> getEliminatedPlayers() {
        return this.eliminatedPlayers;
    }
}
