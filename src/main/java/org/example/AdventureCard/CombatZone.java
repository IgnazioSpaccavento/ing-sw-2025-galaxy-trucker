package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;

/**
 * Rappresenta una carta di tipo Combat Zone nel gioco.
 * Una Combat Zone ha tre zone distinte, ognuna con una causa e un effetto.
 */
public class CombatZone extends AdventureCard {

    /**
     * Causa possibile in una zona
     */
    public enum Cause {
        ASTRONAUT, CANNON, ENGINE;
    }

    /**
     * Effetto possibile in una zona
     */
    public enum Effect {
        DAY, ASTRONAUT, CARGO, CANNONFIRE;
    }

    // Struttura per rappresentare una zona della carta
    private static class Zone {
        private final Cause cause;
        private final Effect effect;
        private final List<CannonFire> cannonFires;

        public Zone(Cause cause, Effect effect) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>();
        }

        public Zone(Cause cause, Effect effect, List<CannonFire> cannonFires) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>(cannonFires);
        }

        public Cause getCause() {
            return cause;
        }

        public Effect getEffect() {
            return effect;
        }

        public List<CannonFire> getCannonFires() {
            return new ArrayList<>(cannonFires);
        }
    }

    // Le tre zone della carta
    private final Zone zoneOne;
    private final Zone zoneTwo;
    private final Zone zoneThree;

    /**
     * Costruttore che crea una CombatZone dal JSON
     * 
     * @param id identificativo della carta
     * @param level livello di difficoltà
     * @param zoneOneCause causa della prima zona
     * @param zoneOneEffect effetto della prima zona
     * @param zoneTwoCause causa della seconda zona
     * @param zoneTwoEffect effetto della seconda zona
     * @param zoneThreeCause causa della terza zona
     * @param zoneThreeEffect effetto della terza zona
     * @param cannonFires lista di attacchi cannon fire (può essere null)
     */
    public CombatZone(int id, int level, 
                     Cause zoneOneCause, Effect zoneOneEffect,
                     Cause zoneTwoCause, Effect zoneTwoEffect,
                     Cause zoneThreeCause, Effect zoneThreeEffect,
                     List<CannonFire> cannonFires) {
        super(id, level);
        this.zoneOne = new Zone(zoneOneCause, zoneOneEffect);
        this.zoneTwo = new Zone(zoneTwoCause, zoneTwoEffect);
        
        // La terza zona può contenere attacchi cannon fire
        if (cannonFires != null && zoneThreeEffect == Effect.CANNONFIRE) {
            this.zoneThree = new Zone(zoneThreeCause, zoneThreeEffect, cannonFires);
        } else {
            this.zoneThree = new Zone(zoneThreeCause, zoneThreeEffect);
        }
    }

    // Getters
    public int getId() {
        return id;
    }

    public int getLevel() {
        return level;
    }

    public Cause getZoneOneCause() {
        return zoneOne.getCause();
    }

    public Effect getZoneOneEffect() {
        return zoneOne.getEffect();
    }

    public Cause getZoneTwoCause() {
        return zoneTwo.getCause();
    }

    public Effect getZoneTwoEffect() {
        return zoneTwo.getEffect();
    }

    public Cause getZoneThreeCause() {
        return zoneThree.getCause();
    }

    public Effect getZoneThreeEffect() {
        return zoneThree.getEffect();
    }

    public List<CannonFire> getCannonFires() {
        return zoneThree.getCannonFires();
    }

    @Override
    public void playCard(Game game) {
        // Implementazione da completare
    }

    @Override
    public void nextState() {
        // Implementazione da completare
    }

    @Override
    public void endCard() {
        // Implementazione da completare
    }

    @Override
    public void nextPlayer() {
        // Implementazione da completare
    }
}