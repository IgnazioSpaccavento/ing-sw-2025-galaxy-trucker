package org.example;

import java.awt.Color;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Stack;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.GameStartHelpers.SetGame;
import org.example.Network.Client.VirtualView;
import org.example.States.NoActionState;
import org.example.States.ShipBuildingState;
import org.json.simple.parser.ParseException;

public class Game {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDecks;
    private Stack<Component> availableComponent;
    private final Stack<Color> colors;
    private final List<Player> connectedPlayers;
    private final List<MutablePair<Player, Integer>> disconnectedPlayers;
    private int level;
    private GameState currState;
    private int numPlayers;
    private final List<Player> eliminatedPlayers = new ArrayList<>();
    private boolean gameInitialized = false;
    private boolean isInitializing = false;

    private final List<VirtualView> connectedViews = new ArrayList<>();

    public List<Player> getPlayers() {
        return this.connectedPlayers;
    }

    public enum EventType {
        GAME_STATE_CHANGED("stateChanged"),
        PLAYER_ACTION("playerAction"),
        SHIP_UPDATED("shipUpdated"),
        COMPONENTS_UPDATED("componentsUpdated"),
        PLAYER_ELIMINATED("playerEliminated"),
        GAME_STARTED("gameStarted"),
        GAME_ENDED("gameEnded"),
        TUI_MESSAGE("tuiMessage");

        private final String eventName;

        EventType(String eventName) {
            this.eventName = eventName;
        }

        public String getEventName() {
            return eventName;
        }
    }

    public Game(){
        ranking = new ArrayList<>();
        deck = new Stack<>();
        availableComponent = new Stack<>();
        smallDecks = new ArrayList<>();
        level = 0;
        colors = new Stack<>();
        colors.push(green);
        colors.push(blue);
        colors.push(yellow);
        colors.push(red);
        connectedPlayers = new ArrayList<>();
        disconnectedPlayers = new ArrayList<>();
        numPlayers = 4;
    }

    public void addConnectedView(VirtualView view) {
        if (!connectedViews.contains(view)) {
            connectedViews.add(view);
            System.out.println("View registered for updates. Total views: " + connectedViews.size());
        }
    }

    public void removeConnectedView(VirtualView view) {
        connectedViews.remove(view);
        System.out.println("View unregistered from updates. Total views: " + connectedViews.size());
    }

    public void notifyAllViews(String eventType, String... params) {
        List<VirtualView> toRemove = new ArrayList<>();

        System.out.println("Notifying " + connectedViews.size() +
                " views of event: " + eventType + " with params: " + Arrays.toString(params));

        for (VirtualView view : connectedViews) {
            try {
                switch (eventType) {
                    case "stateChanged":
                        view.onGameStateChanged(params[0]);
                        break;
                    case "playerAction":
                        view.onPlayerAction(params[0], params[1],
                                params.length > 2 ? params[2] : "");
                        break;
                    case "shipUpdated":
                        view.onShipUpdated(params[0]);
                        break;
                    case "componentsUpdated":
                        view.onComponentsUpdated();
                        break;
                    case "refresh":
                        view.refreshView();
                        break;
                    default:
                        System.out.println("Unknown event type: " + eventType);
                }
            } catch (RemoteException e) {
                System.err.println("Client disconnected during notification: " + e.getMessage());
                toRemove.add(view);
            } catch (Exception e) {
                System.err.println("Error notifying view: " + e.getMessage());
                e.printStackTrace();
            }
        }

        // Rimuovi client disconnessi
        if (!toRemove.isEmpty()) {
            connectedViews.removeAll(toRemove);
            System.out.println("Removed " + toRemove.size() + " disconnected clients");
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener pcl) {
        support.addPropertyChangeListener(pcl);
    }

    public void removePropertyChangeListener(PropertyChangeListener pcl) {
        support.removePropertyChangeListener(pcl);
    }

    public void fireTuiMessage(String message) {
        System.out.println("TUI Message: " + message);
        fireEvent(EventType.TUI_MESSAGE, message);
    }

    public void start() throws IOException, ParseException {
        if(connectedPlayers.size() < 2)
            throw new IllegalStateException("You are alone!");

        if (!gameInitialized) {
            setUpGame();
            gameInitialized = true;
            notifyPlayerAction("SYSTEM", "gameInitialized", "Game components and decks initialized");
        }

        this.setNewGameState(new ShipBuildingState(this));
    }

    public void setNewGameState(GameState newState){
        GameState oldState = this.currState;
        this.currState = newState;

        if (oldState == null || !oldState.stateToString().equals(newState.stateToString())) {
            System.out.println("Game state changed from " +
                    (oldState != null ? oldState.stateToString() : "null") +
                    " to " + newState.stateToString());

            notifyGameStateChanged();
        }
    }

    public void forceUpdateGameState(GameState newState) {
        this.currState = newState;
    }

    public int getNumPlayers(){
        return numPlayers;
    }

    public int getConnectedPlayers(){return connectedPlayers.size();}

    public void setNewPlayer(Player player){
        if (!connectedPlayers.contains(player)) {
            connectedPlayers.add(player);
            if (!gameInitialized && !isInitializing) {
                notifyPlayerAction("SYSTEM", "playerJoined", player.getNickname() + " joined the game");
            }
        }
    }

    public void clearPlayers() {
        connectedPlayers.clear();
        notifyPlayerAction("SYSTEM", "playersCleared", "All players cleared");
    }

    public List<MutablePair<Player, Integer>> getRanking(){
        return this.ranking;
    }

    public void setRanking(List<MutablePair<Player, Integer>> ranking){
        this.ranking = ranking;
        notifyPlayerAction("SYSTEM", "rankingUpdated", "Ranking has been updated");
    }

    public void setNumPlayers(int numPlayers) {
        if (numPlayers < 2 || numPlayers > 4) {
            throw new IllegalArgumentException("The number of players must be between 2 and 4");
        }
        this.numPlayers = numPlayers;
    }

    public int getLevel(){
        return this.level;
    }

    public void setLevel(int level){
        this.level = level;
        currState = new NoActionState(this);

        if (gameInitialized) {
            notifyPlayerAction("SYSTEM", "levelChanged", "Game level changed to " + level);
        }
    }

    public GameState getCurrState(){return this.currState;}

    public Stack<AdventureCard> getDeck(){return this.deck;}
    public void setDeck(Stack<AdventureCard> deck) {this.deck = deck;}

    public void setAvailableComponents(Stack<Component> components) {
        availableComponent = components;
        if (gameInitialized) {
            notifyComponentsUpdated();
        }
    }

    public Stack<Component> getAllComponents(){return availableComponent;}

    public List<List<AdventureCard>> getSmallDecks() {return this.smallDecks;}

    public void setSmallDecks(List<List<AdventureCard>> smallDecks) {
        this.smallDecks = smallDecks;
        if (gameInitialized) {
            notifyPlayerAction("SYSTEM", "decksUpdated", "Small decks have been updated");
        }
    }

    public void stepForward(Player player, int steps){
        processPlayerAction(player.getNickname(), "stepForward", () -> {
            int playerIndex = getPlayerIndex(player);
            for(int i = 0; i < steps; i++){
                int currentPosition = ranking.get(playerIndex).getValue();
                currentPosition += 1;
                ranking.get(playerIndex).setValue(currentPosition);
                for(int j = 0; j < ranking.size(); j++){
                    if(j != i && ranking.get(j).getValue() == currentPosition){
                        currentPosition += 1;
                        ranking.get(playerIndex).setValue(currentPosition);
                    }
                }
            }

            int num = 18;
            if(level == 2) {num = 24;}
            if (ranking.getFirst().getKey().equals(player) && ranking.getFirst().getValue() > num) {
                if (ranking.getFirst().getValue()%num > ranking.getLast().getValue()) {
                    lostPlayer(player);
                    ranking.remove(getPlayerIndex(player));
                }
            }
        });
    }

    public void stepForwardGroup(List<Integer> steps){
        for(int i = 0; i < ranking.size(); i++){
            for(int j = 0; j < steps.get(i); j++){
                int currentPosition = ranking.get(i).getValue();
                currentPosition += 1;
                ranking.get(i).setValue(currentPosition);
                for(int k = 0; k < ranking.size(); k++){
                    if(k != i && ranking.get(k).getValue() == currentPosition){
                        currentPosition += 1;
                        ranking.get(i).setValue(currentPosition);
                    }
                }
            }
        }
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());

        notifyAllViews("refresh");
    }

    public void stepBack(Player player, int lostDays){
        processPlayerAction(player.getNickname(), "stepBack", () -> {
            int indexOfPlayer = getPlayerIndex(player);
            int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
            for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
                if(ranking.get(i).getValue() >= newPosition){
                    newPosition--;
                }else{
                    break;
                }
            }
            ranking.get(indexOfPlayer).setValue(newPosition);
            Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());

            int num = 18;
            if(level == 2) {num = 24;}
            if (ranking.getLast().getKey().equals(player) && ranking.getFirst().getValue() > num) {
                if (ranking.getFirst().getValue()%num > newPosition) {
                    lostPlayer(player);
                    ranking.remove(getPlayerIndex(player));
                }
            }
        });
    }

    public int getPlayerIndex(Player player){
        for(int i = 0; i < ranking.size(); i++){
            if(ranking.get(i).getKey().equals(player)){
                return i;
            }
        }
        return -1;
    }

    public void setUpGame() {
        try {
            SetGame setGame = new SetGame();
            setGame.initializeGame(this);
        } catch (IOException | ParseException e) {
            System.err.println("Error during the initialization of the game: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public List<Color> getAvailableColors() {
        return new ArrayList<>(colors);
    }

    public Color getFirstAvailableColor(){
        return this.colors.pop();
    }

    public Color getSpecificColor(Color color) {
        if (colors.contains(color)) {
            colors.remove(color);
            return color;
        }
        return null;
    }

    public Player getMinAstronautPlayer() {
        Player sol = null;
        int min = Integer.MAX_VALUE;
        for(int i = 0; i < ranking.size(); i++){
            if(ranking.get(i).getKey().getShip().getNumAstronaut() < min){
                min = ranking.get(i).getKey().getShip().getNumAstronaut();
                sol = ranking.get(i).getKey();
            }
        }
        return sol;
    }

    public Player getPlayerFromNickname(String nickname){
        for(var mp : ranking)
            if(mp.getKey().getNickname().equals(nickname))
                return mp.getKey();

        throw new IllegalStateException("There's no player with that nickname");
    }

    public Player getPlayerFromNickname2(String nickname){
        for(Player player : connectedPlayers)
            if(player.getNickname().equals(nickname))
                return player;
        throw new IllegalStateException("There's no player with that nickname");
    }

    public String endGame() {
        List<Player> players = new ArrayList<>(connectedPlayers);

        if (level == 1) {
            for (int i = 0; i < ranking.size(); i++) {
                Player player = ranking.get(i).getKey();
                player.setCredit(player.getCredit() + 4 - i);
                player.setCredit(player.getCredit() - player.getShip().getLostComponents().size());
            }
            for (Player player : getPlayersBeautifulShip()) {
                player.setCredit(player.getCredit() + 2);
            }
        } else if (level == 2){
            for (int i = 0; i < ranking.size(); i++) {
                Player player = ranking.get(i).getKey();
                player.setCredit(player.getCredit() + 8 - 2*i);
                player.setCredit(ranking.get(i).getKey().getCredit() - player.getShip().getLostComponents().size());
            }
            for (Player player : getPlayersBeautifulShip()) {
                player.setCredit(player.getCredit() + 4);
            }
        }

        for (Player player : players) {
            if (!eliminatedPlayers.contains(player)) {
                for (Color color : player.getShip().getCargo()) {
                    if (color.equals(Color.RED)) {
                        player.setCredit(player.getCredit() + 4);
                    }
                    if (color.equals(Color.YELLOW)) {
                        player.setCredit(player.getCredit() + 3);
                    }
                    if (color.equals(Color.GREEN)) {
                        player.setCredit(player.getCredit() + 2);
                    }
                    if (color.equals(Color.BLUE)) {
                        player.setCredit(player.getCredit() + 1);
                    }
                }
            }
        }

        for (int j = 0; j < players.size() - 1; j++) {
            for (int h = j + 1; h < players.size() - 1; h++) {
                if (players.get(j).getCredit() < players.get(h).getCredit()) {
                    Player temp = players.get(j);
                    players.set(j, players.get(h));
                    players.set(h, temp);
                }
            }
        }

        String result = "";
        for(int i = 0; i < players.size(); i++) {
            result = result + (i + 1) + "^ place : " + players.get(i).getNickname() + " with " + players.get(i).getCredit() + " points\n";
        }

        // Notifica fine partita
        fireEvent(EventType.GAME_ENDED, result);

        return result;
    }

    private List<Player> getPlayersBeautifulShip() {
        List<Player> players = new ArrayList<>();
        for (MutablePair<Player, Integer> pair : ranking) {
            boolean flag = true;
            for (MutablePair<Player, Integer> pair2 : ranking) {
                if (pair.getKey().getShip().getExposedConnectors() < pair2.getKey().getShip().getExposedConnectors()) {
                    flag = false;
                }
            }
            if(flag) {
                players.add(pair.getKey());
            }
        }
        return players;
    }

    public void checkPlayers() {
        List<MutablePair<Player, Integer>> playersToRemove = new ArrayList<>();
        for (MutablePair<Player, Integer> pair : ranking) {
            Player player = pair.getKey();
            if (player.getShip().getNumAstronaut() == 0) {
                lostPlayer(pair.getKey());
                playersToRemove.add(pair);
            }
        }
        ranking.removeAll(playersToRemove);
    }

    public void lostPlayer(Player player) {
        eliminatedPlayers.add(player);
        for (Color color : player.getShip().getCargo()) {
            if (color.equals(Color.RED) || color.equals(Color.YELLOW)) {
                player.setCredit(player.getCredit() + 2);
            }
            if (color.equals(Color.GREEN) || color.equals(Color.BLUE)) {
                player.setCredit(player.getCredit() + 1);
            }
        }
        player.setCredit(player.getCredit() - player.getShip().getLostComponents().size());

        fireEvent(EventType.PLAYER_ELIMINATED, player.getNickname(), "eliminated", "Player eliminated");
    }

    public void disconnectPlayer(Player player){
        for(MutablePair<Player, Integer> p : ranking){
            if(p.getKey().equals(player)){
                ranking.remove(p);
                disconnectedPlayers.add(p);
            }
        }
        connectedPlayers.remove(player);
        notifyPlayerAction(player.getNickname(), "disconnected", "Player disconnected");
    }

    public void reconnectPlayer(Player player){
        MutablePair<Player, Integer> toReconnect = null;
        boolean end = false;
        for(MutablePair<Player, Integer> p : disconnectedPlayers){
            if(p.getKey().equals(player)) {
                toReconnect = p;
                int oldPosition = p.getValue();
                do{
                    for (MutablePair<Player, Integer> playerIntegerMutablePair : ranking) {
                        if (oldPosition == playerIntegerMutablePair.getValue())
                            oldPosition++;
                        else end = true;
                    }
                }while(!end);
                toReconnect.setValue(oldPosition);
                ranking.add(toReconnect);
                Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
            }
        }
        disconnectedPlayers.remove(toReconnect);
        connectedPlayers.add(player);
        notifyPlayerAction(player.getNickname(), "reconnected", "Player reconnected");
    }

    public List<Player> getConnectedPlayersList() {
        return this.connectedPlayers;
    }

    public void printGameState() {
        System.out.println("=== GAME STATE DEBUG ===");
        System.out.println("Current State: " + (currState != null ? currState.stateToString() : "null"));
        System.out.println("Connected Players: " + connectedPlayers.size());
        System.out.println("Connected Views: " + connectedViews.size());
        System.out.println("Level: " + level);
        System.out.println("Num Players: " + numPlayers);
        if (ranking != null && !ranking.isEmpty()) {
            System.out.println("Ranking:");
            for (int i = 0; i < ranking.size(); i++) {
                MutablePair<Player, Integer> pair = ranking.get(i);
                System.out.println("  " + (i+1) + ". " + pair.getKey().getNickname() +
                        " (pos: " + pair.getValue() + ")");
            }
        }
        System.out.println("========================");
    }

    public void fireEvent(EventType eventType, String... params) {
        switch (eventType) {
            case GAME_STATE_CHANGED:
                support.firePropertyChange("gameState", null, currState);
                break;
            case TUI_MESSAGE:
                support.firePropertyChange("tuiMessage", null, params[0]);
                break;
            case PLAYER_ACTION:
                support.firePropertyChange("playerAction", null, params);
                break;
            case SHIP_UPDATED:
                support.firePropertyChange("shipUpdated", null, params);
                break;
            case COMPONENTS_UPDATED:
                support.firePropertyChange("componentsUpdated", null, null);
                break;
        }
    }

    public void fireRemoteEvent(EventType eventType, String... params) {
        notifyAllViews(eventType.getEventName(), params);
    }

    public void fireAllEvent(EventType eventType, String... params) {
        fireEvent(eventType, params);
        fireRemoteEvent(eventType, params);
    }

    public void notifyPlayerAction(String playerNick, String action, String details) {
        fireAllEvent(EventType.PLAYER_ACTION, playerNick, action, details);
    }

    public void notifyShipUpdated(String playerNick) {
        fireAllEvent(EventType.SHIP_UPDATED, playerNick);
    }

    public void notifyGameStateChanged() {
        fireAllEvent(EventType.GAME_STATE_CHANGED, currState.stateToString());
    }

    public void notifyComponentsUpdated() {
        fireAllEvent(EventType.COMPONENTS_UPDATED);
    }

    public void processPlayerAction(String playerNick, String action, Runnable actionCode) {
        try {
            System.out.println("Processing action: " + action + " for player: " + playerNick);

            actionCode.run();

            notifyPlayerAction(playerNick, action, "Action completed successfully");

            if (action.contains("Component") || action.equals("putComponent") ||
                    action.equals("takeComponent") || action.equals("bookComponent") ||
                    action.equals("leaveComponent") || action.equals("shiftComponent")) {
                notifyShipUpdated(playerNick);
            }

        } catch (Exception e) {
            System.err.println("Error processing action " + action +
                    " for player " + playerNick + ": " + e.getMessage());
            notifyPlayerAction(playerNick, action, "Action failed: " + e.getMessage());
            throw e;
        }
    }
}