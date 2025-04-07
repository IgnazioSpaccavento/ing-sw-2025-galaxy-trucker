package org.example.States.MeteorSwarm;
import org.example.*;

import java.util.ArrayList;
import java.util.List;



public abstract class MeteorSwarmState extends GameState {
    List<Integer> defended;
    List<Player> ready;
    int diceResult;

    public MeteorSwarmState(Game game) {
        super(game);
    }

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
}
