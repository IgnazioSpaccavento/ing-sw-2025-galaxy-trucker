package org.example.States.MeteorSwarm;
import org.example.*;
import org.example.Components.BatteryComponent;

import javax.imageio.plugins.tiff.BaselineTIFFTagSet;
import java.util.ArrayList;
import java.util.List;



public abstract class MeteorSwarmState extends GameState {
    List<Integer> defended;
    List<Player> ready;
    List<BatteryComponent> usedComponent;
    int diceResult;


    /// CONSTRUCTOR:
    public MeteorSwarmState(Game game){super(game);}

    /// METHODS:
    public void setDefended(int index, int defended){
        if(this.defended != null)
            this.defended.add(index, defended);
        else{
            this.defended = new ArrayList<>();
            this.defended.add(index, defended);
        }
    }
    public List<Integer> getDefended(){return this.defended;}
    public int getDefended(int i){return this.defended.get(i);}

    public void setReady(int index, Player player){
        if(ready != null)
            ready.add(index, player);
        else {
            ready = new ArrayList<>();
            ready.add(index, player);
        }
    }
    public List<Player> getReady(){return this.ready;}
    public int getReadySize(){
        if(ready != null) return ready.size();
        else return 0;
    }

    public void refreshDefended(){
        defended.clear();;
    }
    public void refreshReady(){ready.clear();}

    public void setDiceResult(int diceResult){
        this.diceResult = diceResult;
    }

    public int getDiceResult(){return this.diceResult;}

    public void setUsedComponent(int index, BatteryComponent usedComponent){
        if(this.usedComponent == null)
            this.usedComponent = new ArrayList<>();

        this.usedComponent.add(index, usedComponent);

    }
    public BatteryComponent getUsedComponent(int index){
        return this.usedComponent.get(index);
    }

    public List<BatteryComponent> getListUsedComponent(){return this.usedComponent;}
}