package org.example.States;
import org.example.*;
import org.example.AdventureCard.AdventureCard;
import org.example.Components.Cabine;

import java.awt.*;
import java.util.List;

public class DrawCardState implements GameState {
    @Override
    public void drawCard(Game game) {
        AdventureCard card = game.getDeck().peek();
        card.playCard(game, game.getRanking());
    }

    @Override
    public void declareCabines(Player player, List<Cabine> hitCabin) {
        System.out.println("Non puoi farlo ora");
    }

    @Override
    public void declareCannonPower(Player player, List<Point> cannon) {
        System.out.println("Non puoi farlo ora");
    }

    @Override
    public void declareEnginePower() {

    }
}
