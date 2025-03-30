package org.example.AdventureCard;

import org.example.*;
import org.example.DataStructures.MutablePair;
import org.example.States.*;

import java.util.ArrayList;
import java.util.List;


public class OpenSpace extends AdventureCard {
    @Override
    public void playCard(Game game){
        game.setNewGameState(new OpenSpaceState());
    }
}
