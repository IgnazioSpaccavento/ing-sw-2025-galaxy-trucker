package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.Smugglers.ChooseToAttackState;
import org.example.States.Smugglers.DeclareCannonPowerState;
import org.example.States.Smugglers.DefeatSmugglersState;
import org.example.States.Smugglers.VictorySmugglersState;

/**
 * Represents a Smugglers adventure card in the game.
 * This card creates a smuggler encounter where players must decide whether to attack or negotiate,
 * with potential rewards for victory and penalties for defeat.
 */
public class Smugglers extends AdventureCard {
    private final int lostCargo;
    private final int lostDays;
    private final List<Color> cargo;
    private final int cannonStrength;
    private Deque<GameState> phases;
    private int currentPlayer;
    private int defeat;
    private int finishChoose;

    /**
     * Constructs a new Smugglers adventure card with the specified parameters.
     * 
     * @param lostCargo the number of cargo items lost if the smugglers are not defeated
     * @param lostDays the number of days lost when completing this adventure
     * @param cargo the list of cargo colors available as rewards
     * @param cannonStrength the strength of the smuggler cannon
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public Smugglers(int lostCargo, int lostDays, List<Color> cargo, int cannonStrength, int id, int level){
        super(id, level);
        this.lostCargo = lostCargo;
        this.lostDays = lostDays;
        this.cargo = cargo;
        this.cannonStrength = cannonStrength;
        this.currentPlayer = 0;
        this.defeat = 0;
        this.finishChoose = 0;
        this.phases = new ArrayDeque<>();
    }

    /**
     * Initiates the Smugglers adventure by setting up the initial game state.
     * Creates the sequence of phases for the first player and begins the encounter.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
        phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
        phases.add(new ChooseToAttackState(game, this, currentPlayer));
        phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo, lostDays));
        this.game.setNewGameState(this.phases.pop());
    }
    
    /**
     * Gets the current player index in the encounter sequence.
     * 
     * @return the current player index
     */
    public int getCurrentPlayer(){return this.currentPlayer;}
    
    /**
     * Sets the defeat status of the smugglers encounter.
     * 
     * @param defeat 1 if smugglers were defeated, 0 if not defeated
     */
    public void setDefeat(int defeat) {this.defeat = defeat;}
    
    /**
     * Sets the finish choice status for the encounter.
     * 
     * @param pass 1 if the choice phase is finished, 0 if not
     */
    public void setFinishChoose(int pass) {this.finishChoose = pass;}

    /**
     * Transitions to the next game state in the smugglers adventure.
     * Handles different state transitions based on whether the smugglers were defeated
     * and the current phase of the encounter.
     */
    @Override
    public void nextState() {
        if (defeat == 1) {  //se smugglers sconfitti
            if (finishChoose == 0) {  //se siamo in declareCannonPower
                this.phases.pop();
                this.game.setNewGameState(this.phases.pop());
            }
            if (finishChoose == 1) { //se siamo in chooseAttack e ha scelto di prendere le ricompense
                this.game.setNewGameState(this.phases.pop());
            }
        }
        if (defeat == 0) { //se smugglers non sconfitti
            this.game.setNewGameState(this.phases.pop());
        }
    }

    /**
     * Ends the smugglers encounter and transitions to the next card.
     */
    public void endCard() {this.game.setNewGameState(new DrawCardState(game));}

    /**
     * Advances to the next player in the encounter sequence.
     * Creates new phases for the next player or ends the encounter if all players have been processed.
     */
    public void nextPlayer() {
        currentPlayer++;
        if (currentPlayer != game.getRanking().size()) {
            phases = new ArrayDeque<>();
            phases.add(new DeclareCannonPowerState(game, this, currentPlayer, cannonStrength));
            phases.add(new DefeatSmugglersState(game, this, currentPlayer, lostCargo));
            phases.add(new ChooseToAttackState(game, this, currentPlayer));
            phases.add(new VictorySmugglersState(game, this, currentPlayer, cargo, lostDays));
            this.game.setNewGameState(this.phases.pop());
        } else {
            endCard();
        }
    }

    /**
     * Gets the strength of the smuggler cannon.
     * 
     * @return the cannon strength
     */
    public int getCannonStrength() {
        return this.cannonStrength;
    }

    /**
     * Gets the list of cargo colors available as rewards.
     * 
     * @return the list of cargo colors
     */
    public List<Color> getCargo() {
        return this.cargo;
    }

    /**
     * Gets the number of cargo items lost if the smugglers are not defeated.
     * 
     * @return the number of lost cargo items
     */
    public int getLostCargo() {
        return lostCargo;
    }

    /**
     * Creates a map containing the specific data for this Smugglers adventure.
     * Includes cannon strength, lost cargo, lost days, and available cargo rewards.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("cannonStrength", this.cannonStrength);
        specificData.put("lostCargo", this.lostCargo);
        specificData.put("lostDays", this.lostDays);
        specificData.put("cargo", new ArrayList<>(this.cargo));
        return specificData;
    }
}