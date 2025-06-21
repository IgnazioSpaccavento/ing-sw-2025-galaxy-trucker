//package org.example.View.TUI;
//
//import java.awt.Color;
//import java.io.ByteArrayOutputStream;
//import java.io.PrintStream;
//
//import org.example.Components.BatteryComponent;
//import org.example.Components.Cabine;
//import org.example.Components.CargoHold;
//import org.example.Components.Component;
//import org.example.Components.DoubleCannon;
//import org.example.Components.DoubleEngine;
//import org.example.Components.Shield;
//import org.example.Components.SingleCannon;
//import org.example.Components.SingleEngine;
//import org.example.Components.StructuralModules;
//import org.example.Components.VitalSupport;
//import static org.example.EnumerationType.ConnectionType.FUNCTION;
//import static org.example.EnumerationType.ConnectionType.UNIVERSAL;
//import org.example.Game;
//import org.example.Player;
//import org.example.Ship.ShipOne;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//public class TUIViewTest {
//
//    private TUIView tuiView;
//    private ShipOne testShip;
//
//    @BeforeEach
//    void setUp() throws Exception {
//        // Creo un gioco reale
//        Game testGame = new Game();
//        testGame.setLevel(1);
//
//        // Creo un player con una nave
//        Player testPlayer = new Player("TestPlayer", Color.RED, 1);
//        testShip = new ShipOne();
//        testPlayer.setShip(testShip);
//
//        // Aggiungo il player al gioco
//        testGame.setNewPlayer(testPlayer);
//
//        // Popolo la nave con tutti i tipi di componenti
//        populateShipWithAllComponents();
//
//        // Creo la TUIView
//        tuiView = new TUIView(testGame, testPlayer);
//    }
//
//    private void populateShipWithAllComponents() {
//        // Posiziono tutti i tipi di componenti nella nave
//
//        // BatteryComponent
//        BatteryComponent battery = new BatteryComponent(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 1, 3);
//        testShip.putComponent(6, 6, battery);
//
//        // Cabine (già presente la cabina centrale)
//        Cabine cabin = new Cabine(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 2, false);
//        testShip.putComponent(6, 7, cabin);
//
//        // CargoHold
//        CargoHold cargoHold = new CargoHold(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 3, false, 3);
//        cargoHold.addCargo(Color.RED);
//        cargoHold.addCargo(Color.BLUE);
//        testShip.putComponent(6, 8, cargoHold);
//
//        // DoubleCannon
//        DoubleCannon doubleCannon = new DoubleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 4);
//        testShip.putComponent(7, 6, doubleCannon);
//
//        // DoubleEngine
//        DoubleEngine doubleEngine = new DoubleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, FUNCTION, 5);
//        testShip.putComponent(7, 8, doubleEngine);
//
//        // Shield
//        Shield shield = new Shield(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 6);
//        testShip.putComponent(8, 6, shield);
//
//        // SingleCannon
//        SingleCannon singleCannon = new SingleCannon(FUNCTION, UNIVERSAL, UNIVERSAL, UNIVERSAL, 7);
//        testShip.putComponent(8, 7, singleCannon);
//
//        // SingleEngine
//        SingleEngine singleEngine = new SingleEngine(UNIVERSAL, UNIVERSAL, UNIVERSAL, FUNCTION, 8);
//        testShip.putComponent(8, 8, singleEngine);
//
//        // StructuralModules
//        StructuralModules structural = new StructuralModules(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 9);
//        testShip.putComponent(9, 6, structural);
//
//        // VitalSupport
//        VitalSupport vitalSupport = new VitalSupport(UNIVERSAL, UNIVERSAL, UNIVERSAL, UNIVERSAL, 10, Color.MAGENTA);
//        testShip.putComponent(9, 7, vitalSupport);
//    }
//
//    @Test
//    void testRenderGameWithAllComponents() {
//        // Cattura l'output della console
//        ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
//        PrintStream originalOut = System.out;
//        System.setOut(new PrintStream(outputStream));
//
//        try {
//            // Esegue il rendering del gioco
//            tuiView.renderGame();
//
//            String output = outputStream.toString();
//
//            // Verifica che l'output contenga elementi della nave
//            assertNotNull(output);
//            assertFalse(output.isEmpty());
//
//            // Verifica che contenga la griglia delle coordinate
//            assertTrue(output.contains("4"), "Should contain column coordinates");
//            assertTrue(output.contains("5"), "Should contain row coordinates");
//
//            // Verifica che contenga la legenda
//            assertTrue(output.contains("Legend:"), "Should contain legend");
//            assertTrue(output.contains("Connection Types Legend:"), "Should contain connection types legend");
//
//            // Stampa l'output per debug (opzionale)
//            System.setOut(originalOut);
//            System.out.println("=== RENDERED GAME OUTPUT ===");
//            System.out.println(output);
//            System.out.println("=== END OUTPUT ===");
//
//        } finally {
//            // Ripristina l'output originale
//            System.setOut(originalOut);
//        }
//    }
//
//    @Test
//    void testRenderShipStructure() {
//        // Verifica che la nave contenga tutti i componenti inseriti
//        assertNotNull(testShip.getComponent(6, 6)); // Battery
//        assertNotNull(testShip.getComponent(6, 7)); // Cabin
//        assertNotNull(testShip.getComponent(6, 8)); // CargoHold
//        assertNotNull(testShip.getComponent(7, 6)); // DoubleCannon
//        assertNotNull(testShip.getComponent(7, 7)); // Central Cabin
//        assertNotNull(testShip.getComponent(7, 8)); // DoubleEngine
//        assertNotNull(testShip.getComponent(8, 6)); // Shield
//        assertNotNull(testShip.getComponent(8, 7)); // SingleCannon
//        assertNotNull(testShip.getComponent(8, 8)); // SingleEngine
//        assertNotNull(testShip.getComponent(9, 6)); // StructuralModules
//        assertNotNull(testShip.getComponent(9, 7)); // VitalSupport
//
//        // Verifica i tipi dei componenti
//        assertEquals("BatteryComponent", testShip.getComponent(6, 6).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("Cabine", testShip.getComponent(6, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("CargoHold", testShip.getComponent(6, 8).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("DoubleCannon", testShip.getComponent(7, 6).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("Cabine", testShip.getComponent(7, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("DoubleEngine", testShip.getComponent(7, 8).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("Shield", testShip.getComponent(8, 6).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("SingleCannon", testShip.getComponent(8, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("SingleEngine", testShip.getComponent(8, 8).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("StructuralModules", testShip.getComponent(9, 6).getClass().getSimpleName(), "Il componente non è quello corretto.");
//        assertEquals("VitalSupport", testShip.getComponent(9, 7).getClass().getSimpleName(), "Il componente non è quello corretto.");
//
//    }
//
//    @Test
//    void testComponentFormatting() {
////        // Test per verificare che la formattazione dei componenti sia corretta
////        BatteryComponent battery = (BatteryComponent) testShip.getComponent(6, 6);
////        String batteryDisplay = battery.showComponent();
////
////        // Verifica che il display del componente abbia la struttura corretta
////        assertNotNull(batteryDisplay);
////        assertTrue(batteryDisplay.contains("┌"), "Should contain top border");
////        assertTrue(batteryDisplay.contains("└"), "Should contain bottom border");
////
////        // Verifica che ogni componente abbia una rappresentazione consistente
////        String[] lines = batteryDisplay.split("\n");
////        assertEquals(3, lines.length, "Component display should have 3 lines");
//    }
//
//    @Test
//    void testAllComponentsHaveConsistentFormatting() {
//        // Test per verificare che tutti i componenti abbiano formattazione consistente
//        Component[] components = {
//            testShip.getComponent(6, 6), // Battery
//            testShip.getComponent(6, 7), // Cabin
//            testShip.getComponent(6, 8), // CargoHold
//            testShip.getComponent(7, 6), // DoubleCannon
//            testShip.getComponent(7, 8), // DoubleEngine
//            testShip.getComponent(8, 6), // Shield
//            testShip.getComponent(8, 7), // SingleCannon
//            testShip.getComponent(8, 8), // SingleEngine
//            testShip.getComponent(9, 6), // StructuralModules
//            testShip.getComponent(9, 7)  // VitalSupport
//        };
//
//        for (Component component : components) {
//            if (component != null) {
////                String display = component.showComponent();
////                String[] lines = display.split("\n");
////
////                // Ogni componente dovrebbe avere esattamente 3 linee
////                assertEquals(3, lines.length,
////                    "Component " + component.getClass().getSimpleName() + " should have 3 lines");
////
////                // Ogni linea dovrebbe avere una lunghezza consistente
////                assertTrue(lines[0].length() >= 5,
////                    "First line should be at least 5 characters for " + component.getClass().getSimpleName());
////                assertTrue(lines[1].length() >= 5,
////                    "Second line should be at least 5 characters for " + component.getClass().getSimpleName());
////                assertTrue(lines[2].length() >= 5,
////                    "Third line should be at least 5 characters for " + component.getClass().getSimpleName());
//            }
//        }
//    }
//}