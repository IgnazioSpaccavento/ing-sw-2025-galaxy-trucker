package org.example.States.CombatZone.ZoneThree;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Random;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class DefendCannonFireState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Player playerWeak;
    private final List<CannonFire> cannonFireList;
    private CannonFire current;
    public int dices;
    private List<List<Point>> shipPart;
    private boolean chooseShipPart = false;

    public DefendCannonFireState(Game game, CombatZone card) {
        super(game, card);
        this.playerWeak = card.getPlayerThree();
        cannonFireList = card.getCannonFire();
        current = cannonFireList.getFirst();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Defend Cannon Fire";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        if (card != null) {
            org.example.Network.DTO.AdventureCardData cardData = org.example.Network.DTO.AdventureCardDataFactory.createAdventureCardData(card);
            snapshot.setCombatZoneCard(cardData);
        }
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        if(!playerWeak.equals(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(dices == -1){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if(batteryComponent.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + " wrong battery component.");
        }
        batteryComponent.removeBattery();
        cannonFireList.removeFirst();
        if(cannonFireList.isEmpty()){
            card.nextState();
        }else{
            current = cannonFireList.getFirst();
        }
        Random rand = new Random();
        dices = rand.nextInt(6) + 1;
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void throwDices(Player player){
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(cannonFireList.isEmpty()) {
            throw new IllegalStateException("No more cannon fires to defend against.");
        }
        dices = playerWeak.throwDices();
        nextCannonFire();
        support.firePropertyChange(null, null, null);
    }

    private void nextCannonFire() {
        while(current.getDimension() == Dimension.BIG || !hasShield()){
            Point p = playerWeak.getShip().getVulnerableComponent(dices, current.getDirection());
            if(p != null){
                if(playerWeak.getShip().getComponent(p.x, p.y).getConnectionType(current.getDirection())!= ConnectionType.SMOOTH || current.getDimension() == Dimension.BIG){
                    shipPart = playerWeak.getShip().loseComponent(p.x, p.y);
                    if (shipPart != null) {
                        chooseShipPart = true;
                        game.fireTuiMessage("You have to choose a part of the ship!");
                    }
                }
            }
            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                card.nextState();
            }else{
                current = cannonFireList.getFirst();
            }
        }
        dices = -1;
    }

    private boolean hasShield() {
        boolean res = false;
        List<MutablePair<Component, Point>> listShield = playerWeak.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            int cannonFireDir = current.getDirection().getDirection();
            if (shield.getDir1() == cannonFireDir || shield.getDir2() == cannonFireDir) {
                res = true;
                break;
            }
        }
        return res;
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (choice < 0 || choice > shipPart.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;
            game.fireTuiMessage("Part of the ship choose successfully!");
        });
    }

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

}
