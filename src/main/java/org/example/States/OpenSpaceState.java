package org.example.States;

import org.example.AdventureCard.*;
import org.example.Components.*;
import org.example.DataStructures.*;
import org.example.*;
import org.example.Ship.*;
import java.util.List;

import java.awt.*;
import java.util.ArrayList;
import java.util.Stack;

public class OpenSpaceState implements GameState {
    private List<GameState> sequenceOfAction;

    public OpenSpaceState(){
        sequenceOfAction = new ArrayList<>();

    }

    @Override
    public void drawCard(Game game) {
        System.out.println("Not the right time to do this!");
    }

    @Override
    public void declareCabines(Player player, List<Cabine> hitCabin) {
        System.out.println("Not the right time to do this!");
    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Not the right time to do this!");
    }

    @Override
    public void declareEnginePower() {

    }


}
