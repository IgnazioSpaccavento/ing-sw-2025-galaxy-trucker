package org.example.States.MeteorSwarm;
import org.example.*;
import org.example.Components.BatteryComponent;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;

import javax.imageio.plugins.tiff.BaselineTIFFTagSet;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;



public abstract class MeteorSwarmState extends GameState {
    private List<Integer> defended = new ArrayList<>();
    private List<Integer> ready = new ArrayList<>();
    private List<MutablePair<Player, BatteryComponent>> usedComponent;
    private Point diceResult;


    /// CONSTRUCTOR:
    public MeteorSwarmState(Game game){super(game);}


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
                break;

        return this.usedComponent.get(i).getValue();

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
        int x = rand.nextInt(6) + 1;
        int y = rand.nextInt(6) + 1;
        this.diceResult = new Point(x, y);
    }
    public Point getDiceResult(){return this.diceResult;}


    // Just for testing:
    public void setDiceResult(int x, int y){
        this.diceResult = new Point(x, y);
    }


    public int getNumBatteries(Ship ship){
        int res = 0;
        List<MutablePair<Component, Point>> listBatteries = ship.getComponentType(BatteryComponent.class);
        for(int h = 0; h < ship.getComponentType(BatteryComponent.class).size(); h++)
            res += ((BatteryComponent) listBatteries.get(h).getKey()).getAvailability();

        return res;
    }
}