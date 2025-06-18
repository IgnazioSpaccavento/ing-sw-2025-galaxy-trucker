package org.example.AdventureCard;

import java.awt.*;
import java.util.ArrayList;
import java.util.Deque;
import java.util.LinkedList;
import java.util.List;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Game;
import org.example.GameState;
import org.example.Player;
import org.example.States.CombatZone.DeclareCannonState;
import org.example.States.CombatZone.ZoneThree.DefendCannonFireState;
import org.example.States.CombatZone.ZoneTwo.ChooseAstronautState;
import org.example.States.CombatZone.ZoneTwo.DeclareEnginePowerState;
import org.example.States.CombatZone.ZoneTwo.RemoveCargoState;
import org.example.States.DrawCardState;

public class CombatZone extends AdventureCard {

    public enum Cause {
        ASTRONAUT, CANNON, ENGINE;
    }

    public enum Effect {
        DAY, ASTRONAUT, CARGO, CANNONFIRE;
    }

    static class Zone {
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

        public Integer getEffetctParameter() {
            return effetctParameter;
        }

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

    @Override
    public void playCard(Game game) {
        this.game = game;
        if (zoneOne.getCause() == Cause.ASTRONAUT) {
            this.playerOne = game.getMinAstronautPlayer();
        }
        if (zoneTwo.getCause() == Cause.ENGINE || zoneTwo.getEffect() == Effect.CARGO) {
            this.playerTwo = game.getMinAstronautPlayer(); // oppure player1
        }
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
            currentZone++;
            createZoneThree();
        }else if(currentZone == 3) {
            phases.add(new DefendCannonFireState(game, this));
            game.setNewGameState(new DrawCardState(game));
        }
    }

//    @Override
//    public String showCard(){
//        return "Combat Zone!";
//    }
//
//    @Override
//    public String showInfo(){
//        return "Cause 1: " + this.zoneOne.cause.toString() + "\t Effetct: " + this.zoneOne.effect.toString() + "\n"
//                + "Cause 2: " + this.zoneTwo.cause.toString() + "\t Effect: " + this.zoneTwo.effect.toString() + "\n"
//                + "Cause 2: " + this.zoneThree.cause.toString() + "\t Effect: " + this.zoneThree.effect.toString();
//    }

    private void createZoneThree() {
        if(zoneThree.getCause() == Cause.ASTRONAUT) {
            playerThree = game.getMinAstronautPlayer();
        }else{
            phases.add(new DeclareCannonState(game, this, 3));
        }
        nextState();
    }

    private void createZoneTwo() {
        phases.add(new DeclareEnginePowerState(game, this));
        if(zoneTwo.getEffect() == Effect.ASTRONAUT) {
            phases.add(new ChooseAstronautState(game, this));
        }else{
            cargoToRemove = playerTwo.getShip().getCargoToRemove(zoneTwo.effetctParameter);
            phases.add(new RemoveCargoState(game, this));
        }
        nextState();
    }

    private void createZoneOne() {
        if(zoneOne.getCause() == Cause.CANNON) {
            phases.add(new DeclareCannonState(game, this, 1));
        }else{
            playerOne = game.getMinAstronautPlayer();
        }
        nextState();
    }

    public void setPlayerThree(Player player) {
        this.playerThree = player;
    }

    public Player getPlayerThree() {
        return playerThree;
    }

    public void setPlayerTwo(Player player) {
        this.playerTwo = player;
    }

    public Player getPlayerTwo() {
        return playerTwo;
    }

    public void setPlayerOne(Player player) {
        this.playerOne = player;
    }

    public Player getPlayerOne() {
        return playerOne;
    }

    public List<Color> getCargoToRemove() {
        return cargoToRemove;
    }

    public Integer getNumZoneTwo() {
        return zoneTwo.getEffetctParameter();
    }

    public List<CannonFire> getCannonFire(){
        return zoneThree.getCannonFires();
    }

    // Getters
    public int getId() {return id;}
}