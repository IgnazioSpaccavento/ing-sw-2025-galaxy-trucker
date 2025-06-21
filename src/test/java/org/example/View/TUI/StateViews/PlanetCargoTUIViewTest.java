//package org.example.View.TUI.StateViews;
//
//import java.awt.Color;
//import java.util.ArrayList;
//import java.util.HashMap;
//import java.util.List;
//
//import org.example.AdventureCard.Planets;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//class PlanetCargoTUIViewTest {
//
//    private PlanetCargoTUIView view;
//    private Planets planets;
//
//    @BeforeEach
//    void setUp() {
//        view = new PlanetCargoTUIView();
//
//        // Creo una lista di cargo per i pianeti
//        List<HashMap<Color, Integer>> cargoForPlanets = new ArrayList<>();
//
//        // Pianeta 1: 2 rossi, 1 verde, 3 blu
//        HashMap<Color, Integer> planet1Cargo = new HashMap<>();
//        planet1Cargo.put(Color.RED, 2);
//        planet1Cargo.put(Color.GREEN, 1);
//        planet1Cargo.put(Color.BLUE, 3);
//        cargoForPlanets.add(planet1Cargo);
//
//        // Pianeta 2: 1 giallo, 2 rossi
//        HashMap<Color, Integer> planet2Cargo = new HashMap<>();
//        planet2Cargo.put(Color.YELLOW, 1);
//        planet2Cargo.put(Color.RED, 2);
//        cargoForPlanets.add(planet2Cargo);
//
//        // Creo l'oggetto Planets: 2 pianeti, 3 giorni persi, id 1, livello 1
//        planets = new Planets(2, 3, cargoForPlanets, 1, 1);
//    }
//
//    @Test
//    void testRenderPlanetsCard() {
//        String result = view.renderPlanetsCard(planets);
//
//        // Stampo il risultato per vedere come appare
//        System.out.println("=== RENDERING PLANETS CARD ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che il risultato non sia null o vuoto
//        assertNotNull(result);
//        assertFalse(result.isEmpty());
//
//        // Verifico che contenga il titolo
//        assertTrue(result.contains("PLANETS"));
//
//        // Verifico che contenga le emoji colorate
//        assertTrue(result.contains("🟥")); // RED
//        assertTrue(result.contains("🟩")); // GREEN
//        assertTrue(result.contains("🟦")); // BLUE
//        assertTrue(result.contains("🟨")); // YELLOW
//
//        // Verifico che contenga i pianeti
//        assertTrue(result.contains("Planet 1"));
//        assertTrue(result.contains("Planet 2"));
//
//        // Verifico i valori specifici dei cargo
//        assertTrue(result.contains("🟥:2")); // 2 rossi
//        assertTrue(result.contains("🟩:1")); // 1 verde
//        assertTrue(result.contains("🟦:3")); // 3 blu
//        assertTrue(result.contains("🟨:1")); // 1 giallo
//
//        // Verifico i giorni persi
//        assertTrue(result.contains("3 days"));
//
//        // Verifico la struttura del rettangolo
//        assertTrue(result.contains("┌────────────────────────────┐"));
//        assertTrue(result.contains("└────────────────────────────┘"));
//        assertTrue(result.contains("│"));
//
//        // Verifico che contenga i codici colore ANSI per il verde
//        assertTrue(result.contains("\u001B[32m")); // Codice colore verde
//        assertTrue(result.contains("\u001B[0m"));  // Codice reset colore
//    }
//
//    @Test
//    void testRenderPlanetsCardWithSinglePlanet() {
//        // Test con un solo pianeta
//        List<HashMap<Color, Integer>> singlePlanetCargo = new ArrayList<>();
//        HashMap<Color, Integer> planetCargo = new HashMap<>();
//        planetCargo.put(Color.BLUE, 5);
//        planetCargo.put(Color.YELLOW, 2);
//        singlePlanetCargo.add(planetCargo);
//
//        Planets singlePlanet = new Planets(1, 1, singlePlanetCargo, 2, 1);
//        String result = view.renderPlanetsCard(singlePlanet);
//
//        System.out.println("=== RENDERING SINGOLO PIANETA ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che contenga solo Planet 1
//        assertTrue(result.contains("Planet 1"));
//        assertFalse(result.contains("Planet 2"));
//
//        // Verifico i cargo specifici
//        assertTrue(result.contains("🟦:5"));
//        assertTrue(result.contains("🟨:2"));
//
//        // Verifico i giorni persi
//        assertTrue(result.contains("1 days"));
//    }
//
//    @Test
//    void testRenderPlanetsCardWithZeroCargo() {
//        // Test con cargo a zero (non dovrebbero apparire)
//        List<HashMap<Color, Integer>> zeroCargo = new ArrayList<>();
//        HashMap<Color, Integer> planetCargo = new HashMap<>();
//        planetCargo.put(Color.RED, 0);
//        planetCargo.put(Color.GREEN, 2);
//        planetCargo.put(Color.BLUE, 0);
//        zeroCargo.add(planetCargo);
//
//        Planets planetsWithZero = new Planets(1, 2, zeroCargo, 3, 1);
//        String result = view.renderPlanetsCard(planetsWithZero);
//
//        System.out.println("=== RENDERING CON CARGO ZERO ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che contenga solo i cargo con quantità > 0
//        assertTrue(result.contains("🟩:2"));
//        assertFalse(result.contains("🟥:0"));
//        assertFalse(result.contains("🟦:0"));
//    }
//
//    @Test
//    void testRenderPlanetsCardWithMultiplePlanets() {
//        // Test con 3 pianeti
//        List<HashMap<Color, Integer>> multiplePlanets = new ArrayList<>();
//
//        // Pianeta 1
//        HashMap<Color, Integer> planet1 = new HashMap<>();
//        planet1.put(Color.RED, 1);
//        multiplePlanets.add(planet1);
//
//        // Pianeta 2
//        HashMap<Color, Integer> planet2 = new HashMap<>();
//        planet2.put(Color.GREEN, 2);
//        multiplePlanets.add(planet2);
//
//        // Pianeta 3
//        HashMap<Color, Integer> planet3 = new HashMap<>();
//        planet3.put(Color.BLUE, 3);
//        multiplePlanets.add(planet3);
//
//        Planets multiPlanets = new Planets(3, 5, multiplePlanets, 4, 2);
//        String result = view.renderPlanetsCard(multiPlanets);
//
//        System.out.println("=== RENDERING PIANETI MULTIPLI ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che contenga tutti e 3 i pianeti
//        assertTrue(result.contains("Planet 1"));
//        assertTrue(result.contains("Planet 2"));
//        assertTrue(result.contains("Planet 3"));
//
//        // Verifico i cargo specifici
//        assertTrue(result.contains("🟥:1"));
//        assertTrue(result.contains("🟩:2"));
//        assertTrue(result.contains("🟦:3"));
//
//        // Verifico i giorni persi
//        assertTrue(result.contains("5 days"));
//    }
//
//    @Test
//    void testRenderInstructions() {
//        String result = view.renderInstructions();
//
//        System.out.println("=== ISTRUZIONI ===");
//        System.out.println("'" + result + "'");
//        System.out.println("=== FINE ISTRUZIONI ===");
//
//        assertNotNull(result);
//        assertEquals("PlanetCargo State", result);
//    }
//
//    @Test
//    void testRenderAvailableCommands() {
//        String result = view.renderAvailableCommands();
//
//        System.out.println("=== COMANDI DISPONIBILI ===");
//        System.out.println(result);
//        System.out.println("=== FINE COMANDI ===");
//
//        assertNotNull(result);
//        assertFalse(result.isEmpty());
//
//        // Verifico che contenga i comandi principali
//        assertTrue(result.contains("quit"));
//        assertTrue(result.contains("state"));
//        assertTrue(result.contains("chat"));
//        assertTrue(result.contains("print ship"));
//        assertTrue(result.contains("add cargo"));
//        assertTrue(result.contains("remove cargo"));
//        assertTrue(result.contains("ready"));
//    }
//
//    @Test
//    void testRenderPlanetsCardFormatting() {
//        String result = view.renderPlanetsCard(planets);
//
//        // Verifico che ogni riga abbia la lunghezza corretta (30 caratteri)
//        String[] lines = result.split("\n");
//
//        System.out.println("=== ANALISI FORMATTAZIONE ===");
//        System.out.println("Numero di righe: " + lines.length);
//        for (int i = 0; i < lines.length; i++) {
//            System.out.println("Riga " + (i+1) + " (lunghezza " + lines[i].length() + "): '" + lines[i] + "'");
//        }
//        System.out.println("=== FINE ANALISI ===");
//
//        // La prima e ultima riga dovrebbero avere 30 caratteri
//        assertEquals(30, lines[0].length()); // ┌────────────────────────────┐
//        assertEquals(30, lines[lines.length - 1].length()); // └────────────────────────────┘
//
//        // Verifico che ci siano almeno 10 righe (struttura minima del rettangolo)
//        assertTrue(lines.length >= 10);
//
//        // Verifico che la maggior parte delle righe abbia 30 caratteri
//        int correctLengthCount = 0;
//        for (String line : lines) {
//            if (line.length() == 30) {
//                correctLengthCount++;
//            }
//        }
//
//        // Almeno l'80% delle righe dovrebbe avere la lunghezza corretta
//        assertTrue(correctLengthCount >= lines.length * 0.8,
//                   "Solo " + correctLengthCount + " righe su " + lines.length + " hanno la lunghezza corretta");
//    }
//
//    @Test
//    void testRenderPlanetsCardWithAllColors() {
//        // Test con tutti i colori disponibili
//        List<HashMap<Color, Integer>> allColorsCargo = new ArrayList<>();
//        HashMap<Color, Integer> planetCargo = new HashMap<>();
//        planetCargo.put(Color.RED, 1);
//        planetCargo.put(Color.GREEN, 2);
//        planetCargo.put(Color.BLUE, 3);
//        planetCargo.put(Color.YELLOW, 4);
//        allColorsCargo.add(planetCargo);
//
//        Planets allColorsPlanet = new Planets(1, 0, allColorsCargo, 5, 1);
//        String result = view.renderPlanetsCard(allColorsPlanet);
//
//        System.out.println("=== RENDERING TUTTI I COLORI ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che contenga tutte le emoji colorate
//        assertTrue(result.contains("🟥:1"));
//        assertTrue(result.contains("🟩:2"));
//        assertTrue(result.contains("🟦:3"));
//        assertTrue(result.contains("🟨:4"));
//
//        // Verifico 0 giorni persi
//        assertTrue(result.contains("0 days"));
//    }
//}