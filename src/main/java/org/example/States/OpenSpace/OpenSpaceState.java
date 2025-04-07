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
    private List<Player> readyPlayer;
    private List<Integer> numDoubleEngines;
    private List<Integer> enginePower;

    public OpenSpaceState(Game game) {
        super(game);
    }

    public void setReady(int index, Player player){
        if(readyPlayer == null)
            readyPlayer = new ArrayList<>();

        readyPlayer.add(index, player);
    }

    public List<Player> getReady(){
        return readyPlayer;
    }

    public void setNumDoubleEngines(int index, int numDoubleEngines) {
        if(this.numDoubleEngines == null)
            this.numDoubleEngines = new ArrayList<>();

        this.numDoubleEngines.add(index, numDoubleEngines);
    }
    public int getNumDoubleEngines(int index){return this.numDoubleEngines.get(index);}

    public void setEnginePower(int index, int power){
        if(this.enginePower == null)
            this.enginePower = new ArrayList<>();
        this.enginePower.add(index, power);
    }

    public int getEnginePower(int index){return this.enginePower.get(index);}

}
