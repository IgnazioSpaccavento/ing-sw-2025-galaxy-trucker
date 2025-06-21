//package org.example.View.TUI.StateViews;
//
//import org.example.AdventureCard.AbandonedShip;
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.junit.jupiter.api.Assertions.assertFalse;
//import static org.junit.jupiter.api.Assertions.assertNotNull;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//
//class AbandonedShipTUIViewTest {
//
//    private AbandonedShipTUIView view;
//    private AbandonedShip abandonedShip;
//
//    @BeforeEach
//    void setUp() {
//        view = new AbandonedShipTUIView();
//        // Creo un AbandonedShip con valori di test: 3 astronauti, 100 reward, 2 giorni persi, id 1, livello 1
//        abandonedShip = new AbandonedShip(3, 100, 2, 1, 1);
//    }
//
//    @Test
//    void testRenderAbandonedShipCard() {
//        String result = view.renderAbandonedShipCard(abandonedShip);
//
//        // Stampo il risultato per vedere come appare
//        System.out.println("=== RENDERING ABANDONED SHIP CARD ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico che il risultato non sia null o vuoto
//        assertNotNull(result);
//        assertFalse(result.isEmpty());
//
//        // Verifico che contenga il titolo
//        assertTrue(result.contains("ABANDONED SHIP"));
//
//        // Verifico che contenga le emoji e i valori corretti
//        assertTrue(result.contains("👨‍🚀"));
//        assertTrue(result.contains("🏆"));
//        assertTrue(result.contains("❌"));
//
//        // Verifico i valori specifici
//        assertTrue(result.contains("3")); // numNeededAstronaut
//        assertTrue(result.contains("100")); // reward
//        assertTrue(result.contains("2 days")); // lostDays
//
//        // Verifico la struttura del rettangolo
//        assertTrue(result.contains("┌────────────────────────────────────────┐"));
//        assertTrue(result.contains("└────────────────────────────────────────┘"));
//        assertTrue(result.contains("│"));
//
//        // Verifico che contenga i codici colore ANSI per il rosso
//        assertTrue(result.contains("\u001B[31m")); // Codice colore rosso
//        assertTrue(result.contains("\u001B[0m"));  // Codice reset colore
//    }
//
//    @Test
//    void testRenderAbandonedShipCardWithDifferentValues() {
//        // Test con valori diversi
//        AbandonedShip differentShip = new AbandonedShip(5, 250, 1, 2, 2);
//        String result = view.renderAbandonedShipCard(differentShip);
//
//        System.out.println("=== RENDERING CON VALORI DIVERSI ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        // Verifico i nuovi valori
//        assertTrue(result.contains("5")); // numNeededAstronaut
//        assertTrue(result.contains("250")); // reward
//        assertTrue(result.contains("1 days")); // lostDays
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
//        assertTrue(result.contains("choose double engine + battery"));
//        assertTrue(result.contains("deselect double engine + battery"));
//        assertTrue(result.contains("ready"));
//    }
//
//    @Test
//    void testRenderFeedback() {
//        // Test con feedback vuoto inizialmente
//        String result = view.renderFeedback();
//        assertEquals("", result);
//
//        // Test dopo aver impostato un messaggio
//        String testMessage = "Test feedback message";
//        view.setFeedback(testMessage);
//        result = view.renderFeedback();
//
//        System.out.println("=== FEEDBACK MESSAGE ===");
//        System.out.println("'" + result + "'");
//        System.out.println("=== FINE FEEDBACK ===");
//
//        assertEquals(testMessage, result);
//    }
//
//    @Test
//    void testSetFeedback() {
//        String testMessage = "Test message";
//        view.setFeedback(testMessage);
//
//        assertEquals(testMessage, view.renderFeedback());
//    }
//
//    @Test
//    void testClearFeedback() {
//        // Imposto un messaggio
//        view.setFeedback("Some message");
//        assertFalse(view.renderFeedback().isEmpty());
//
//        // Pulisco il feedback
//        view.clearFeedback();
//        assertEquals("", view.renderFeedback());
//    }
//
//    @Test
//    void testRenderAbandonedShipCardFormatting() {
//        String result = view.renderAbandonedShipCard(abandonedShip);
//
//        // Verifico che ogni riga abbia la lunghezza corretta (42 caratteri inclusi i bordi)
//        String[] lines = result.split("\n");
//
//        System.out.println("=== ANALISI FORMATTAZIONE ===");
//        System.out.println("Numero di righe: " + lines.length);
//        for (int i = 0; i < lines.length; i++) {
//            System.out.println("Riga " + (i+1) + " (lunghezza " + lines[i].length() + "): '" + lines[i] + "'");
//        }
//        System.out.println("=== FINE ANALISI ===");
//
//        // La prima e ultima riga dovrebbero avere 42 caratteri
//        assertEquals(42, lines[0].length()); // ┌────────────────────────────────────────┐
//        assertEquals(42, lines[lines.length - 1].length()); // └────────────────────────────────────────┘
//
//        // Verifico che ci siano almeno 9 righe (struttura minima del rettangolo)
//        assertTrue(lines.length >= 9);
//    }
//
//    @Test
//    void testRenderAbandonedShipCardWithZeroValues() {
//        // Test con valori zero
//        AbandonedShip zeroShip = new AbandonedShip(0, 0, 0, 3, 1);
//        String result = view.renderAbandonedShipCard(zeroShip);
//
//        System.out.println("=== RENDERING CON VALORI ZERO ===");
//        System.out.println(result);
//        System.out.println("=== FINE RENDERING ===");
//
//        assertNotNull(result);
//        assertTrue(result.contains("0")); // Dovrebbe contenere almeno uno zero
//        assertTrue(result.contains("0 days")); // Per i giorni persi
//    }
//}