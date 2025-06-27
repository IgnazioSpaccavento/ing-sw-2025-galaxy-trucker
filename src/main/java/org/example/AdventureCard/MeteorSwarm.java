package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.ExternalAttack.Meteor;
import static org.example.EnumerationType.Dimension.BIG;
import static org.example.EnumerationType.Dimension.SMALL;
import org.example.Game;
import org.example.States.DrawCardState;
import org.example.States.MeteorSwarm.DefendBigMeteor;
import org.example.States.MeteorSwarm.DefendSmallMeteor;

/**
 * Represents a Meteor Swarm adventure card in the game.
 * This card creates a sequence of meteor attacks that players must defend against,
 * with different defense mechanisms for small and large meteors.
 */
public class MeteorSwarm extends AdventureCard{
    private final Deque<Meteor> meteors;
    private final List<Meteor> allMeteors;

    /**
     * Constructs a new MeteorSwarm adventure card with the specified parameters.
     *
     * @param meteors the queue of meteors that will attack the players
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     */
    public MeteorSwarm(Deque<Meteor> meteors, int id, int level){
        super(id, level);
        this.meteors = meteors;
        this.allMeteors = new ArrayList<>(meteors); // Salva la lista completa all'inizio
    }

    /**
     * Initiates the Meteor Swarm adventure by setting up the initial game state.
     * Immediately transitions to the next state to begin processing meteors.
     *
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        nextState();
    }

    /**
     * Transitions to the next game state in the meteor swarm adventure.
     * If there are remaining meteors, processes the next meteor by creating
     * the appropriate defense state (DefendSmallMeteor or DefendBigMeteor).
     * If no meteors remain, transitions to a DrawCardState to end the adventure.
     */
    @Override
    public void nextState() {
        if(!meteors.isEmpty()){
            Meteor currMet = meteors.pop();
            if (currMet.getDimension().equals(SMALL)){
                game.setNewGameState(new DefendSmallMeteor(game, currMet.getDirection(), this));
            }
            else if(currMet.getDimension().equals(BIG)){
                game.setNewGameState(new DefendBigMeteor(game, currMet.getDirection(), this));
            }
        }
        else game.setNewGameState(new DrawCardState(this.game));
    }

    /**
     * Gets the list of meteors in this meteor swarm.
     *
     * @return the deque containing the meteors
     */
    public Deque<Meteor> getMeteorList(){return meteors;}
    public List<Meteor> getAllMeteors(){return allMeteors;}

    /**
     * Creates a map containing the specific data for this Meteor Swarm adventure.
     * Includes detailed information about each meteor and counts of big and small meteors.
     *
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        List<Map<String, Object>> meteorData = new ArrayList<>();

        int bigMeteorCount = 0;
        int smallMeteorCount = 0;

        for (Meteor meteor : this.allMeteors) {
            Map<String, Object> meteorMap = new HashMap<>();
            meteorMap.put("dimension", meteor.getDimension().toString());
            meteorMap.put("direction", meteor.getDirection().toString());
            meteorData.add(meteorMap);

            if (meteor.getDimension().equals(BIG)) {
                bigMeteorCount++;
            } else {
                smallMeteorCount++;
            }
        }

        specificData.put("meteors", meteorData);
        specificData.put("numBigMeteor", bigMeteorCount);
        specificData.put("numSmallMeteor", smallMeteorCount);

        return specificData;
    }
}
