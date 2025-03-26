package org.example;
import org.example.Components.Component;

import java.util.List;
import java.awt.*;

//Set of actions that the Player can perform

public interface GameState {

    public void drawCard(Game game);

    //Ship Making Phase:
    public void takeComponent(Player player, Component component);
    public void bookComponent(Player player, Component component);
    public void putComponent(Player player, Component component, int x, int y);


    public void declareCabines(Player player, List<Point> hitCabin);
    public void declareCannonPower(Player player, List<Point> cannon);
    public void declareEnginePower(Player player, List<Point> engine);

}
