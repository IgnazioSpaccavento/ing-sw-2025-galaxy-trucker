package org.example.States;

import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class WaitingPlayersState extends GameState {
    @Override
    public void drawCard(Player player) {System.out.println("Not now!");}
    @Override
    public void takeComponent(Player player, Component component) {System.out.println("Not now!");}
    @Override
    public void bookComponent(Player player, Component component) {System.out.println("Not now!");}
    @Override
    public void putComponent(Player player, Component component, int x, int y) {System.out.println("Not now!");}
    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {System.out.println("Not now!");}
    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {System.out.println("Not now!");}
    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {System.out.println("Not now!");}
    @Override
    public void chooseBatteryComponent(Player player, List<MutablePair<Point, Integer>> batteryComponents) {System.out.println("Not now!");}

}
