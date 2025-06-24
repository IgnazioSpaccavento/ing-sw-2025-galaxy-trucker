package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ComponentDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

public class ShipBuildingState extends GameState {
    private static int instanceCounter = 0; // Contatore statico per tutte le istanze
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Stack<Component> allTheComponents;
    private final List<List<AdventureCard>> smallDecks;
    private final List<Component> uncoveredComponents;
    private final List<MutablePair<Player, Integer>> initialRanking;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private boolean secondTimerFinished = false;
    private boolean thirdTimerStarted = false;
    private boolean readyCalled = false;
    private boolean timeOut = false;
    private boolean book = false;
    private List<List<Point>> shipPart;
    private List<Boolean> removeMoment;

    // Nuovi campi per gestire i deck
    private final Map<Integer, String> deckOwners = new HashMap<>(); // deckIndex -> playerNickname
    private final Map<String, Integer> playerViewingDeck = new HashMap<>(); // playerNickname -> deckIndex
    private final Map<String, List<AdventureCard>> playerDeckView = new HashMap<>(); // playerNickname -> deck content

    // Gestione visualizzazione navi nemiche
    private final Map<String, String> playerViewingShip = new HashMap<>(); // playerNickname -> targetPlayerName

    // Campi per tracciare i tempi (solo per livello 2)
    private long firstTimerStartTime = 0;
    private long secondTimerStartTime = 0;
    private long thirdTimerStartTime = 0;
    private static final long TIMER_DURATION_SECONDS = 90; // 90 secondi per ogni timer

    // Mappa per tracciare i giocatori che devono scegliere una parte della nave (livello 2)
    private final Map<String, List<List<Point>>> playerShipParts = new HashMap<>();
    private final Map<String, Boolean> playerChooseShipPart = new HashMap<>();

    public ShipBuildingState(Game game) throws IOException, ParseException {
        super(game);

        this.allTheComponents = game.getAllComponents();
        this.smallDecks = game.getSmallDecks();

        uncoveredComponents = new ArrayList<>();
        initialRanking = new ArrayList<>(Collections.nCopies(game.getNumPlayers(), null));
        
        // Inizializza removeMoment come lista di boolean, uno per ogni giocatore
        removeMoment = new ArrayList<>(Collections.nCopies(game.getNumPlayers(), false));

        if (game.getLevel() == 2) {
            startTimers();
        }

        instanceCounter++;
    }

    private void startTimers() {
        firstTimerStartTime = System.currentTimeMillis();

        // Timer per aggiornare il DTO ogni secondo
        scheduler.scheduleAtFixedRate(() -> {
            if (game.getLevel() == 2) {
                game.forceSnapshotUpdate("timer", "periodic_update");
            }
        }, 1, 1, TimeUnit.SECONDS);
        
        scheduler.schedule(() -> {
            game.fireTuiMessage("First hourglass finished");
            game.fireTuiMessage("Second hourglass started");
            secondTimerStartTime = System.currentTimeMillis();

            scheduler.schedule(() -> {
                game.fireTuiMessage("Second hourglass finished");
                secondTimerFinished = true;
                tryStartThirdTimer();
            }, 90, TimeUnit.SECONDS);
        }, 90, TimeUnit.SECONDS);
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void tryStartThirdTimer() {
        if (readyCalled && secondTimerFinished && !thirdTimerStarted) {
            game.fireTuiMessage("Third hourglass started");
            thirdTimerStarted = true;
            thirdTimerStartTime = System.currentTimeMillis();

            scheduler.schedule(() -> {
                game.fireTuiMessage("Third hourglass finished : TIMEOUT");
                timeOut = true;
            }, 90, TimeUnit.SECONDS);
        }
    }

    public void setSecondTimerFinished(boolean bool) {
        this.secondTimerFinished = bool;
    }

    public boolean getThirdTimerFinished() {
        return thirdTimerStarted;
    }

    /**
     * Calcola il tempo rimanente per il primo timer (solo per livello 2)
     */
    public long getFirstTimerRemainingSeconds() {
        if (game.getLevel() != 2 || firstTimerStartTime == 0) {
            return 0;
        }
        
        long elapsedTime = (System.currentTimeMillis() - firstTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;
        long result = Math.max(0, remaining);


        return result;
    }

    /**
     * Calcola il tempo rimanente per il secondo timer (solo per livello 2)
     */
    public long getSecondTimerRemainingSeconds() {
        if (game.getLevel() != 2 || secondTimerStartTime == 0 || secondTimerFinished) {
            return 0;
        }
        
        long elapsedTime = (System.currentTimeMillis() - secondTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;
        long result = Math.max(0, remaining);

        return result;
    }

    /**
     * Calcola il tempo rimanente per il terzo timer (solo per livello 2)
     */
    public long getThirdTimerRemainingSeconds() {
        if (game.getLevel() != 2 || thirdTimerStartTime == 0 || !thirdTimerStarted) {
            return 0;
        }
        
        long elapsedTime = (System.currentTimeMillis() - thirdTimerStartTime) / 1000;
        long remaining = TIMER_DURATION_SECONDS - elapsedTime;
        long result = Math.max(0, remaining);

        return result;
    }

    /**
     * Ottiene il timer attualmente attivo (1, 2, o 3) o 0 se nessuno è attivo
     */
    public int getCurrentActiveTimer() {
        if (game.getLevel() != 2) {
            return 0;
        }
        
        int activeTimer = 0;
        
        if (thirdTimerStarted && !timeOut) {
            activeTimer = 3;
        } else if (secondTimerStartTime > 0 && !secondTimerFinished) {
            activeTimer = 2;
        } else if (firstTimerStartTime > 0 && secondTimerStartTime == 0) {
            activeTimer = 1;
        }
        
        return activeTimer;
    }

    public void manageShipError(Player player) {

        Ship ship = player.getShip();
        Component[][] matrix = ship.getShipMatrix();
        List<Point> toRemove = new ArrayList<>();

        // Collect all components to check
        for (int i = 0; i < matrix.length; i++) {
            for (int j = 0; j < matrix[i].length; j++) {
                Component component = matrix[i][j];
                if (component != null && !component.getClass().getSimpleName().equals("NotPlaceble") &&
                        !component.getClass().getSimpleName().equals("Cabine") &&
                        !component.getClass().getSimpleName().equals("Empty")) {
                    if (!isComponentProperlyConnected(ship, i, j)) {
                        toRemove.add(new Point(i, j));
                    }
                }
            }
        }

        if (!toRemove.isEmpty()) {
            // Per il livello 1: lancia un'eccezione per indicare che ci sono errori
            if (game.getLevel() == 1) {
                throw new IllegalArgumentException("Ship has connection errors that must be fixed!");
            }
            
            // Per il livello 2: rimuovi il primo componente problematico - loseComponent gestisce tutto
            Point firstProblematic = toRemove.get(0);

            List<List<Point>> problematicShipParts = ship.loseComponent(firstProblematic.x, firstProblematic.y);

            // Check if there are problematic parts
            if (problematicShipParts != null && problematicShipParts.size() > 1) {
                // Store the ship parts for this player
                playerShipParts.put(player.getNickname(), problematicShipParts);
                
                // Set the flag to indicate this player needs to choose a ship part
                playerChooseShipPart.put(player.getNickname(), true);

                // Notify the player about the ship division
                String message = String.format("Your ship has been divided into %d parts. Choose which one to keep!", 
                    problematicShipParts.size());
                game.fireTuiMessage(player.getNickname() + ": " + message);
                
                // Force immediate snapshot update
                game.forceSnapshotUpdate(player.getNickname(), "shipDivision");
                
            }
        }
        
    }

    /**
     * Controlla se un componente è correttamente connesso ai suoi vicini
     */
    private boolean isComponentProperlyConnected(Ship ship, int x, int y) {
        Component component = ship.getComponent(x, y);
        
        // Controlla connessione frontale (componente sopra)
        Component frontComponent = ship.getComponent(x - 1, y);
        if (frontComponent.getId() != -1 && frontComponent.getId() != -2) {
            if (!component.getFront().checkCompatibility(frontComponent.getBack())) {
                return false;
            }
        }
        
        // Controlla connessione destra
        Component rightComponent = ship.getComponent(x, y + 1);
        if (rightComponent.getId() != -1 && rightComponent.getId() != -2) {
            if (!component.getRight().checkCompatibility(rightComponent.getLeft())) {
                return false;
            }
        }
        
        // Controlla connessione posteriore (componente sotto)
        Component backComponent = ship.getComponent(x + 1, y);
        if (backComponent.getId() != -1 && backComponent.getId() != -2) {
            if (!component.getBack().checkCompatibility(backComponent.getFront())) {
                return false;
            }
        }
        
        // Controlla connessione sinistra
        Component leftComponent = ship.getComponent(x, y - 1);
        if (leftComponent.getId() != -1 && leftComponent.getId() != -2) {
            if (!component.getLeft().checkCompatibility(leftComponent.getRight())) {
                return false;
            }
        }
        
        return true;
    }

    public void correctRanking(int i) {
        if (i >= initialRanking.size() - 1) {
            return;
        }
        
        // Verifica che l'elemento successivo esista e non sia null
        if (i + 1 < initialRanking.size() && initialRanking.get(i + 1) != null) {
            Player player = initialRanking.get(i + 1).getKey();
            if (i == 0) {
                initialRanking.set(i, new MutablePair<>(player, 5));
            } else {
                initialRanking.set(i, new MutablePair<>(player, 4 - i));
            }
            initialRanking.set(i + 1, null);
            correctRanking(i + 1);
        }
    }

    @Override
    public String stateToString() {
        return "Ship Building";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            // Aggiorna il timestamp dello snapshot
            snapshot.setTimestamp(startTime);
            
            // Crea il DTO specifico per ShipBuildingState
            ShipBuildingStateSnapshot shipBuildingSnapshot = new ShipBuildingStateSnapshot();
            
            // Popola i componenti rimanenti nel deck
            if (allTheComponents != null) {
                shipBuildingSnapshot.setComponentsCount(allTheComponents.size());
                snapshot.setComponentsCount(allTheComponents.size());
            }
            
            // Popola gli uncovered components
            if (uncoveredComponents != null) {
                List<ComponentData> uncoveredData = new ArrayList<>();
                for (org.example.Components.Component component : uncoveredComponents) {
                    if (component != null) {
                        ComponentData componentData =
                            ComponentDataFactory.createComponentData(component);
                        if (componentData != null) {
                            uncoveredData.add(componentData);
                        }
                    }
                }
                shipBuildingSnapshot.setUncoveredComponents(uncoveredData);
                
                // Aggiorna anche il campo legacy per compatibilità
                snapshot.setUncoveredComponents(uncoveredData);
                
            }
            
            // Popola il ranking iniziale (chi è pronto)
            if (initialRanking != null) {
                List<Integer> rankingData = new ArrayList<>();
                List<String> playerNamesInRanking = new ArrayList<>();
                
                // Creiamo una mappa per associare ogni giocatore ready alla sua posizione
                Map<String, Integer> readyPlayersWithPositions = new HashMap<>();
                
                // Conta i giocatori pronti filtrando i null
                int readyCount = 0;
                for (MutablePair<Player, Integer> playerPosition : initialRanking) {
                    if (playerPosition != null) {
                        String playerNickname = playerPosition.getKey().getNickname();
                        Integer position = playerPosition.getValue();
                        
                        rankingData.add(position);
                        playerNamesInRanking.add(playerNickname);
                        readyPlayersWithPositions.put(playerNickname, position);
                        readyCount++;
                    }
                }
                
                System.out.println("Ready players count: " + readyCount);
                System.out.println("Ready players mapping: " + readyPlayersWithPositions);
                
                shipBuildingSnapshot.setInitialRanking(rankingData);
                shipBuildingSnapshot.setReadyPlayersCount(readyCount);
                shipBuildingSnapshot.setReadyPlayersPositions(readyPlayersWithPositions);
            }
            
            // Popola le informazioni sui timer
            shipBuildingSnapshot.setSecondTimerFinished(secondTimerFinished);
            shipBuildingSnapshot.setThirdTimerStarted(thirdTimerStarted);
            shipBuildingSnapshot.setTimeOut(timeOut);
            shipBuildingSnapshot.setLevel(game.getLevel());
            
            // Popola le informazioni sui timer rimanenti (solo per livello 2)
            if (game.getLevel() == 2) {
                int activeTimer = getCurrentActiveTimer();
                long firstRemaining = getFirstTimerRemainingSeconds();
                long secondRemaining = getSecondTimerRemainingSeconds();
                long thirdRemaining = getThirdTimerRemainingSeconds();

                shipBuildingSnapshot.setCurrentActiveTimer(activeTimer);
                shipBuildingSnapshot.setFirstTimerRemainingSeconds(firstRemaining);
                shipBuildingSnapshot.setSecondTimerRemainingSeconds(secondRemaining);
                shipBuildingSnapshot.setThirdTimerRemainingSeconds(thirdRemaining);
                
            }
            
            // Popola le informazioni sui small decks
            if (smallDecks != null) {
                List<Integer> decksCount = new ArrayList<>();
                for (List<org.example.AdventureCard.AdventureCard> deck : smallDecks) {
                    decksCount.add(deck != null ? deck.size() : 0);
                }
                shipBuildingSnapshot.setSmallDecksCount(decksCount);
            }
            
            // Popola le informazioni sui deck visualizzati dai giocatori
            Map<Integer, String> deckOwnersSnapshot = new HashMap<>(deckOwners);
            Map<String, Integer> playerViewingDeckSnapshot = new HashMap<>(playerViewingDeck);
            Map<String, List<AdventureCardData>> playerDeckViewSnapshot = new HashMap<>();
            
            // Conversione per playerDeckView usando i DTO
            for (Map.Entry<String, List<AdventureCard>> entry : playerDeckView.entrySet()) {

                try {
                    List<AdventureCardData> cardDataList = AdventureCardDataFactory.createAdventureCardDataList(entry.getValue());
                    playerDeckViewSnapshot.put(entry.getKey(), cardDataList);
                } catch (Exception e) {
                    e.printStackTrace();
                    // In caso di errore, inserisci una lista vuota
                    playerDeckViewSnapshot.put(entry.getKey(), new ArrayList<>());
                }
            }
            
            shipBuildingSnapshot.setDeckOwners(deckOwnersSnapshot);
            shipBuildingSnapshot.setPlayerViewingDeck(playerViewingDeckSnapshot);
            shipBuildingSnapshot.setPlayerDeckView(playerDeckViewSnapshot);
            
            // Popola le informazioni sulla visualizzazione delle navi nemiche
            Map<String, String> playerViewingShipSnapshot = new HashMap<>(playerViewingShip);
            shipBuildingSnapshot.setPlayerViewingShip(playerViewingShipSnapshot);
            
            // Popola le informazioni sulla modalità rimozione componenti per ogni giocatore
            Map<String, Boolean> playerRemoveMomentSnapshot = new HashMap<>();
            List<Player> connectedPlayers = game.getConnectedPlayersList();
            for (int i = 0; i < connectedPlayers.size() && i < removeMoment.size(); i++) {
                String playerNickname = connectedPlayers.get(i).getNickname();
                boolean isInRemoveMoment = removeMoment.get(i);
                playerRemoveMomentSnapshot.put(playerNickname, isInRemoveMoment);
            }
            shipBuildingSnapshot.setPlayerRemoveMoment(playerRemoveMomentSnapshot);
            
            // Popola le informazioni sulla modalità scelta parti della nave per ogni giocatore (livello 2)
            Map<String, Boolean> playerChooseShipPartSnapshot = new HashMap<>(playerChooseShipPart);
            shipBuildingSnapshot.setPlayerChooseShipPart(playerChooseShipPartSnapshot);
            
            // Popola le parti della nave per ogni giocatore (livello 2)
            Map<String, List<List<List<Integer>>>> playerShipPartsSnapshot = new HashMap<>();
            for (Map.Entry<String, List<List<Point>>> entry : playerShipParts.entrySet()) {
                String nickname = entry.getKey();
                List<List<Point>> parts = entry.getValue();

                List<List<List<Integer>>> convertedParts = new ArrayList<>();
                for (List<Point> part : parts) {
                    List<List<Integer>> convertedPart = new ArrayList<>();
                    for (Point point : part) {
                        List<Integer> coordinates = new ArrayList<>();
                        coordinates.add(point.x);
                        coordinates.add(point.y);
                        convertedPart.add(coordinates);
                    }
                    convertedParts.add(convertedPart);
                }
                playerShipPartsSnapshot.put(nickname, convertedParts);
            }
            shipBuildingSnapshot.setPlayerShipParts(playerShipPartsSnapshot);
            
            // Aggiunge il snapshot specifico al snapshot generale
            snapshot.setShipBuildingStateSnapshot(shipBuildingSnapshot);
            
            long endTime = System.currentTimeMillis();

        } catch (Exception e) {
            System.err.println("Errore nel popolare ShipBuildingStateSnapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @Override
    public void finishShip(Player player, int position) {
        if (game.getLevel() == 1) {
            throw new IllegalStateException("Wrong State: finishShip not available in Ship Building in level 1");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (position < 1 || position > game.getNumPlayers()) {
            throw new IllegalArgumentException("Position invalid");
        }

        if (initialRanking.get(position - 1) != null) {
            throw new IllegalArgumentException("Position already taken");
        }

        switch (position) {
            case 1 -> initialRanking.set(0, new MutablePair<>(player, 7));
            case 2 -> initialRanking.set(1, new MutablePair<>(player, 4));
            default -> initialRanking.set(position - 1, new MutablePair<>(player, 5 - position));
        }

        readyCalled = true;
        tryStartThirdTimer();

        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "finishShip");

        if (!initialRanking.contains(null)) {
            finishState();
        }

        support.firePropertyChange("playerReady", null, player);
    }

    public void finishState() {
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null) {
                manageShipError(pair.getKey());
            }
        }
        
        // Controlla se ci sono giocatori che devono ancora scegliere parti della nave
        boolean hasPlayersChoosingShipParts = false;
        for (Boolean choosingShipPart : playerChooseShipPart.values()) {
            if (choosingShipPart != null && choosingShipPart) {
                hasPlayersChoosingShipParts = true;
                break;
            }
        }
        
        if (hasPlayersChoosingShipParts) {
            // Non passare al prossimo stato se ci sono giocatori che devono scegliere parti
            return;
        }
        
        // Filtra gli elementi null prima di passare il ranking al game
        List<MutablePair<Player, Integer>> filteredRanking = new ArrayList<>();
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null) {
                filteredRanking.add(pair);
            }
        }
        
        game.setRanking(filteredRanking);
        try {
            game.setNewGameState(new PopulateShipState(game));
        } catch (Exception e) {
            game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());
        }
    }

    @Override
    public void ready(Player player) {
        if (game.getLevel() == 2) {
            throw new IllegalStateException("Wrong State: ready not available in Ship Building in level 2");
        }
        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        for (int i = 0; i < initialRanking.size(); i++) {
            if (initialRanking.get(i) == null) {
                if (i == 0) {
                    initialRanking.set(i, new MutablePair<>(player, 5));
                } else {
                    initialRanking.set(i, new MutablePair<>(player, 4 - i));
                }
                break;
            }
        }

        setPlayerRemoveMoment(player, false);

        game.notifyAllViews("playerAction", player.getNickname(), "ready", "Player is ready");
        game.notifyAllViews("shipUpdated", player.getNickname());
        
        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "ready");

        if (!initialRanking.contains(null)) {
            // Controlla tutti i giocatori per errori contemporaneamente
            List<Player> playersWithErrors = new ArrayList<>();
            List<Integer> positionsToRemove = new ArrayList<>();
            
            // Prima fase: identifica tutti i giocatori con errori
            for (int i = 0; i < initialRanking.size(); i++) {
                if (initialRanking.get(i) != null) {
                    try {
                        manageShipError(initialRanking.get(i).getKey());
                    } catch (IllegalArgumentException _) {
                        Player playerWithError = initialRanking.get(i).getKey();
                        playersWithErrors.add(playerWithError);
                        positionsToRemove.add(i);
                    }
                }
            }
            
            if (!playersWithErrors.isEmpty()) {
                // PRIMA: Imposta tutti i giocatori con errori in modalità rimozione
                for (Player playerWithError : playersWithErrors) {
                    setPlayerRemoveMoment(playerWithError, true);
                    game.fireTuiMessage("═══════════════════════════════════════════════════════════");
                    game.fireTuiMessage("🚨 " + playerWithError.getNickname() + " - SHIP CONSTRUCTION ERROR!");
                    game.fireTuiMessage("💡 Your ship has connection errors that must be fixed.");
                    game.fireTuiMessage("🔧 You are now in REMOVAL MODE.");
                    game.fireTuiMessage("   Use 'remove component <row> <col>' to fix the errors.");
                    game.fireTuiMessage("   Check your ship carefully and remove wrong components.");
                    game.fireTuiMessage("═══════════════════════════════════════════════════════════");
                }
                
                // POI: Rimuovi le posizioni in ordine inverso per non alterare gli indici
                for (int i = positionsToRemove.size() - 1; i >= 0; i--) {
                    int position = positionsToRemove.get(i);
                    initialRanking.set(position, null);
                }
                
                // Correggi il ranking dopo tutte le rimozioni
                for (int i = 0; i < initialRanking.size(); i++) {
                    correctRanking(i);
                }
                
                // Forza l'aggiornamento immediato degli snapshot per tutti i giocatori interessati
                for (Player playerWithError : playersWithErrors) {
                    game.forceSnapshotUpdate(playerWithError.getNickname(), "shipError");
                }
            }

            // Se tutti i giocatori rimanenti sono senza errori, procedi allo stato successivo
            if (!initialRanking.contains(null)) {
                try {
                    game.setRanking(initialRanking);
                    game.setNewGameState(new DrawCardState(game));
                } catch (Exception e) {
                    game.fireTuiMessage("Error transitioning to next state: " + e.getMessage());
                }
            }
        }
        support.firePropertyChange("playerReady", null, player);
    }

    @Override
    public void takeComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "takeComponent", () -> {
            Ship ship = player.getShip();

            if (allTheComponents.isEmpty()) {
                throw new NullPointerException("No components remained!");
            }

            if (ship.getTookComponent() != null) {
                throw new IllegalStateException("You've already taken a component! |^ _ ^|");
            }

            Component component = allTheComponents.pop();
            component.discoverComponent();
            ship.takeComponent(component);
        });
        
        // Forza l'aggiornamento immediato degli snapshot
        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "takeComponent");
        support.firePropertyChange("componentTaken", null, player);
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (x >= 10 || x <= 4 || y >= 11 || y <= 3)
            throw new NullPointerException("That's not even an existing point in the Universe!");

        game.processPlayerAction(player.getNickname(), "putComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();
            if (tookComponent == null)
                throw new NullPointerException("You haven't taken any component!");

            if (!checkPutable(player, x, y)) {
                throw new IllegalArgumentException("Cannot place component at this position!");
            }

            ship.putComponent(x, y, ship.leaveComponent());
            book = false;
            game.fireTuiMessage("Component placed successfully at (" + x + "," + y + ")");
        });

        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "putComponent");
        support.firePropertyChange("componentPlaced", null, new int[]{x, y});
    }

    @Override
    public void bookComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "bookComponent", () -> {
            Ship ship = player.getShip();
            if (ship.getBookableComponent() <= 0) {
                throw new IllegalCallerException("You have already booked 2 components!");
            }

            Component component = ship.getTookComponent();
            if (component == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            ship.bookComponent(ship.leaveComponent());
            game.fireTuiMessage("Component booked successfully (ID: " + component.getId() + ")");
            book = false;
        });

        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "bookComponent");
        support.firePropertyChange("componentBooked", null, player);
    }

    @Override
    public void leaveComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        if (book) {
            throw new IllegalStateException("You cant leave a booked component!");
        }

        game.processPlayerAction(player.getNickname(), "leaveComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();

            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            uncoveredComponents.add(ship.leaveComponent());
            game.fireTuiMessage("Component left successfully (ID: " + tookComponent.getId() + ")");
        });

        // Forza l'aggiornamento immediato degli snapshot
        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "leaveComponent");
        support.firePropertyChange("componentLeft", null, player);
    }

    @Override
    public void throwComponent(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "throwComponent", () -> {
            Ship ship = player.getShip();
            Component tookComponent = ship.getTookComponent();

            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            if (!book) {
                throw new IllegalStateException("You cant throw a component that is not booked!");
            }

            ship.addLostComponent(ship.leaveComponent());
            game.fireTuiMessage("Component throw successfully (ID: " + tookComponent.getId() + ")");
        });

        // Forza l'aggiornamento immediato degli snapshot
        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "throwComponent");
        support.firePropertyChange("componentThrow", null, player);
    }

    @Override
    public void shiftClockWise90(Player player) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        game.processPlayerAction(player.getNickname(), "shiftComponent", () -> {
            Component tookComponent = player.getShip().getTookComponent();
            if (tookComponent == null) {
                throw new NullPointerException("You haven't taken any component!");
            }

            tookComponent.shiftClockWise90();
            game.fireTuiMessage("Component rotated 90° (ID: " + tookComponent.getId() + ")");
        });

        // Forza l'aggiornamento immediato degli snapshot
        game.notifyComponentsUpdated();
        game.forceSnapshotUpdate(player.getNickname(), "shiftComponent");
        support.firePropertyChange("componentRotated", null, player);
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        String playerNickname = player.getNickname();
        

        if (!playerChooseShipPart.getOrDefault(playerNickname, false)) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }
        
        List<List<Point>> shipParts = playerShipParts.get(playerNickname);
        
        if (shipParts == null || choice < 0 || choice >= shipParts.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        
        List<Point> chosenPart = shipParts.get(choice);

        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(chosenPart);
            
            playerChooseShipPart.put(playerNickname, false);
            playerShipParts.remove(playerNickname);
            
            game.fireTuiMessage("Part of the ship choose successfully!");
            
            // Se il livello è 2, continua con finishState per verificare se tutti hanno finito
            if (game.getLevel() == 2) {
                
                // Controlla se ci sono ancora giocatori che devono scegliere parti
                boolean anyPlayerChoosingPart = playerChooseShipPart.values().stream().anyMatch(Boolean::booleanValue);

                if (!anyPlayerChoosingPart) {
                    finishState();
                }
            }
        });
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        if (timeOut)
            throw new IllegalStateException("Time out!");
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        // Controlla se il giocatore sta già visualizzando un deck
        if (playerViewingDeck.containsKey(player.getNickname())) {
            throw new IllegalStateException("You are already viewing a deck! Use 'leave deck' first.");
        }

        if (deckIndex == 0)
            throw new IllegalArgumentException("This is a secret yet!");
        if (deckIndex > 3 || deckIndex < 0)
            throw new IllegalArgumentException("Not valid index of deck!");

        // Controlla se il deck è già occupato da un altro giocatore
        if (deckOwners.containsKey(deckIndex)) {
            String ownerNickname = deckOwners.get(deckIndex);
            throw new IllegalStateException("Deck " + deckIndex + " is currently being viewed by " + ownerNickname);
        }

        // Assegna il deck al giocatore
        deckOwners.put(deckIndex, player.getNickname());
        playerViewingDeck.put(player.getNickname(), deckIndex);
        
        // Crea una copia del deck per il giocatore
        List<AdventureCard> deckCopy = new ArrayList<>(smallDecks.get(deckIndex));
        playerDeckView.put(player.getNickname(), deckCopy);

        game.notifyAllViews("playerAction", player.getNickname(), "pickDeck", "Deck " + deckIndex + " picked and is now being viewed");
        
        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "pickDeck");

        support.firePropertyChange("deckPicked", null, deckIndex);
        return deckCopy;
    }

    @Override
    public void removeComponent(Player player, int x, int y) {
        if (game.getLevel() == 2) {
            throw new IllegalStateException("Wrong State: finishShip not available in Ship Building in level 2");
        }

        if (!isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You can't remove a component now");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        Ship ship = player.getShip();

        if (x >= 10 || x <= 4 || y >= 11 || y <= 3)
            throw new NullPointerException("That's not even an existing point in the Universe!");

        if (ship.getComponent(x, y).getId() == -1 || ship.getComponent(x, y).getId() == -2) {
            throw new IllegalArgumentException("You have not taken a right component");
        }

        game.processPlayerAction(player.getNickname(), "removeComponent", () -> {
            ship.removeComponent(x, y);
        });

        // Dopo aver rimosso il componente, esci dal remove moment
        setPlayerRemoveMoment(player, false);

        game.fireTuiMessage("═══════════════════════════════════════════════════════════");
        game.fireTuiMessage("✅ " + player.getNickname() + " - Component successfully removed!");
        game.fireTuiMessage("🚀 You are no longer in removal mode.");
        game.fireTuiMessage("🔧 You can now continue building your ship normally.");
        game.fireTuiMessage("   • Use 'take component' to get new components");
        game.fireTuiMessage("   • Use 'put component <row> <col>' to place them");
        game.fireTuiMessage("   • Use 'ready' when your ship is complete");
        game.fireTuiMessage("═══════════════════════════════════════════════════════════");

        // Forza l'aggiornamento immediato degli snapshot
        game.notifyComponentsUpdated();
        game.notifyAllViews("shipUpdated", player.getNickname());
        game.forceSnapshotUpdate(player.getNickname(), "removeComponent");
        support.firePropertyChange("componentRemoved", null, player);
    }

    /**
     * Metodo per lasciare la visualizzazione del deck corrente
     */
    @Override
    public void leaveDeck(Player player) {
        if (player == null) {
            System.err.println("Player is null in leaveDeck");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        String playerNickname = player.getNickname();

        // Verifica se il giocatore sta effettivamente visualizzando un deck
        if (!playerViewingDeck.containsKey(playerNickname)) {
            System.out.println("You are not currently viewing any deck.");
            return;
        }

        // Ottieni l'indice del deck che il giocatore stava visualizzando
        int deckIndex = playerViewingDeck.get(playerNickname);

        // Rimuovi il giocatore dalla visualizzazione del deck
        playerViewingDeck.remove(playerNickname);
        playerDeckView.remove(playerNickname);

        // Libera il deck
        deckOwners.remove(deckIndex);

        System.out.println("You have left the deck view.");

        // Notifica il cambiamento dello stato per aggiornare l'interfaccia
        support.firePropertyChange("deckViewChanged", null, playerNickname);
    }

    @Override
    public void viewShip(Player player, String targetPlayerName) {
        if (player == null) {
            System.err.println("Player is null in viewShip");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        if (targetPlayerName == null || targetPlayerName.trim().isEmpty()) {
            System.out.println("Please specify a valid player name.");
            return;
        }

        String playerNickname = player.getNickname();

        // Verifica che il giocatore target esista
        Player targetPlayer = null;
        for (Player p : game.getConnectedPlayersList()) {
            if (p.getNickname().equals(targetPlayerName)) {
                targetPlayer = p;
                break;
            }
        }

        if (targetPlayer == null) {
            System.out.println("Player '" + targetPlayerName + "' not found.");
            return;
        }

        // Non permettere di visualizzare la propria nave
        if (targetPlayer.getNickname().equals(playerNickname)) {
            System.out.println("You cannot view your own ship. Use the normal interface.");
            return;
        }

        // Imposta la visualizzazione della nave nemica
        playerViewingShip.put(playerNickname, targetPlayerName);

        System.out.println("Now viewing " + targetPlayerName + "'s ship. Use 'hide enemy ship' to return to normal view.");

        // Notifica il cambiamento dello stato per aggiornare l'interfaccia
        support.firePropertyChange("shipViewChanged", null, playerNickname);
    }

    @Override
    public void hideEnemyShip(Player player) {
        if (player == null) {
            System.err.println("Player is null in hideEnemyShip");
            return;
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        String playerNickname = player.getNickname();

        // Verifica se il giocatore sta effettivamente visualizzando una nave nemica
        if (!playerViewingShip.containsKey(playerNickname)) {
            System.out.println("You are not currently viewing any enemy ship.");
            return;
        }

        // Rimuovi la visualizzazione della nave nemica
        playerViewingShip.remove(playerNickname);

        System.out.println("Returned to normal view.");

        // Notifica il cambiamento dello stato per aggiornare l'interfaccia
        support.firePropertyChange("shipViewChanged", null, playerNickname);
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        for (MutablePair<Player, Integer> pair : initialRanking) {
            if (pair != null && pair.getKey().equals(player)) {
                throw new IllegalArgumentException(pair.getKey().getNickname() + "you're already ready!");
            }
        }

        Ship ship = player.getShip();
        if (ship.getBookableComponent() == 2)
            throw new NullPointerException("You haven't booked any component yet!");
        if (index < 0 || index > 1)
            throw new IndexOutOfBoundsException("Choose 0 or 1");
        if (ship.getBookedComponent(index) == null)
            throw new NullPointerException("Wrong index");

        Component bookedComponent = ship.getBookedComponent(index);
        ship.useBookedComponent(bookedComponent);
        ship.takeComponent(bookedComponent);
        book = true;

        game.notifyAllViews("playerAction", player.getNickname(), "takeBookedComponent", "Booked component taken (Index: " + index + ", ID: " + bookedComponent.getId() + ")");
        game.notifyAllViews("shipUpdated", player.getNickname());

        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "takeBookedComponent");
        
        support.firePropertyChange("bookedComponentTaken", null, index);
    }

    public boolean checkPutable(Player player, int x, int y) {
        Ship ship = player.getShip();
        int frontId = ship.getComponent(x - 1, y).getId();
        int rightId = ship.getComponent(x, y + 1).getId();
        int backId = ship.getComponent(x + 1, y).getId();
        int leftId = ship.getComponent(x, y - 1).getId();

        boolean nearComponent = ship.getComponent(x, y).getId() == -2 &&
                ((frontId != -1 && frontId != -2) ||
                        (rightId != -1 && rightId != -2) ||
                        (backId != -1 && backId != -2) ||
                        (leftId != -1 && leftId != -2));

        return nearComponent && isTookComponentConnectedToAdjacent(player, x, y);
    }

    public boolean checkCompatibility(Player player, int x, int y) {
        Ship ship = player.getShip();
        Component temp = ship.getComponent(x, y);
        if (temp == null) return false;

        ConnectionType front = temp.getFront();
        ConnectionType right = temp.getRight();
        ConnectionType back = temp.getBack();
        ConnectionType left = temp.getLeft();

        Component frontComponent = ship.getComponent(x - 1, y);
        Component rightComponent = ship.getComponent(x, y + 1);
        Component backComponent = ship.getComponent(x + 1, y);
        Component leftComponent = ship.getComponent(x, y - 1);

        int frontId = frontComponent.getId();
        int rightId = rightComponent.getId();
        int backId = backComponent.getId();
        int leftId = leftComponent.getId();

        ConnectionType frontComponentConnection = frontComponent.getBack();
        ConnectionType rightComponentConnection = rightComponent.getLeft();
        ConnectionType backComponentConnection = backComponent.getFront();
        ConnectionType leftComponentConnection = leftComponent.getRight();

        System.out.println(left);
        System.out.println(leftComponentConnection);

        boolean frontCheck = (frontId == -1 || frontId == -2) || front.checkCompatibility(frontComponentConnection);
        boolean rightCheck = (rightId == -1 || rightId == -2) || right.checkCompatibility(rightComponentConnection);
        boolean backCheck = (backId == -1 || backId == -2) || back.checkCompatibility(backComponentConnection);
        boolean leftCheck = (leftId == -1 || leftId == -2) || left.checkCompatibility(leftComponentConnection);

        return frontCheck && rightCheck && backCheck && leftCheck;
    }

    /**
     * Verifica se il componente che il giocatore ha in mano sarebbe correttamente collegato 
     * ad almeno un altro componente adiacente se fosse posizionato nella posizione specificata
     */
    public boolean isTookComponentConnectedToAdjacent(Player player, int x, int y) {
        Ship ship = player.getShip();
        Component tookComponent = ship.getTookComponent();
        
        if (tookComponent == null) {
            return false;
        }

        // Verifica se la posizione è valida
        if (ship.getComponent(x, y).getId() != -2) {
            return false; // La posizione deve essere Empty per poter piazzare un componente
        }

        ConnectionType front = tookComponent.getFront();
        ConnectionType right = tookComponent.getRight();
        ConnectionType back = tookComponent.getBack();
        ConnectionType left = tookComponent.getLeft();

        Component frontComponent = ship.getComponent(x - 1, y);
        Component rightComponent = ship.getComponent(x, y + 1);
        Component backComponent = ship.getComponent(x + 1, y);
        Component leftComponent = ship.getComponent(x, y - 1);

        int frontId = frontComponent.getId();
        int rightId = rightComponent.getId();
        int backId = backComponent.getId();
        int leftId = leftComponent.getId();

        boolean hasValidConnection = false;

        // Controlla connessione frontale
        if (frontId != -1 && frontId != -2) {
            ConnectionType frontComponentConnection = frontComponent.getBack();
            if (front.checkCompatibility(frontComponentConnection)) {
                hasValidConnection = true;
            }
        }

        // Controlla connessione destra
        if (rightId != -1 && rightId != -2) {
            ConnectionType rightComponentConnection = rightComponent.getLeft();
            if (right.checkCompatibility(rightComponentConnection)) {
                hasValidConnection = true;
            }
        }

        // Controlla connessione posteriore
        if (backId != -1 && backId != -2) {
            ConnectionType backComponentConnection = backComponent.getFront();
            if (back.checkCompatibility(backComponentConnection)) {
                hasValidConnection = true;
            }
        }

        // Controlla connessione sinistra
        if (leftId != -1 && leftId != -2) {
            ConnectionType leftComponentConnection = leftComponent.getRight();
            if (left.checkCompatibility(leftComponentConnection)) {
                hasValidConnection = true;
            }
        }

        return hasValidConnection;
    }

    public boolean inFrontOfCannonEngine(Player player, int x, int y) {
        Ship ship = player.getShip();

        ConnectionType frontComponentConnection = ship.getComponent(x - 1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y + 1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x + 1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y - 1).getRight();

        return frontComponentConnection == FUNCTION ||
                rightComponentConnection == FUNCTION ||
                backComponentConnection == FUNCTION ||
                leftComponentConnection == FUNCTION;
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        if (timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if (playerChooseShipPart.getOrDefault(player.getNickname(), false)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (isPlayerInRemoveMoment(player)) {
            throw new IllegalStateException("You have to remove components now!");
        }

        if (uncoveredComponents.isEmpty()) {
            throw new IllegalArgumentException("No uncovered components available!");
        }

        if (index < 0 || index >= uncoveredComponents.size()) {
            throw new IndexOutOfBoundsException("Invalid component index: " + index);
        }

        Ship ship = player.getShip();
        if (ship.getTookComponent() != null) {
            throw new IllegalStateException("You already have a component! Leave it first.");
        }

        Component component = uncoveredComponents.remove(index);
        ship.takeComponent(component);

        game.notifyAllViews("playerAction",
                player.getNickname(),
                "takeUncoveredComponent",
                "Uncovered component taken (Index: " + index + ", ID: " + component.getId() + ")");
        game.notifyAllViews("componentsUpdated");
        game.notifyAllViews("shipUpdated", player.getNickname());

        // Forza l'aggiornamento immediato degli snapshot
        game.forceSnapshotUpdate(player.getNickname(), "takeUncoveredComponent");

        return "Component taken successfully!";
    }

    public List<Component> getUncoveredComponents() {
        return new ArrayList<>(uncoveredComponents);
    }

    public Stack<Component> getAllComponents() {
        return allTheComponents;
    }

    public List<MutablePair<Player, Integer>> getInitialRanking() {
        return new ArrayList<>(initialRanking);
    }

    public boolean isTimeOut() {
        return timeOut;
    }

    public void cleanup() {
        if (!scheduler.isShutdown()) {
            scheduler.shutdown();
            try {
                if (!scheduler.awaitTermination(1, TimeUnit.SECONDS)) {
                    scheduler.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduler.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State: chooseCabine not available in Ship Building");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State: activate not available in Ship Building");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State: addAstronaut not available in Ship Building");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State: addCargo not available in Ship Building");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State: pass not available in Ship Building");
    }

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong State: removeAstronaut not available in Ship Building");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State: removeBattery not available in Ship Building");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State: removeCargo not available in Ship Building");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State: chooseDoubleEngine not available in Ship Building");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State: choosePlanet not available in Ship Building");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
        throw new IllegalStateException("Wrong State: chooseToAttack not available in Ship Building");
    }

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State: drawCard not available in Ship Building");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {
        throw new IllegalStateException("Wrong State: declareDoubleCannon not available in Ship Building");
    }

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent) {
        throw new IllegalStateException("Wrong State: deselectDoubleEngine not available in Ship Building");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State: throwDices not available in Ship Building");
    }

    /**
     * Ottiene l'indice del giocatore nella lista dei giocatori connessi
     */
    private int getPlayerIndex(Player player) {
        List<Player> connectedPlayers = game.getConnectedPlayersList();
        for (int i = 0; i < connectedPlayers.size(); i++) {
            if (connectedPlayers.get(i).getNickname().equals(player.getNickname())) {
                return i;
            }
        }
        throw new IllegalArgumentException("Player not found: " + player.getNickname());
    }

    /**
     * Controlla se il giocatore specifico è in modalità rimozione componenti
     */
    private boolean isPlayerInRemoveMoment(Player player) {
        int playerIndex = getPlayerIndex(player);
        return removeMoment.get(playerIndex);
    }

    /**
     * Imposta la modalità rimozione componenti per un giocatore specifico
     */
    private void setPlayerRemoveMoment(Player player, boolean value) {
        int playerIndex = getPlayerIndex(player);
        removeMoment.set(playerIndex, value);
    }
}