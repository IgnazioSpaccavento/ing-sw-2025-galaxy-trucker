package org.example.States.OpenSpace;

import org.example.Components.*;
import org.example.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;

import java.lang.module.ModuleDescriptor;
import java.util.ArrayList;
import java.util.List;
import java.util.*;
import java.awt.*;
import java.util.ArrayList;

public abstract class OpenSpaceState extends GameState{
    protected List<Player> readyPlayer;
    protected List<Integer> numDoubleEngines;
    protected List<Integer> enginePower;
    protected List<List<DoubleEngine>> selectedEngines;

    public OpenSpaceState(Game game) {
        super(game);
    }

    // readyPlayer:
    public void setReady(Player player){
        if(readyPlayer == null)
            readyPlayer = new ArrayList<>();
        readyPlayer.add(player);
    }
    public List<Player> getReady(){
        return readyPlayer;
    }
    public Player getReady(int index){return readyPlayer.get(index);}

    // numDoubleEngines:
    public void setNumDoubleEngines(int index, int numDoubleEngines) {
        if(this.numDoubleEngines == null)
            this.numDoubleEngines = new ArrayList<>();
        this.numDoubleEngines.add(index, numDoubleEngines);
    }
    public int getNumDoubleEngines(int index){return this.numDoubleEngines.get(index);}

    // enginePower:
    public void setEnginePower(int index, int power){
        if(this.enginePower == null)
            this.enginePower = new ArrayList<>();
        this.enginePower.add(index, power);
    }
    public int getEnginePower(int index){return this.enginePower.get(index);}

    // selectedEngines:
    public void setSelectedEngines(int index, DoubleEngine selected){
        if(selectedEngines == null){
            selectedEngines = new ArrayList<>();
            for(int i = 0; i < game.getRanking().size(); i++){
                List<DoubleEngine> list = new ArrayList<>();
                selectedEngines.add(i, list);
            }
        }
        selectedEngines.get(index).add(selected);
    }

    public List<DoubleEngine> getSelectedEngines(int index){
        return this.selectedEngines.get(index);
    }
}
