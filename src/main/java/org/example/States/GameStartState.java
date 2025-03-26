package org.example.States;

import org.example.Components.Cabine;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class GameStartState implements GameState {
    @Override
    public void declareCabines(Player player, List<Cabine> hitCabin) {
        System.out.println("Non puoi farlo");
    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Non puoi farlo");
    }

    @Override
    public void declareEnginePower(List<Point> engines) {
        System.out.println("Non puoi farlo");
    }


}
