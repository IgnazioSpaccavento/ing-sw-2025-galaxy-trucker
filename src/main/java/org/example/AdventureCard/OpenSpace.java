package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.EndGameState;
import org.example.States.OpenSpace.ActivateEngineState;

/**
 * Represents an Open Space adventure card in the game.
 * This card represents safe passage through space, but players must activate their engines
 * or risk being eliminated from the game.
 */
public class OpenSpace extends AdventureCard {
    private final Deque<GameState> phases;
    private final List<Player> eliminatedPlayers = new ArrayList<>();

    /**
     * Constructs a new OpenSpace adventure card with the specified parameters.
     * 
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public OpenSpace(int id, int level){
        super(id, level);
        this.phases = new ArrayDeque<>();
    }

    /**
     * Initiates the Open Space adventure by setting up the initial game state.
     * Creates an ActivateEngineState and adds it to the phases queue, then transitions to the next state.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        this.phases.add(new ActivateEngineState(game, this));
        nextState();
    }

    /**
     * Transitions to the next game state in the open space adventure.
     * If there are remaining phases, pops the next phase from the queue and sets it as the current game state.
     * If no phases remain, processes eliminated players and either ends the game or transitions to a DrawCardState.
     */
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

    /**
     * Adds a player to the list of eliminated players.
     * 
     * @param player the player to be eliminated
     */
    public void addEliminatedPlayer(Player player) {
        eliminatedPlayers.add(player);
    }

    /**
     * Creates a map containing the specific data for this Open Space adventure.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "openSpace");
        specificData.put("description", "Safe passage through space");
        return specificData;
    }

    /**
     * Gets the list of players who have been eliminated during this adventure.
     * 
     * @return the list of eliminated players
     */
    public List<Player> getEliminatedPlayers() {
        return this.eliminatedPlayers;
    }
}
