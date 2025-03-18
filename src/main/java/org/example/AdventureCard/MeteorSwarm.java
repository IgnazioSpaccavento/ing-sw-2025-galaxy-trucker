package org.example.AdventureCard;
import java.util.List;
import java.util.ArrayList;
import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.*;
import org.example.Components.*;
import org.example.DataStructures.*;
import org.example.EnumerationType.*;
import org.example.Ship.Ship;
import org.example.*;

public class MeteorSwarm extends AdventureCard{
    private List<Meteor> meteor;

    public MeteorSwarm(List<Meteor> meteor){
        this.meteor = new ArrayList<>();
        this.meteor.addAll(meteor);
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking){
        Player leader = ranking.getFirst().getKey();
        for(Meteor met : this.meteor){
            int diceRes = leader.rollDice() + leader.rollDice();
            for(MutablePair<Player, Integer> curr : ranking){
                Ship currShip = curr.getKey().getShip();
                if(met.getDimension() == Dimension.SMALL) {
                    //currShip.manageSmallMeteor(met, diceRes);
                }
                else if(met.getDimension() == Dimension.BIG) {
                    //currShip.manageBigMeteor(met, diceRes);
                }
            }

        }
    }


}
