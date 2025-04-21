package org.example.AdventureCard;

import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.CombatZone.ZoneOne.DeclareCannonState;
import org.example.States.CombatZone.ZoneThree.DeclareCannonPowerState;
import org.example.States.CombatZone.ZoneThree.DefendCannonFireState;
import org.example.States.CombatZone.ZoneTwo.ChooseAstronautState;
import org.example.States.CombatZone.ZoneTwo.DeclareEnginePowerState;
import org.example.States.DrawCardState;
import org.example.States.NoActionState;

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
        private final int effetctParameter;

        public Zone(Cause cause, Effect effect) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>();
            effetctParameter = 0;
        }

        public Zone(Cause cause, Effect effect, List<CannonFire> cannonFires) {
            this.cause = cause;
            this.effect = effect;
            this.cannonFires = new ArrayList<>(cannonFires);
            effetctParameter = 0;
        }

        public Zone(Cause cause, Effect effect, int zone) {
            this.cause = cause;
            this.effect = effect;
            this.effetctParameter = zone;
            this.cannonFires = new ArrayList<>();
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
    private int currentZone;
    private Deque<GameState> phases;
    private Player playerOne;
    private Player playerTwo;
    private Player playerThree;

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

        currentZone = 1;
        phases = new LinkedList<>();
    }

    @Override
    public void playCard(Game game) {
        this.game = game;
        createZoneOne();
    }

    @Override
    public void nextState() {
        if(!phases.isEmpty()) {
            this.game.setNewGameState(this.phases.pop());
        }else if (currentZone == 1) {
            currentZone++;
            game.stepBack(playerOne, zoneOne.effetctParameter);
            createZoneTwo();
        }else if(currentZone == 2) {
            if(zoneTwo.getEffect() == Effect.CARGO) {
                playerTwo.getShip().getCargoToRemove(zoneTwo.effetctParameter);
            }
            currentZone++;
            createZoneThree();
        }else if(currentZone == 3) {
            phases.add(new DefendCannonFireState(game, this, playerThree));
            game.setNewGameState(new DrawCardState(game));
        }
    }

    private void createZoneThree() {
        if(zoneThree.getCause() == Cause.ASTRONAUT) {
            playerThree = game.getMinAstronautPlayer();
        }else{
            phases.add(new DeclareCannonPowerState(game, this));
        }
        nextState();
    }

    private void createZoneTwo() {
        phases.add(new DeclareEnginePowerState(game, this));
        if(zoneTwo.getEffect() == Effect.ASTRONAUT) {
            phases.add(new ChooseAstronautState(game, this));
        }
        nextState();
    }

    private void createZoneOne() {
        if(zoneOne.getCause() == Cause.CANNON) {
            phases.add(new DeclareCannonState(game, this));
        }else{
            playerOne=game.getMinAstronautPlayer();
        }
        nextState();
    }

    private void setPlayerThree(Player player) {
        this.playerThree = player;
    }

    private void setPlayerTwo(Player player) {
        this.playerTwo = player;
    }

    private void setPlayerOne(Player player) {
        this.playerOne = player;
    }

    // Getters
    public int getId() {
        return id;
    }
}