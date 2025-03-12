package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.util.List;

public abstract class AdventureCard {
    public abstract void playCard(List<MutablePair<Player, Integer>>ranking, int i);
}
