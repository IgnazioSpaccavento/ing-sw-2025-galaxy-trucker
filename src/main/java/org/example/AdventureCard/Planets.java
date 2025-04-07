package org.example.AdventureCard;

import java.awt.Color;
import java.util.*;

import org.example.Game;
import org.example.GameState;
import org.example.States.DrawCardState;
import org.example.States.Planets.LandPlanet;
import org.example.States.Planets.PlanetCargo;
import org.example.States.Planets.PlanetsState;


public class Planets extends AdventureCard {
    private final List<HashMap<Color, Integer>> cargoPlanet;
    private final int lostDays;
    Deque<PlanetsState> phases;

    public Planets(int numPlanet, int lostDays, List<HashMap<Color, Integer>> cargoForPlanet, int id, int level){
        super(id, level);
        this.lostDays = lostDays;
        cargoPlanet = new ArrayList<>();
        phases = new ArrayDeque<>();
        for (HashMap<Color, Integer> cargo : cargoForPlanet) {
            HashMap<Color, Integer> planet = new HashMap<>(cargo);
            cargoPlanet.add(planet);
        }
    }

    public List<HashMap<Color, Integer>> getCargoPlanet(){
        return cargoPlanet;
    }

    public void playCard(Game game) {
        this.game = game;
        phases.add(new LandPlanet(game));
        phases.add(new PlanetCargo(game, this));
        nextState();
    }

    @Override
    public void nextState() {
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
        else game.setNewGameState(new DrawCardState(this.game));
    }

}
