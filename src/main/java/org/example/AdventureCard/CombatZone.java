package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.CombatZone.DeclareCannonState;
import org.example.States.CombatZone.MinAstronautState;
import org.example.States.CombatZone.ZoneThree.DefendCannonFireState;
import org.example.States.CombatZone.ZoneTwo.ChooseAstronautState;
import org.example.States.CombatZone.ZoneTwo.DeclareEnginePowerState;
import org.example.States.CombatZone.ZoneTwo.RemoveCargoState;
import org.example.States.DrawCardState;

/**
 * Represents a Combat Zone adventure card in the game.
 * This card creates a three-zone combat scenario where players must navigate through
 * different challenges in each zone, potentially facing cannon fire, astronaut requirements,
 * or cargo removal.
 */
public class CombatZone extends AdventureCard {

    /**
     * Enumeration representing the causes that trigger zone effects.
     */
    public enum Cause {
        ASTRONAUT, CANNON, ENGINE
    }

    /**
     * Enumeration representing the effects that can occur in combat zones.
     */
    public enum Effect {
        DAY, ASTRONAUT, CARGO, CANNONFIRE
    }

    /**
     * Inner class representing a combat zone with its specific cause, effect, and parameters.
     */
    public static class Zone {
        private final Cause cause;
        private final Effect effect;
        private final List<CannonFire> cannonFires;
        private final int effetctParameter;

        /**
         * Constructs a new Zone with the specified cause and effect.
         * 
         * @param cause the cause that triggers this zone's effect
         * @param effect the effect that occurs in this zone
         */
        public Zone(Cause cause, Effect effect) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>();
            effetctParameter = 0;
        }

        /**
         * Constructs a new Zone with the specified cause, effect, and cannon fires.
         * 
         * @param cause the cause that triggers this zone's effect
         * @param effect the effect that occurs in this zone
         * @param cannonFires the list of cannon fires in this zone
         */
        public Zone(Cause cause, Effect effect, List<CannonFire> cannonFires) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>(cannonFires);
            effetctParameter = 0;
        }

        /**
         * Constructs a new Zone with the specified cause, effect, and effect parameter.
         * 
         * @param cause the cause that triggers this zone's effect
         * @param effect the effect that occurs in this zone
         * @param zone the effect parameter (e.g., number of days, astronauts, or cargo)
         */
        public Zone(Cause cause, Effect effect, int zone) {
            this.cause = cause;
            this.effect = effect;
            this.effetctParameter = zone;
            this.cannonFires = new ArrayList<>();
        }

        /**
         * Gets the cause that triggers this zone's effect.
         * 
         * @return the zone's cause
         */
        public Cause getCause() {
            return cause;
        }

        /**
         * Gets the effect that occurs in this zone.
         * 
         * @return the zone's effect
         */
        public Effect getEffect() {
            return effect;
        }

        /**
         * Gets the effect parameter for this zone.
         * 
         * @return the effect parameter (e.g., number of days, astronauts, or cargo)
         */
        public Integer getEffetctParameter() {
            return effetctParameter;
        }

        /**
         * Gets the list of cannon fires in this zone.
         * 
         * @return a copy of the cannon fires list
         */
        public List<CannonFire> getCannonFires() {
            return new ArrayList<>(cannonFires);
        }
    }

    private final Zone zoneOne;
    private final Zone zoneTwo;
    private final Zone zoneThree;
    private int currentZone;
    private final Deque<GameState> phases;
    private Player playerOne;
    private Player playerTwo;
    private Player playerThree;
    private List<Color> cargoToRemove;

    /**
     * Constructs a new CombatZone adventure card with the specified zones and parameters.
     * 
     * @param id the unique identifier for this adventure card
     * @param level the level/difficulty of this adventure card
     * @param zoneOneCause the cause for zone one
     * @param zoneOneEffect the effect for zone one
     * @param days the number of days parameter for zone one
     * @param zoneTwoCause the cause for zone two
     * @param zoneTwoEffect the effect for zone two
     * @param numZoneTwo the effect parameter for zone two
     * @param zoneThreeCause the cause for zone three
     * @param zoneThreeEffect the effect for zone three
     * @param cannonFires the list of cannon fires for zone three (if applicable)
     */
    public CombatZone(int id, int level,
                     Cause zoneOneCause, Effect zoneOneEffect, int days,
                     Cause zoneTwoCause, Effect zoneTwoEffect, int numZoneTwo,
                     Cause zoneThreeCause, Effect zoneThreeEffect,
                     List<CannonFire> cannonFires) {
        super(id, level);
        this.zoneOne = new Zone(zoneOneCause, zoneOneEffect, days);
        this.zoneTwo = new Zone(zoneTwoCause, zoneTwoEffect, numZoneTwo);

        if (cannonFires != null && zoneThreeEffect == Effect.CANNONFIRE) {
            this.zoneThree = new Zone(zoneThreeCause, zoneThreeEffect, cannonFires);
        } else {
            this.zoneThree = new Zone(zoneThreeCause, zoneThreeEffect);
        }

        currentZone = 1;
        cargoToRemove = new ArrayList<>();
        phases = new LinkedList<>();
    }

    /**
     * Gets the first zone of the combat zone.
     * 
     * @return zone one
     */
    public Zone getZoneOne() {
        return zoneOne;
    }

    /**
     * Gets the second zone of the combat zone.
     * 
     * @return zone two
     */
    public Zone getZoneTwo() {
        return zoneTwo;
    }

    /**
     * Gets the third zone of the combat zone.
     * 
     * @return zone three
     */
    public Zone getZoneThree() {
        return zoneThree;
    }

    /**
     * Initiates the Combat Zone adventure by setting up the initial game state.
     * Creates the first zone and begins the combat sequence.
     * 
     * @param game the current game instance
     */
    @Override
    public void playCard(Game game) {
        this.game = game;
        createZoneOne();
    }

    /**
     * Transitions to the next game state in the combat zone adventure.
     * Handles progression through the three zones and manages state transitions
     * based on the current zone and its effects.
     */
    @Override
    public void nextState() {
        if(!phases.isEmpty()) {
            this.game.setNewGameState(this.phases.pop());
        }else if (currentZone == 1) {
            currentZone++;
            game.stepBack(playerOne, zoneOne.effetctParameter);
            createZoneTwo();
        }else if(currentZone == 2) {
            if(zoneTwo.getEffect() == Effect.ASTRONAUT) {
                phases.add(new ChooseAstronautState(game, this));
            }else{
                cargoToRemove = playerTwo.getShip().getCargoToRemove(zoneTwo.effetctParameter);
                phases.add(new RemoveCargoState(game, this));
            }
            currentZone++;
            createZoneThree();
        }else if(currentZone == 3) {
            phases.add(new DefendCannonFireState(game, this));
            phases.add(new DrawCardState(game));
            nextState();
        }
    }

    /**
     * Creates the third zone of the combat zone.
     * Sets up the appropriate game state based on the zone's cause.
     */
    private void createZoneThree() {
        if(zoneThree.getCause() == Cause.ASTRONAUT) {
            phases.add(new MinAstronautState(game, this, "Zona Tre"));
        } else {
            phases.add(new DeclareCannonState(game, this, 3));
        }
        nextState();
    }

    /**
     * Creates the second zone of the combat zone.
     * Sets up the engine power declaration state.
     */
    private void createZoneTwo() {
        phases.add(new DeclareEnginePowerState(game, this));
        nextState();
    }

    /**
     * Creates the first zone of the combat zone.
     * Sets up the appropriate game state based on the zone's cause.
     */
    private void createZoneOne() {
        if(zoneOne.getCause() == Cause.CANNON) {
            phases.add(new DeclareCannonState(game, this, 1));
        } else if (zoneOne.getCause() == Cause.ASTRONAUT) {
            phases.add(new MinAstronautState(game, this, "Zona Uno"));
        }
        nextState();
    }

    /**
     * Sets the player for zone three.
     * 
     * @param player the player for zone three
     */
    public void setPlayerThree(Player player) {
        this.playerThree = player;
    }

    /**
     * Gets the player for zone three.
     * 
     * @return the player for zone three
     */
    public Player getPlayerThree() {
        return playerThree;
    }

    /**
     * Sets the player for zone two.
     * 
     * @param player the player for zone two
     */
    public void setPlayerTwo(Player player) {
        this.playerTwo = player;
    }

    /**
     * Gets the player for zone two.
     * 
     * @return the player for zone two
     */
    public Player getPlayerTwo() {
        return playerTwo;
    }

    /**
     * Sets the player for zone one.
     * 
     * @param player the player for zone one
     */
    public void setPlayerOne(Player player) {
        this.playerOne = player;
    }

    /**
     * Gets the player for zone one.
     * 
     * @return the player for zone one
     */
    public Player getPlayerOne() {
        return playerOne;
    }

    /**
     * Gets the list of cargo to be removed from the ship.
     * 
     * @return the list of cargo colors to remove
     */
    public List<Color> getCargoToRemove() {
        return cargoToRemove;
    }

    /**
     * Gets the effect parameter for zone two.
     * 
     * @return the zone two effect parameter
     */
    public Integer getNumZoneTwo() {
        return zoneTwo.getEffetctParameter();
    }

    /**
     * Gets the list of cannon fires for zone three.
     * 
     * @return the list of cannon fires
     */
    public List<CannonFire> getCannonFire(){
        return zoneThree.getCannonFires();
    }

    /**
     * Gets the unique identifier of this adventure card.
     * 
     * @return the card's unique identifier
     */
    public int getId() {return id;}

    /**
     * Gets the current zone number in the combat sequence.
     * 
     * @return the current zone (1, 2, or 3)
     */
    public int getCurrentZone() { return currentZone; }

    /**
     * Creates a map containing the specific data for this Combat Zone adventure.
     * Includes detailed information about all three zones, their causes, effects,
     * parameters, and cannon fires.
     * 
     * @return a map containing the adventure-specific data
     */
    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();

        // Zone One
        Map<String, Object> zoneOneData = new HashMap<>();
        zoneOneData.put("cause", this.zoneOne.getCause().toString());
        zoneOneData.put("effect", this.zoneOne.getEffect().toString());
        zoneOneData.put("effectParameter", this.zoneOne.getEffetctParameter());
        specificData.put("zoneOne", zoneOneData);

        // Zone Two
        Map<String, Object> zoneTwoData = new HashMap<>();
        zoneTwoData.put("cause", this.zoneTwo.getCause().toString());
        zoneTwoData.put("effect", this.zoneTwo.getEffect().toString());
        zoneTwoData.put("effectParameter", this.zoneTwo.getEffetctParameter());
        specificData.put("zoneTwo", zoneTwoData);

        // Zone Three
        Map<String, Object> zoneThreeData = new HashMap<>();
        zoneThreeData.put("cause", this.zoneThree.getCause().toString());
        zoneThreeData.put("effect", this.zoneThree.getEffect().toString());
        zoneThreeData.put("effectParameter", this.zoneThree.getEffetctParameter());

        // Cannon fires per zone three se presenti
        if (!this.zoneThree.getCannonFires().isEmpty()) {
            List<Map<String, Object>> cannonFireData = new ArrayList<>();
            for (CannonFire fire : this.zoneThree.getCannonFires()) {
                Map<String, Object> fireMap = new HashMap<>();
                fireMap.put("dimension", fire.getDimension().toString());
                fireMap.put("direction", fire.getDirection().toString());
                cannonFireData.add(fireMap);
            }
            zoneThreeData.put("cannonFires", cannonFireData);
        }
        specificData.put("zoneThree", zoneThreeData);

        specificData.put("currentZone", this.currentZone);

        return specificData;
    }
}
