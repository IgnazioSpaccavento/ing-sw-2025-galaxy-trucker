package org.example.States.MeteorSwarm;
import java.awt.Point;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;

/**
 * Abstract base class for all Meteor Swarm states in the game.
 * This class provides the foundation for different phases of meteor swarm encounters,
 * where players must defend against incoming meteors using various ship components.
 * 
 * <p>Meteor Swarm states handle the defense mechanism where players can:
 * <ul>
 *   <li>Use cannons to shoot down meteors</li>
 *   <li>Activate shields to block meteor impacts</li>
 *   <li>Take damage and choose which ship parts to lose</li>
 *   <li>Coordinate defense strategies as a team</li>
 * </ul>
 * 
 * <p>Each concrete implementation of this class represents a specific phase of the meteor swarm
 * encounter, such as defending against big meteors or small meteors, with different
 * defense mechanisms and damage calculations.
 * 
 */
public abstract class MeteorSwarmState extends GameState {
    /** List tracking the defense status of each player (0=undefended, 1=defended, 2=can defend) */
    protected List<Integer> defended = new ArrayList<>();
    /** List tracking the ready status of each player (-1=not ready, 1=ready) */
    protected List<Integer> ready = new ArrayList<>();
    /** List of players and their used battery components for defense */
    protected List<MutablePair<Player, BatteryComponent>> usedComponent = new ArrayList<>();
    /** The result of the dice roll for meteor impact calculation */
    protected Point diceResult;
    /** List of ship parts that can be chosen for removal when damaged */
    protected List<List<List<Point>>> shipPart = new ArrayList<>();
    /** List tracking if each player needs to choose a ship part */
    protected List<Boolean> chooseShipPart = new ArrayList<>();
    /** Flag indicating if dice have been thrown for this meteor encounter */
    protected boolean dicesThrown = false;
    /** Property change support for notifying listeners of state changes */
    protected PropertyChangeSupport propertyChangeSupport;

    /**
     * Constructs a new MeteorSwarmState for the given game.
     * Initializes the state with the game instance and sets up property change support.
     * 
     * @param game the game instance this state belongs to
     * @throws IllegalArgumentException if the game is null
     */
    public MeteorSwarmState(Game game){
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    /**
     * Gets the property change support for this state.
     * 
     * @return the PropertyChangeSupport instance
     */
    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }

    /**
     * Checks if all players are ready for the meteor encounter.
     * 
     * @return true if all players are ready, false otherwise
     */
    public boolean allReady(){
        for(int i = 0; i < getReadySize(); i++)
            if(ready.get(i) == -1)
                return false;
        return true;
    }

    /**
     * Initializes the defended status list for all players.
     * Sets all players to undefended (0) initially.
     */
    public void initDefended(){
        defended = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            defended.add(0);
    }
    
    /**
     * Sets the defense status for a specific player.
     * 
     * @param index the player index
     * @param defended the defense status (0=undefended, 1=defended, 2=can defend)
     */
    public void setDefended(int index, int defended){this.defended.set(index, defended);}
    
    /**
     * Gets the complete list of defense statuses for all players.
     * 
     * @return the list of defense statuses
     */
    public List<Integer> getDefended(){return defended;}
    
    /**
     * Gets the defense status for a specific player.
     * 
     * @param i the player index
     * @return the defense status (0=undefended, 1=defended, 2=can defend)
     */
    public int getDefended(int i){return defended.get(i);}

    /**
     * Initializes the ready status list for all players.
     * Sets all players to not ready (-1) initially.
     */
    public void initReady(){
        this.ready = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            this.ready.add(-1);
    }
    
    /**
     * Sets a player as ready for the meteor encounter.
     * 
     * @param pIndex the player index to mark as ready
     */
    public void setReady(int pIndex){
        this.ready.set(pIndex, 1);
    }
    
    /**
     * Gets the complete list of ready statuses for all players.
     * 
     * @return the list of ready statuses
     */
    public List<Integer> getReady(){return ready;}
    
    /**
     * Gets the number of players in the ready list.
     * 
     * @return the size of the ready list
     */
    public int getReadySize(){return ready.size();}

    /**
     * Initializes the used component list.
     * Clears any previously used components.
     */
    public void initUsedComponent(){
        this.usedComponent = new ArrayList<>();
    }

    /**
     * Records a battery component used by a player for defense.
     * 
     * @param player the player who used the component
     * @param usedComponent the battery component that was used
     */
    public void setUsedComponent(Player player, BatteryComponent usedComponent){
        MutablePair<Player, BatteryComponent> newPair = new MutablePair<>(player, usedComponent);
        this.usedComponent.add(newPair);
    }

    /**
     * Gets the battery component used by a specific player.
     * 
     * @param player the player to check
     * @return the battery component used by the player, or null if none
     */
    public BatteryComponent getUsedComponent(Player player){
        int i;
        for(i = 0; i < usedComponent.size(); i++)
            if(usedComponent.get(i).getKey().equals(player))
                return this.usedComponent.get(i).getValue();

        return null;
    }

    /**
     * Gets the complete list of used components.
     * 
     * @return the list of player-component pairs
     */
    public List<MutablePair<Player, BatteryComponent>> getListUsedComponent(){return this.usedComponent;}

    /**
     * Removes the used component record for a specific player.
     * 
     * @param player the player whose component record to remove
     */
    public void removeUsedComponent(Player player){
        int i;
        for(i = 0; i < usedComponent.size(); i++)
            if(usedComponent.get(i).getKey().equals(player))
                usedComponent.remove(i);
    }

    /**
     * Generates a random dice result for meteor impact calculation.
     * Creates a Point with x and y coordinates between 1 and 5.
     */
    public void setDiceResult(){
        Random rand = new Random();
        int x = rand.nextInt(5) + 1;
        int y = rand.nextInt(5) + 1;
        this.diceResult = new Point(x, y);
    }

    /**
     * Gets the current dice result for meteor impact calculation.
     * 
     * @return the dice result as a Point
     */
    public Point getDiceResult(){return this.diceResult;}

    /**
     * Calculates the total number of available batteries on a ship.
     * 
     * @param ship the ship to count batteries on
     * @return the total number of available batteries
     */
    public int getNumBatteries(Ship ship){
        int res = 0;
        List<MutablePair<Component, Point>> listBatteries = ship.getComponentType(BatteryComponent.class);
        for(int h = 0; h < ship.getComponentType(BatteryComponent.class).size(); h++)
            res += ((BatteryComponent) listBatteries.get(h).getKey()).getAvailability();

        return res;
    }

    /**
     * Sets the dice result for testing purposes.
     * 
     * @param diceResult the dice result to set
     */
    public void setDiceResultTesting(Point diceResult){
        this.diceResult = diceResult;
    }
    
    /**
     * Sets the dice thrown flag to true for testing purposes.
     */
    public void setDicesThrowsTrue(){dicesThrown = true;}
    
    /**
     * Sets the ship part choice flag to true for a specific player (testing).
     * 
     * @param i the player index
     */
    public void setChosenShipPartTrue(int i){chooseShipPart.set(i, true);}
    
    /**
     * Sets the ship part choice flag to false for a specific player (testing).
     * 
     * @param i the player index
     */
    public void setChosenShipPartFalse(int i){chooseShipPart.set(i, false);}

    /**
     * Initializes the ship part choice list for all players.
     * Sets all players to not needing to choose a ship part initially.
     */
    public void initChooseShipPart(){
        chooseShipPart = new ArrayList<>();
        for(int i = 0; i < game.getNumPlayers(); i++)
            chooseShipPart.add(i, false);
    }
    
    /**
     * Initializes the ship part list for all players.
     * Sets all players to have no ship parts initially.
     */
    public void initShipPart(){
        shipPart = new ArrayList<>();
        for(int i = 0; i < game.getNumPlayers(); i++)
            shipPart.add(i, null);
    }
    
    /**
     * Sets the ship parts for a specific player.
     * 
     * @param index the player index
     * @param brokenPart the list of ship parts that can be chosen
     */
    public void setShipPart(int index, List<List<Point>> brokenPart){
        shipPart.set(index, brokenPart);
    }

    /**
     * Gets the complete list of ship part choice flags for all players.
     * 
     * @return the list of ship part choice flags
     */
    public List<Boolean> getChooseShipPart(){
        return chooseShipPart;
    }
}