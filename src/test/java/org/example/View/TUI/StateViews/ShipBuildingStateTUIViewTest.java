package org.example.View.TUI.StateViews;

import java.awt.Color;
import java.util.List;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.VitalSupport;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.TUIScreenBuffer;
import org.junit.jupiter.api.Test;

public class ShipBuildingStateTUIViewTest {

    @Test
    public void testShipBuildingStateRendering() {
        // Crea oggetti mock per il test
        Game mockGame = createMockGame();
        Player mockPlayer = createMockPlayer();
        Ship mockShip = mockPlayer.getShip();
        
        // Crea la view
        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(mockShip);
        
        // Crea un buffer per il rendering
        TUIScreenBuffer buffer = new TUIScreenBuffer(120, 50);
        
        // Renderizza lo stato
        view.render(buffer, mockGame, mockPlayer, 0, 50);
        
        // Stampa l'output
        System.out.println("=== SHIP BUILDING STATE TEST OUTPUT ===");
        System.out.println();
        
        // Stampa il contenuto del buffer usando renderToString()
        String output = buffer.renderToString();
        System.out.println(output);
        
        System.out.println();
        System.out.println("=== END OF OUTPUT ===");
    }
    
    private Game createMockGame() {
        // Crea un oggetto Game mock molto semplice
        return new Game() {
            @Override
            public String toString() {
                return "MockGame";
            }
        };
    }
    
    private Player createMockPlayer() {
        Player player = new Player("TestPlayer", Color.BLUE, 1);
        
        // Imposta alcuni crediti
        player.setCredit(150);
        
        // Ottieni la nave del giocatore
        Ship ship = player.getShip();
        
        // Aggiungi alcuni componenti alla nave per testare il rendering
        addTestComponentsToShip(ship);
        
        // Aggiungi alcuni componenti prenotati
        addBookedComponentsToShip(ship);
        
        // Simula un componente "preso"
        addTookComponentToShip(ship);
        
        // Aggiungi alcuni elementi al cargo
        addCargoToShip(ship);
        
        return player;
    }
    
    private void addTestComponentsToShip(Ship ship) {
        try {
            // Aggiungi una cabina al centro con costruttore corretto
            Cabine cabine = new Cabine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 
                                     ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 1, true);
            ship.putComponent(7, 7, cabine);
            
            // Aggiungi un motore con costruttore corretto
            SingleEngine engine = new SingleEngine(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, 
                                                  ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 2);
            ship.putComponent(6, 7, engine);
            
            // Aggiungi un cannone con costruttore corretto
            SingleCannon cannon = new SingleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, 
                                                  ConnectionType.UNIVERSAL, ConnectionType.SMOOTH, 3);
            ship.putComponent(8, 7, cannon);
            
            // Aggiungi uno scudo con costruttore corretto
            Shield shield = new Shield(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 
                                     ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 4);
            ship.putComponent(7, 6, shield);
            
            // Aggiungi una batteria con costruttore corretto
            BatteryComponent battery = new BatteryComponent(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 
                                                           ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 5, 3);
            ship.putComponent(7, 8, battery);
            
        } catch (Exception e) {
            System.err.println("Errore nell'aggiungere componenti alla nave: " + e.getMessage());
        }
    }
    
    private void addBookedComponentsToShip(Ship ship) {
        try {
            // Aggiungi alcuni componenti prenotati con costruttori corretti
            DoubleCannon doubleCannon = new DoubleCannon(ConnectionType.FUNCTION, ConnectionType.UNIVERSAL, 
                                                        ConnectionType.UNIVERSAL, ConnectionType.SMOOTH, 6);
            ship.bookComponent(doubleCannon);
            
            DoubleEngine doubleEngine = new DoubleEngine(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 
                                                        ConnectionType.UNIVERSAL, ConnectionType.FUNCTION, 7);
            ship.bookComponent(doubleEngine);
            
        } catch (Exception e) {
            System.err.println("Errore nell'aggiungere componenti prenotati: " + e.getMessage());
        }
    }
    
    private void addTookComponentToShip(Ship ship) {
        try {
            // Simula un componente "preso" con costruttore corretto
            VitalSupport vitalSupport = new VitalSupport(ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 
                                                        ConnectionType.UNIVERSAL, ConnectionType.UNIVERSAL, 8, Color.GREEN);
            ship.takeComponent(vitalSupport);
            
        } catch (Exception e) {
            System.err.println("Errore nell'impostare il componente preso: " + e.getMessage());
        }
    }
    
    private void addCargoToShip(Ship ship) {
        try {
            // Aggiungi alcuni elementi al cargo
            List<Color> cargo = ship.getCargo();
            cargo.add(Color.RED);
            cargo.add(Color.GREEN);
            cargo.add(Color.BLUE);
            
        } catch (Exception e) {
            System.err.println("Errore nell'aggiungere elementi al cargo: " + e.getMessage());
        }
    }
    
    @Test
    public void testIndividualMethods() {
        System.out.println("\n=== TESTING INDIVIDUAL METHODS ===");
        
        Player mockPlayer = createMockPlayer();
        Ship mockShip = mockPlayer.getShip();
        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(mockShip);
        
        System.out.println("State Title: " + view.getStateTitle());
        System.out.println("\nInstructions: " + view.renderInstructions());
        System.out.println("\nAvailable Commands: " + view.renderAvailableCommands());
        
        System.out.println("\n--- Small Decks (4 decks) ---");
        System.out.println(view.renderSmallDecks(4));
        
        System.out.println("\n--- Took Component ---");
        System.out.println(view.renderTookComponent());
        
        System.out.println("\n--- Booked Components ---");
        System.out.println(view.renderBookedComponent());
    }
} 