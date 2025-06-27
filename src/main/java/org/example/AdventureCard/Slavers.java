package org.example.AdventureCard;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.Slavers.ChooseToAttackState;
import org.example.States.Slavers.DeclareCannonPowerState;
import org.example.States.Slavers.DefeatSlaversState;

/**
 * Represents a Slavers adventure card in the game.
 * This card creates a slaver encounter where players must decide whether to attack or flee,
 * with potential consequences including loss of astronauts and time penalties.
 */
public class Slavers extends AdventureCard {
    private final int numLostAstronauts;
    private final int lostDays;
    private final int credit;
    private final int cannonStrength;
    private Deque<GameState> phases;
    private int currentPlayer;
    private int defeat;

    /**
     * Constructs a new Slavers adventure card with the specified parameters.
     * 
     * @param numLostAstronauts the number of astronauts lost if the slavers are not defeated
     * @param lostDays the number of days lost when completing this adventure
     * @param credit the credit reward for defeating the slavers
     * @param cannonStrength the strength of the slaver cannon
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public Slavers(int numLostAstronauts, int lostDays, int credit, int cannonStrength, int id, int level){
        super(id, level);
        this.numLostAstronauts = numLostAstronauts;
        this.lostDays = lostDays;
        this.credit = credit;
        this.cannonStrength = cannonStrength;
        this.phases = new ArrayDeque<>();
        this.currentPlayer = 0;
        this.defeat = 0;
    }

    /**
     * Initiates the Slavers adventure by setting up the initial game state.
     * Creates the sequence of phases for the first player and begins the encounter.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new DefeatSlaversState(game, this, currentPlayer, numLostAstronauts));
        phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
        this.game.setNewGameState(this.phases.pop());
    }
    
    /**
     * Transitions to the next game state in the slavers adventure.
     * Handles different state transitions based on whether the slavers were defeated or not.
     */
    public void nextState() {
        if (defeat == 1) {  //se slavers sconfitti
            this.phases.pop();
            this.game.setNewGameState(this.phases.pop());
        }
        if (defeat == 0) { //se slavers non sconfitti
            this.game.setNewGameState(this.phases.pop());
        }
    }

    /**
     * Advances to the next player in the encounter sequence.
     * Creates new phases for the next player or ends the encounter if all players have been processed.
     */
    public void nextPlayer() {
        currentPlayer++;
        if (currentPlayer != game.getRanking().size()) {
            phases = new ArrayDeque<>();
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new DefeatSlaversState(game, this, currentPlayer, numLostAstronauts));
            phases.add(new ChooseToAttackState(game, this, currentPlayer, lostDays, credit));
            this.game.setNewGameState(this.phases.pop());
        } else {
            endCard();
        }
    }

    /**
     * Sets the defeat status of the slavers encounter.
     * 
     * @param defeat 1 if slavers were defeated, 0 if not defeated
     */
    public void setDefeat(int defeat) {this.defeat = defeat;}

    /**
     * Ends the slavers encounter and transitions to the next card.
     */
    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    /**
     * Gets the current player index in the encounter sequence.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer() {return this.currentPlayer;}

    /**
     * Gets the strength of the slaver cannon.
     * 
     * @return the cannon strength
     */
    public int getCannonStrength() {
        return this.cannonStrength;
    }

    /**
     * Gets the number of astronauts lost if the slavers are not defeated.
     * 
     * @return the number of lost astronauts
     */
    public int getNumLostAstronauts() {
        return this.numLostAstronauts;
    }

    /**
     * Gets the number of days lost when completing this adventure.
     * 
     * @return the number of lost days
     */
    public int getLostDays() {
        return this.lostDays;
    }

    /**
     * Gets the credit reward for defeating the slavers.
     * 
     * @return the credit reward
     */
    public int getCredit() {
        return this.credit;
    }

    /**
     * Creates a map containing the specific data for this Slavers adventure.
     * Includes the number of lost astronauts, lost days, credit reward, and cannon strength.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("numLostAstronauts", this.numLostAstronauts);
        specificData.put("lostDays", this.lostDays);
        specificData.put("credit", this.credit);
        specificData.put("cannonStrength", this.cannonStrength);
        return specificData;
    }
}