package org.example.States.MeteorSwarm;
import org.example.*;
import org.example.Components.BatteryComponent;
import org.example.DataStructures.MutablePair;

import javax.imageio.plugins.tiff.BaselineTIFFTagSet;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;



public abstract class MeteorSwarmState extends GameState {
    List<Integer> defended;
    List<Player> ready;
    List<MutablePair<Player, BatteryComponent>> usedComponent;
    Point diceResult;


    /// CONSTRUCTOR:
    public MeteorSwarmState(Game game){super(game);}

    // defende:
    public void initDefended(){
        this.defended = new ArrayList<>();
        for(int i = 0; i < game.getRanking().size(); i++)
            this.defended.add(0);
    }
    public void setDefended(int index, int defended){this.defended.add(index, defended);}
    public List<Integer> getDefended(){return this.defended;}
    public int getDefended(int i){return this.defended.get(i);}

    // ready:
    public void initReady(){this.ready = new ArrayList<>();}
    public void setReady(Player player){ready.add(player);}
    public List<Player> getReady(){return this.ready;}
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
        for(int i = 0; i < usedComponent.size(); i++)
            if(usedComponent.get(i).getKey().equals(player))
                return this.usedComponent.get(i).getValue();

        throw new IllegalStateException("Non ha scelto nessun componente batteria");
    }
    public List<MutablePair<Player, BatteryComponent>> getListUsedComponent(){return this.usedComponent;}

    // diceResult
    public void setDiceResult(){this.diceResult = new Point(3, 4);
    }
    public Point getDiceResult(){return this.diceResult;}

}