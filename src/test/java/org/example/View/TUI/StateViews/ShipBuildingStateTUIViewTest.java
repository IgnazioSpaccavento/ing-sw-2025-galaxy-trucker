//package org.example.View.TUI.StateViews;
//
//import java.awt.Color;
//import java.util.List;
//
//import org.example.Components.BatteryComponent;
//import org.example.Components.Cabine;
//import org.example.Components.DoubleCannon;
//import org.example.Components.DoubleEngine;
//import org.example.Components.Shield;
//import org.example.Components.SingleCannon;
//import org.example.Components.SingleEngine;
//import org.example.Components.VitalSupport;
//import org.example.EnumerationType.ConnectionType;
//import org.example.Game;
//import org.example.Player;
//import org.example.Ship.Ship;
//import org.example.States.ShipBuildingState;
//import org.example.View.TUI.TUIScreenBuffer;
//import static org.junit.jupiter.api.Assertions.assertTrue;
//import org.junit.jupiter.api.Test;
//
//public class ShipBuildingStateTUIViewTest {
//
//    @Test
//    void testShipBuildingStateRendering() throws Exception {
//        // Crea un buffer di prova
//        TUIScreenBuffer buffer = new TUIScreenBuffer(120, 50);
//
//        // Crea un gioco con ShipBuildingState
//        Game game = new Game();
//        game.setLevel(1);
//        game.setNumPlayers(2);
//        Player player = new Player("TestPlayer", Color.BLUE, 1);
//        game.setNewPlayer(player);
//        game.setNewPlayer(new Player("Player2", Color.RED, 1));
//
//        // Crea e imposta lo ShipBuildingState
//        ShipBuildingState shipBuildingState = new ShipBuildingState(game);
//        game.setNewGameState(shipBuildingState);
//
//        // Aggiungi componenti uncovered per testare la visualizzazione
//        addUncoveredComponentsToState(shipBuildingState, player);
//
//        // Crea la view
//        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(player.getShip(), game.getLevel());
//
//        // Renderizza
//        view.render(buffer, player, 0, 50);
//
//        // Stampa l'output
//        System.out.println("=== SHIP BUILDING STATE VIEW TEST ===");
//        System.out.println(buffer.renderToString());
//
//        // Verifica che alcuni elementi siano presenti
//        String output = buffer.renderToString();
//        assertTrue(output.contains("SHIP CONSTRUCTION"));
//        assertTrue(output.contains("Player: TestPlayer"));
//        assertTrue(output.contains("Uncovered Components"));
//    }
//
//    private Game createMockGame() {
//        // Crea un oggetto Game mock molto semplice
//        return new Game() {
//            @Override
//            public String toString() {
//                return "MockGame";
//            }
//        };
//    }
//
//    private Player createMockPlayer() {
//        Player player = new Player("TestPlayer", Color.BLUE, 1);
//
//        // Imposta alcuni crediti
//        player.setCredit(150);
//
//        // Ottieni la nave del giocatore
//        Ship ship = player.getShip();
//
//        // Aggiungi alcuni componenti alla nave per testare il rendering
//        addTestComponentsToShip(ship);
//
//        // Aggiungi alcuni componenti prenotati
//        addBookedComponentsToShip(ship);
//
//        // Simula un componente "preso"
//        addTookComponentToShip(ship);
//
//        // Aggiungi alcuni elementi al cargo
//        addCargoToShip(ship);
//
//        return player;
//    }
//
//    private void addTestComponentsToShip(Ship ship) {
//        try {
//            // Aggiungi una cabina al centro con costruttore corretto
//            Cabine cabine = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL,
//                                     ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, true);
//            ship.putComponent(7, 7, cabine);
//
//            // Aggiungi un motore con costruttore corretto
//            SingleEngine engine = new SingleEngine(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL,
//                                                  ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2);
//            ship.putComponent(6, 7, engine);
//
//            // Aggiungi un cannone con costruttore corretto
//            SingleCannon cannon = new SingleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL,
//                                                  ConnectionType.UNIVERSAL, ConnectionType.SMOOTH, 3);
//            ship.putComponent(8, 7, cannon);
//
//            // Aggiungi uno scudo con costruttore corretto
//            Shield shield = new Shield(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL,
//                                     ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4);
//            ship.putComponent(7, 6, shield);
//
//            // Aggiungi una batteria con costruttore corretto
//            BatteryComponent battery = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL,
//                                                           ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5, 3);
//            ship.putComponent(7, 8, battery);
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'aggiungere componenti alla nave: " + e.getMessage());
//        }
//    }
//
//    private void addBookedComponentsToShip(Ship ship) {
//        try {
//            // Aggiungi alcuni componenti prenotati con costruttori corretti
//            DoubleCannon doubleCannon = new DoubleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL,
//                                                        ConnectionType.UNIVERSAL, ConnectionType.SMOOTH, 6);
//            ship.bookComponent(doubleCannon);
//
//            DoubleEngine doubleEngine = new DoubleEngine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL,
//                                                        ConnectionType.UNIVERSAL, ConnectionType.FUNCTION, 7);
//            ship.bookComponent(doubleEngine);
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'aggiungere componenti prenotati: " + e.getMessage());
//        }
//    }
//
//    private void addTookComponentToShip(Ship ship) {
//        try {
//            // Simula un componente "preso" con costruttore corretto
//            VitalSupport vitalSupport = new VitalSupport(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL,
//                                                        ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 8, Color.GREEN);
//            ship.takeComponent(vitalSupport);
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'impostare il componente preso: " + e.getMessage());
//        }
//    }
//
//    private void addCargoToShip(Ship ship) {
//        try {
//            // Aggiungi alcuni elementi al cargo
//            List<Color> cargo = ship.getCargo();
//            cargo.add(Color.RED);
//            cargo.add(Color.GREEN);
//            cargo.add(Color.BLUE);
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'aggiungere elementi al cargo: " + e.getMessage());
//        }
//    }
//
//    @Test
//    public void testIndividualMethods() {
//        System.out.println("\n=== TESTING INDIVIDUAL METHODS ===");
//
//        Player mockPlayer = createMockPlayer();
//        Ship mockShip = mockPlayer.getShip();
//        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(mockShip, game.get);
//
//        System.out.println("State Title: " + view.getStateTitle());
//        System.out.println("\nInstructions: " + view.renderInstructions());
//        System.out.println("\nAvailable Commands: " + view.renderAvailableCommands());
//
//        System.out.println("\n--- Small Decks (4 decks) ---");
//        System.out.println(view.renderSmallDecks(4));
//
//        System.out.println("\n--- Took Component ---");
//        System.out.println(view.renderTookComponent());
//
//        System.out.println("\n--- Booked Components ---");
//        System.out.println(view.renderBookedComponent());
//    }
//
//    @Test
//    void testUncoveredComponentsMultipleRows() throws Exception {
//        System.out.println("\n=== TESTING UNCOVERED COMPONENTS WITH MULTIPLE ROWS ===");
//
//        // Crea un buffer più grande per vedere meglio l'output
//        TUIScreenBuffer buffer = new TUIScreenBuffer(180, 60);
//
//        // Crea un gioco con ShipBuildingState
//        Game game = new Game();
//        game.setLevel(1);
//        game.setNumPlayers(2);
//        Player player = new Player("TestPlayer", Color.BLUE, 1);
//        game.setNewPlayer(player);
//        game.setNewPlayer(new Player("Player2", Color.RED, 1));
//
//        // Crea e imposta lo ShipBuildingState
//        ShipBuildingState shipBuildingState = new ShipBuildingState(game);
//        game.setNewGameState(shipBuildingState);
//
//        // Aggiungi molti componenti uncovered per testare le righe multiple
//        addManyUncoveredComponents(shipBuildingState, player);
//
//        // Crea la view
//        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(player.getShip());
//
//        // Renderizza
//        view.render(buffer, game, player, 0, 60);
//
//        // Stampa l'output
//        System.out.println("=== OUTPUT WITH MULTIPLE ROWS OF UNCOVERED COMPONENTS ===");
//        System.out.println(buffer.renderToString());
//
//        // Verifica che gli uncovered components siano presenti
//        String output = buffer.renderToString();
//        assertTrue(output.contains("Uncovered Components"));
//
//        // Verifica che ci siano più righe (cerca componenti con indici diversi)
//        assertTrue(output.contains("0:") && output.contains("15:"),
//                   "Dovrebbero esserci componenti nelle prime due righe");
//    }
//
//    private void addUncoveredComponentsToState(ShipBuildingState state, Player player) {
//        try {
//            // Simula l'aggiunta di diversi componenti uncovered
//            // Per farlo, dobbiamo prima prendere i componenti e poi lasciarli
//
//            // Prendiamo 20 componenti diversi per testare la visualizzazione a righe multiple
//            for (int i = 0; i < 20; i++) {
//                // Prendi un componente
//                state.takeComponent(player);
//
//                // Lascialo (questo lo aggiunge agli uncovered components)
//                state.leaveComponent(player);
//            }
//
//            System.out.println("Aggiunti 20 componenti uncovered per il test");
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'aggiungere componenti uncovered: " + e.getMessage());
//
//            // Se il metodo sopra fallisce, proviamo un approccio alternativo
//            // creando manualmente alcuni componenti uncovered
//            try {
//                addManualUncoveredComponents(state, player);
//            } catch (Exception e2) {
//                System.err.println("Errore anche con il metodo alternativo: " + e2.getMessage());
//            }
//        }
//    }
//
//    private void addManualUncoveredComponents(ShipBuildingState state, Player player) {
//        try {
//            // Crea manualmente alcuni componenti diversi e aggiungili come uncovered
//            // Questo metodo usa reflection per accedere alla lista privata se necessario
//
//            // Metodo alternativo: proviamo a prendere e lasciare componenti uno alla volta
//            // se ci sono componenti disponibili nello stack
//
//            var allComponents = state.getAllComponents();
//            if (!allComponents.isEmpty()) {
//                // Prendi e lascia alcuni componenti per creare uncovered
//                for (int i = 0; i < Math.min(18, allComponents.size()); i++) {
//                    try {
//                        state.takeComponent(player);
//                        state.leaveComponent(player);
//                    } catch (Exception ex) {
//                        break; // Smetti se ci sono errori
//                    }
//                }
//                System.out.println("Aggiunti componenti uncovered con metodo alternativo");
//            } else {
//                System.out.println("Nessun componente disponibile per creare uncovered components");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Errore nel metodo manuale: " + e.getMessage());
//        }
//    }
//
//    private void addManyUncoveredComponents(ShipBuildingState state, Player player) {
//        try {
//            // Prova ad aggiungere 25 componenti per testare 2 righe complete
//            var allComponents = state.getAllComponents();
//            if (allComponents.size() >= 25) {
//                for (int i = 0; i < 25; i++) {
//                    try {
//                        state.takeComponent(player);
//                        state.leaveComponent(player);
//                    } catch (Exception ex) {
//                        System.err.println("Errore al componente " + i + ": " + ex.getMessage());
//                        break;
//                    }
//                }
//                System.out.println("Aggiunti 25 componenti uncovered per testare righe multiple");
//            } else {
//                // Se non ci sono abbastanza componenti, usa quelli disponibili
//                int available = allComponents.size();
//                for (int i = 0; i < available; i++) {
//                    try {
//                        state.takeComponent(player);
//                        state.leaveComponent(player);
//                    } catch (Exception ex) {
//                        break;
//                    }
//                }
//                System.out.println("Aggiunti " + available + " componenti uncovered (tutti quelli disponibili)");
//            }
//
//        } catch (Exception e) {
//            System.err.println("Errore nell'aggiungere molti componenti uncovered: " + e.getMessage());
//        }
//    }
//}