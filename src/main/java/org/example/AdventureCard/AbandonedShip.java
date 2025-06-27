package org.example.AdventureCard;

import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.AbandonedShip.LandShip;
import org.example.States.AbandonedShip.RemoveAstronautState;
import org.example.States.DrawCardState;

/**
 * Represents an Abandoned Ship adventure card in the game.
 * This card allows players to land on an abandoned ship, potentially gaining rewards
 * but requiring astronauts to be removed from the ship.
 */
public class AbandonedShip extends AdventureCard {
    private Deque<GameState> phases;
    private final int numNeededAstronaut;
    private final int reward;
    private final int lostDays;

    /**
     * Constructs a new AbandonedShip adventure card with the specified parameters.
     * 
     * @param numNeededAstronaut the number of astronauts required to be removed from the ship
     * @param reward the credit reward given to the player for completing this adventure
     * @param lostDays the number of days lost when completing this adventure
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public AbandonedShip(int numNeededAstronaut, int reward, int lostDays, int id, int level){
        super(id, level);
        this.numNeededAstronaut = numNeededAstronaut;
        this.lostDays = lostDays;
        this.reward = reward;
        this.phases = new LinkedList<>();
        this.game = null;
    }

    /**
     * Initiates the Abandoned Ship adventure by setting up the initial game state.
     * Creates a LandShip state and adds it to the phases queue, then transitions to the next state.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.addFirst(new LandShip(game, this));
        nextState();
    }

    /**
     * Gets the number of astronauts that need to be removed from the ship.
     * 
     * @return the number of required astronauts to remove
     */
    public int getNumNeededAstronaut() {
        return numNeededAstronaut;
    }

    /**
     * Gets the credit reward for completing this abandoned ship adventure.
     * 
     * @return the credit reward amount
     */
    public int getReward() {
        return reward;
    }

    /**
     * Gets the number of days lost when completing this adventure.
     * 
     * @return the number of lost days
     */
    public int getLostDays() {
        return lostDays;
    }

    /**
     * Gets the queue of game phases for this adventure.
     * 
     * @return the deque containing the game phases
     */
    public Deque<GameState> getPhases() {
        return phases;
    }

    /**
     * Sets the queue of game phases for this adventure.
     * 
     * @param phases the deque containing the game phases to set
     */
    public void setPhases(Deque<GameState> phases) {
        this.phases = phases;
    }

    /**
     * Sets the game instance for this adventure card.
     * 
     * @param game the game instance to set
     */
    public void setGame(Game game) {
        this.game = game;
    }

    /**
     * Creates a map containing the specific data for this Abandoned Ship adventure.
     * Includes the number of needed astronauts, reward amount, and lost days.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("numNeededAstronaut", this.numNeededAstronaut);
        specificData.put("reward", this.reward);
        specificData.put("lostDays", this.lostDays);
        return specificData;
    }

    /**
     * Transitions to the next game state in the adventure.
     * If there are remaining phases, pops the next phase from the queue and sets it as the current game state.
     * If no phases remain, transitions to a DrawCardState to end the adventure.
     */
    public void nextState(){
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else
            game.setNewGameState(new DrawCardState(this.game));
    }

    /**
     * Awards the credit reward to the specified player for completing this adventure.
     * 
     * @param player the player to receive the credit reward
     */
    public void giveCredit(Player player){
        player.setCredit(player.getCredit() + reward);
    }

    /**
     * Called when the land ship phase is completed.
     * Creates a new RemoveAstronautState and adds it to the phases queue,
     * then transitions to the next state.
     * 
     * @param playerWhoChoose the player who made the choice during the land ship phase
     */
    public void onLandShipFinished(int playerWhoChoose) {
        RemoveAstronautState removeAstronaut = new RemoveAstronautState(game, this);
        removeAstronaut.setPlayerWhoChoose(playerWhoChoose);
        phases.addFirst(removeAstronaut);
        nextState();
    }
}
