package org.example.AdventureCard;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;
import org.example.States.DrawCardState;
import org.example.States.StarDustState;

/**
 * Represents a Star Dust adventure card in the game.
 * This card simulates cosmic phenomena that affect ships with exposed connectors,
 * causing players to lose progress based on the number of exposed connections.
 */
public class StarDust extends AdventureCard {

    HashMap<Integer, Integer> retroFront;

    /**
     * Constructs a new StarDust adventure card with the specified parameters.
     * 
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public StarDust(int id, int level) {
        super(id, level);
        retroFront = new HashMap<>();
    }

    /**
     * Initiates the Star Dust adventure by setting up the initial game state.
     * Creates a StarDustState and processes all players to determine the impact
     * of cosmic phenomena on their ships based on exposed connectors.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        game.setNewGameState(new StarDustState(game, this));
        for (int i = game.getRanking().size() - 1; i >= 0; i--) {
            Player player = game.getRanking().get(i).getKey();
            int exposed = player.getShip().getExposedConnectors();
            if (exposed > 0) {
                retroFront.put(i, exposed);
            }
        }
        stepBackGroup();
    }

    /**
     * Processes all affected players and applies the step back effect.
     * Iterates through players in reverse order and applies penalties based on exposed connectors.
     */
    public void stepBackGroup(){
        for(int i = game.getRanking().size() - 1; i >= 0; i--){
            if(retroFront.containsKey(i)){
                stepBack(i, retroFront.get(i));
            }
        }
    }

    /**
     * Applies a step back penalty to a specific player based on the number of lost days.
     * Adjusts the player's position in the ranking while maintaining proper ordering.
     * 
     * @param indexOfPlayer the index of the player to penalize
     * @param lostDays the number of days to step back
     */
    public void stepBack(int indexOfPlayer, int lostDays){
        List<MutablePair<Player, Integer>> ranking = game.getRanking();
        int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
        for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }else{
                break;
            }
        }
        game.getRanking().get(indexOfPlayer).setValue(newPosition);
    }

    /**
     * Transitions to the next game state after the star dust effects have been processed.
     * Moves to a DrawCardState to end the adventure.
     */
    @Override
    public void nextState() {
        game.setNewGameState(new DrawCardState(game));
    }

    /**
     * Creates a map containing the specific data for this Star Dust adventure.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("type", "starDust");
        specificData.put("description", "Cosmic phenomena affecting exposed connectors");
        return specificData;
    }
}
