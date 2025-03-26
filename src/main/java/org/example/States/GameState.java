package org.example.States;
import org.example.*;
import org.example.Components.*;
import org.example.Components.Component;

import java.util.List;
import java.awt.*;

//Set of actions that the Player can perform

public interface GameState {
    public void drawCard(Game game);

    //Ship Making Phase:
    public void takeComponent(Component component);
    public void bookComponent(Component component);
    public void putComponent(Component component, int x, int y);


    public void declareCabines(Player player, List<Cabine> hitCabin);
    public void declareCannonPower(Player player, List<Point> cannon);
    public void declareEnginePower();
    public boolean removeBattery();
    public boolean visitStation();

}
