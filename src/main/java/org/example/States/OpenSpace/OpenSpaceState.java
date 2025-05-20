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
    protected List<Integer> numDoubleEngines; // tells the number of double engines for each player
    protected List<Integer> enginePower;
    protected List<List<DoubleEngine>> selectedEngines;

    public OpenSpaceState(Game game) {
        super(game);
    }

    public void initReadyPlayer(){
        readyPlayer = new ArrayList<>();
    }
    public void initNumDoubleEngines(int size){
        numDoubleEngines = new ArrayList<>();
        for(int i = 0; i < size; i++)
            numDoubleEngines.add(i, 0);
    }
    public void initEnginePower(int size){
        enginePower = new ArrayList<>();
        for(int i = 0; i < size; i++)
            enginePower.add(i, 0);
    }
    public void initSelectedEngines(int size){
        selectedEngines = new ArrayList<>();
        for(int i = 0; i < size; i++)
            selectedEngines.add(i, new ArrayList<>());
    }


    // readyPlayer:
    public void setReady(Player player){
        readyPlayer.add(player);
    }
    public List<Player> getReady(){
        return readyPlayer;
    }
    public Player getReady(int index){return readyPlayer.get(index);}

    // numDoubleEngines:
    public void setNumDoubleEngines(int index, int numDoubleEngines) {
        this.numDoubleEngines.add(index, numDoubleEngines);
    }
    public int getNumDoubleEngines(int index){return this.numDoubleEngines.get(index);}

    // enginePower:
    public void setEnginePower(int index, int power){
        this.enginePower.add(index, power);
    }
    public int getEnginePower(int index){return enginePower.get(index);}
    public List<Integer> getEnginePower(){return enginePower;}

    // selectedEngines:
    public void setSelectedEngines(int index, DoubleEngine selected){
        selectedEngines.get(index).add(selected);
    }
    public List<DoubleEngine> getSelectedEngines(int index){
        return selectedEngines.get(index);
    }
}
