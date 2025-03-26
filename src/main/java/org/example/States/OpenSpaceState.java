package org.example.States;

import org.example.Components.*;
import org.example.*;
import org.example.Components.Component;

import java.util.List;

import java.awt.*;
import java.util.ArrayList;

public class OpenSpaceState extends GameState{
    @Override
    public void drawCard(Player player) {

    }

    @Override
    public void takeComponent(Player player, Component component) {

    }

    @Override
    public void bookComponent(Player player, Component component) {

    }

    @Override
    public void putComponent(Player player, Component component, int x, int y) {

    }

    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {

    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Not the right time to do this!");
    }

    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {

    }



}
