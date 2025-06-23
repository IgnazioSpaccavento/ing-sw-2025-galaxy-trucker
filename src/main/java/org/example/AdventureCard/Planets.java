package org.example.AdventureCard;

import java.awt.Color;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.Game;
import org.example.States.Planets.LandPlanet;
import org.example.States.Planets.PlanetsState;

public class Planets extends AdventureCard {
    private final List<HashMap<Color, Integer>> cargoPlanet;
    private final int lostDays;
    private Deque<PlanetsState> phases;

    public Planets(int numPlanet, int lostDays, List<HashMap<Color, Integer>> cargoForPlanet, int id, int level){
        super(id, level);
        this.lostDays = lostDays;
        cargoPlanet = new ArrayList<>();
        phases = new ArrayDeque<>();
        for (HashMap<Color, Integer> cargo : cargoForPlanet) {
            HashMap<Color, Integer> planet = new HashMap<>();
            for (Color color : cargo.keySet()) {
                planet.put(color, cargo.get(color));
            }
            cargoPlanet.add(planet);
        }
    }

    public List<HashMap<Color, Integer>> getCargoPlanet(){
        return cargoPlanet;
    }

    public void playCard(Game game) {
        System.out.println("entrato in planets!!!!");
        System.out.println(game.getRanking());
        this.game = game;
        phases.addFirst(new LandPlanet(game, this));
        nextState();
    }

    @Override
    public void nextState() {
        if(this.phases.peek() != null)
            this.game.setNewGameState(this.phases.pop());
    }

    public void setPhases(Deque<PlanetsState> phases) {
        this.phases = phases;
    }

    public Deque<PlanetsState> getPhases() {
        return phases;
    }

    public int getLostDays() {
        return lostDays;
    }

    @Override
    public Map<String, Object> createSpecificData() {
        Map<String, Object> specificData = new HashMap<>();
        specificData.put("lostDays", this.lostDays);

        List<Map<String, Integer>> cargoData = new ArrayList<>();
        for (HashMap<Color, Integer> cargoMap : this.cargoPlanet) {
            Map<String, Integer> planetMap = new HashMap<>();
            for (Color color : cargoMap.keySet()) {
                planetMap.put(color.toString(), cargoMap.get(color));
            }
            cargoData.add(planetMap);
        }
        specificData.put("cargoPlanet", cargoData);
        
        return specificData;
    }
}
