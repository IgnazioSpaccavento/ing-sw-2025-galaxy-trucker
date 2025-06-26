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

public abstract class MeteorSwarmState extends GameState {
    protected List<Integer> defended = new ArrayList<>();
    protected List<Integer> ready = new ArrayList<>();
    protected List<MutablePair<Player, BatteryComponent>> usedComponent = new ArrayList<>();
    protected Point diceResult;
    protected List<List<List<Point>>> shipPart = new ArrayList<>();
    protected List<Boolean> chooseShipPart = new ArrayList<>();
    protected boolean dicesThrown = false;
    protected PropertyChangeSupport propertyChangeSupport;

    public MeteorSwarmState(Game game){
        super(game);
        this.propertyChangeSupport = new PropertyChangeSupport(this);
    }

    public PropertyChangeSupport getPropertyChangeSupport() {
        return propertyChangeSupport;
    }

    public boolean allReady(){
        for(int i = 0; i < getReadySize(); i++)
            if(ready.get(i) == -1)
                return false;
        return true;
    }

    // defend:
    public void initDefended(){
        defended = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            defended.add(0);
    }
    public void setDefended(int index, int defended){this.defended.set(index, defended);}
    public List<Integer> getDefended(){return defended;}
    public int getDefended(int i){return defended.get(i);}

    // ready:
    public void initReady(){
        this.ready = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            this.ready.add(-1);
    }
    public void setReady(int pIndex){
        this.ready.set(pIndex, 1);
    }
    public List<Integer> getReady(){return ready;}
    public int getReadySize(){return ready.size();}

    // usedComponent:
    public void initUsedComponent(){
        this.usedComponent = new ArrayList<>();
    }
    public void setUsedComponent(Player player, BatteryComponent usedComponent){
        MutablePair<Player, BatteryComponent> newPair = new MutablePair<>(player, usedComponent);
        this.usedComponent.add(newPair);
    }
    public BatteryComponent getUsedComponent(Player player){
        int i;
        for(i = 0; i < usedComponent.size(); i++)
            if(usedComponent.get(i).getKey().equals(player))
                return this.usedComponent.get(i).getValue();

        return null;
    }
    public List<MutablePair<Player, BatteryComponent>> getListUsedComponent(){return this.usedComponent;}
    public void removeUsedComponent(Player player){
        int i;
        for(i = 0; i < usedComponent.size(); i++)
            if(usedComponent.get(i).getKey().equals(player))
                usedComponent.remove(i);
    }

    // diceResult
    public void setDiceResult(){
        Random rand = new Random();
        int x = rand.nextInt(5) + 1;
        int y = rand.nextInt(5) + 1;
        this.diceResult = new Point(x, y);
    }

    public Point getDiceResult(){return this.diceResult;}


    public int getNumBatteries(Ship ship){
        int res = 0;
        List<MutablePair<Component, Point>> listBatteries = ship.getComponentType(BatteryComponent.class);
        for(int h = 0; h < ship.getComponentType(BatteryComponent.class).size(); h++)
            res += ((BatteryComponent) listBatteries.get(h).getKey()).getAvailability();

        return res;
    }


    // HELPERS for testing:
    public void setDiceResultTesting(Point diceResult){
        this.diceResult = diceResult;
    }
    public void setDicesThrowsTrue(){dicesThrown = true;}
    public void setDicesThrownFalse(){dicesThrown = true;}
    public void setChosenShipPartTrue(int i){chooseShipPart.set(i, true);}
    public void setChosenShipPartFalse(int i){chooseShipPart.set(i, false);}
    public void setShipPartNull(int i){shipPart.set(i, null);}
    public void setShipPartNotNull(int i){shipPart.set(i, new ArrayList<>());}

    public void initChooseShipPart(){
        chooseShipPart = new ArrayList<>();
        for(int i = 0; i < game.getNumPlayers(); i++)
            chooseShipPart.set(i, false);
    }
    public void initShipPart(){
        shipPart = new ArrayList<>();
        for(int i = 0; i < game.getNumPlayers(); i++)
            shipPart.set(i, null);
    }
    public void setShipPart(int index, List<List<Point>> brokernPart){
        shipPart.set(index, brokernPart);
    }

    public List<Boolean> getChooseShipPart(){
        return chooseShipPart;
    }
}