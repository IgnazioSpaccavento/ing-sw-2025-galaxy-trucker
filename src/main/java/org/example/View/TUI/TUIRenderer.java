package org.example.View.TUI;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import org.example.Game;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.View.TUI.StateViews.ActivateEngineStateTUIView;
import org.example.View.TUI.StateViews.BigCannonFireStateTUIView;
import org.example.View.TUI.StateViews.CargoStationTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStatePiratesTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSlaversTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSmugglersTUIView;
import org.example.View.TUI.StateViews.CombatZone.ChooseAstronautStateTUIView;
import org.example.View.TUI.StateViews.CombatZone.DeclareCannonStateTUIView;
import org.example.View.TUI.StateViews.CombatZone.DeclareEnginePowerStateTUIView;
import org.example.View.TUI.StateViews.CombatZone.DefendCannonFireStateTUIView;
import org.example.View.TUI.StateViews.CombatZone.MinAstronautStateTUIView;
import org.example.View.TUI.StateViews.CombatZone.RemoveCargoStateTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStatePiratesTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSlaversTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSmugglersTUIView;
import org.example.View.TUI.StateViews.DefeatSlaversStateTUIView;
import org.example.View.TUI.StateViews.DefeatSmugglersStateTUIView;
import org.example.View.TUI.StateViews.DefendBigMeteorTUIView;
import org.example.View.TUI.StateViews.DefendSmallMeteorTUIView;
import org.example.View.TUI.StateViews.DrawCardStateTUIView;
import org.example.View.TUI.StateViews.EndGameStateTUIView;
import org.example.View.TUI.StateViews.EpidemicStateTUIView;
import org.example.View.TUI.StateViews.LandPlanetTUIView;
import org.example.View.TUI.StateViews.LandShipTUIView;
import org.example.View.TUI.StateViews.LandStationTUIView;
import org.example.View.TUI.StateViews.NoActionStateTUIView;
import org.example.View.TUI.StateViews.PlanetCargoTUIView;
import org.example.View.TUI.StateViews.PopulateShipStateTUIView;
import org.example.View.TUI.StateViews.RemoveAstronautStateTUIView;
import org.example.View.TUI.StateViews.ShipBuildingStateTUIView;
import org.example.View.TUI.StateViews.SmallCannonFireStateTUIView;
import org.example.View.TUI.StateViews.StarDustStateTUIView;
import org.example.View.TUI.StateViews.StateTUIView;
import org.example.View.TUI.StateViews.VictorySmugglersStateTUIView;
import org.jline.terminal.Terminal;

public class TUIRenderer {
    
    public static final int DEFAULT_WIDTH = 150;  
    public static final int DEFAULT_HEIGHT = 49;  

    
    public static final String COLOR_RESET = "\u001B[0m";
    public static final String COLOR_RED = "\u001B[31m";
    public static final String COLOR_GREEN = "\u001B[32m";
    public static final String COLOR_YELLOW = "\u001B[33m";
    public static final String COLOR_BLUE = "\u001B[34m";
    public static final String COLOR_PURPLE = "\u001B[35m";
    public static final String COLOR_CYAN = "\u001B[36m";
    public static final String COLOR_WHITE = "\u001B[37m";
    public static final String COLOR_BRIGHT_RED = "\u001B[91m";
    public static final String COLOR_BRIGHT_GREEN = "\u001B[92m";
    public static final String COLOR_BRIGHT_YELLOW = "\u001B[93m";
    public static final String COLOR_BRIGHT_BLUE = "\u001B[94m";
    public static final String COLOR_BRIGHT_PURPLE = "\u001B[95m";
    public static final String COLOR_BRIGHT_CYAN = "\u001B[96m";
    public static final String COLOR_BRIGHT_WHITE = "\u001B[97m";
    public static final String COLOR_BRIGHT_BLACK = "\u001B[90m";

    
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private static final boolean USE_OPTIMIZED_CLEARING = true;

    private TUIScreenBuffer screenBuffer;
    private final TUIView tuiView;
    private final Game game;
    private final Player player;
    private final Terminal terminal; 

    
    private String lastRenderedContent = "";
    private boolean firstRender = true;

    private String currentInputPrompt = "";
    private String currentInputText = "";
    private boolean showInputBar = true;
    private boolean isNavigatingHistory = false;

    
    private String persistentMessage = "";
    private String persistentMessageColor = COLOR_RESET;
    private boolean hasPersistentMessage = false;
    private long persistentMessageTime = 0; 
    private static final long MESSAGE_TIMEOUT_MS = 10000; 

    
    private GameStateSnapshot serverSnapshot = null;
    private long lastSnapshotTime = 0;

    
    private volatile boolean isRendering = false;
    private long lastInputTime = 0;
    private static final long INPUT_RENDER_DELAY_MS = IS_WINDOWS ? 200 : 100; 
    private long lastRenderTime = 0;
    private static final long MIN_RENDER_INTERVAL_MS = IS_WINDOWS ? 50 : 33; 

    public TUIRenderer(TUIView tuiView, Game game, Player player) {
        this(tuiView, game, player, DEFAULT_WIDTH, DEFAULT_HEIGHT);
    }

    public TUIRenderer(TUIView tuiView, Game game, Player player, int width, int height) {
        this(tuiView, game, player, width, height, null);
    }

    
    public TUIRenderer(TUIView tuiView, Game game, Player player, int width, int height, Terminal terminal) {
        this.tuiView = tuiView;
        this.game = game;
        this.player = player;
        this.terminal = terminal;

        
        if (terminal != null) {
            this.screenBuffer = new TUIScreenBuffer(terminal.getWidth(), terminal.getHeight() - 5);
        } else {
            this.screenBuffer = new TUIScreenBuffer(width, height);
        }

        this.currentInputPrompt = "> ";
        this.currentInputText = "";
        this.showInputBar = true;
    }

    
    public void render() {
        
        long currentTime = System.currentTimeMillis();

        
        if (isRendering) {
            return;
        }

        
        if (currentTime - lastRenderTime < MIN_RENDER_INTERVAL_MS) {
            return;
        }

        
        if (lastInputTime > 0 && (currentTime - lastInputTime) < INPUT_RENDER_DELAY_MS) {
            return;
        }

        try {
            isRendering = true;
            lastRenderTime = currentTime;

            long startTime = System.currentTimeMillis();

            int newWidth = terminal != null ? terminal.getWidth() : DEFAULT_WIDTH;
            int heightReduction = 1;
            try {
                String state = game != null && game.getCurrState() != null ? game.getCurrState().stateToString() : "";
                if (!"No Action".equals(state) && !"BME Screen".equals(state)) {
                    heightReduction = 2;
                }
            } catch (Exception e) { }

            int newHeight = terminal != null ? terminal.getHeight() - heightReduction : DEFAULT_HEIGHT;
            if (screenBuffer.getWidth() != newWidth || screenBuffer.getHeight() != newHeight) {
                screenBuffer = new TUIScreenBuffer(newWidth, newHeight);
            }

            
            screenBuffer.clearExceptLastLine();

            
            renderGameContent();
            
            if (showInputBar) {
                renderInputBar();
            }

            
            String content = screenBuffer.renderToString();

            
            outputToTerminal(content);

        } catch (Exception e) {
            System.err.println("Rendering error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            isRendering = false;
        }
    }

    
    private void outputToTerminal(String content) {
        try {
            if (terminal != null) {
                
                if (IS_WINDOWS && USE_OPTIMIZED_CLEARING) {
                    optimizedWindowsOutput(content);
                } else {
                    clearGameArea();
                    terminal.writer().print(content);
                }
                terminal.writer().flush();
            } else {
                
                if (IS_WINDOWS && USE_OPTIMIZED_CLEARING) {
                    optimizedWindowsOutput(content);
                } else {
                    clearGameArea();
                    System.out.print(content);
                }
                System.out.flush();
            }
        } catch (Exception e) {
            
            System.out.print(content);
            System.out.flush();
        }
    }

    
    private void optimizedWindowsOutput(String content) {
        try {
            
            if (firstRender || !content.equals(lastRenderedContent)) {
                if (firstRender) {
                    
                    String clearCommand = "\033[2J\033[H";
                    if (terminal != null) {
                        terminal.writer().print(clearCommand);
                    } else {
                        System.out.print(clearCommand);
                    }
                    firstRender = false;
                } else {
                    
                    String homeCommand = "\033[H";
                    if (terminal != null) {
                        terminal.writer().print(homeCommand);
                    } else {
                        System.out.print(homeCommand);
                    }
                }

                
                if (terminal != null) {
                    terminal.writer().print(content);
                } else {
                    System.out.print(content);
                }

                lastRenderedContent = content;
            }
        } catch (Exception e) {
            
            clearGameArea();
            if (terminal != null) {
                terminal.writer().print(content);
            } else {
                System.out.print(content);
            }
        }
    }

    
    private void renderGameContent() {
        try {
            if (game == null || player == null) {
                renderErrorMessage("Game not initialized");
                return;
            }

            
            renderHeader();

            
            if ("No Action".equals(game.getCurrState().stateToString()) && game.getConnectedPlayers() < game.getNumPlayers()) {
                renderWaitingScreen();
            } else {
                renderGameScreen();
            }

            
            renderFooter();

        } catch (Exception e) {
            renderErrorMessage("Game rendering error: " + e.getMessage());
        }
    }

    
    private void renderHeader() {
        int y = 0;

        
        screenBuffer.drawUnicodeBox(0, y, screenBuffer.getWidth(), 3, COLOR_CYAN);

        
        String title = "🚀 GALAXY TRUCKER - " + player.getNickname() + " 🚀";
        screenBuffer.writeCenteredString(y + 1, title, COLOR_BRIGHT_CYAN);
    }

    
    private void renderFooter() {
        int footerY = screenBuffer.getHeight() - 3;

        
        screenBuffer.drawUnicodeBox(0, footerY, screenBuffer.getWidth(), 3, COLOR_CYAN);

        
        if (isPersistentMessageExpired()) {
            clearPersistentMessage();
        }

        
        String leftInfo = "";
        String leftColor = COLOR_GREEN;
        if (hasPersistentMessage && persistentMessage != null && !persistentMessage.trim().isEmpty()) {
            
            leftInfo = persistentMessage.replaceAll("[\n\r\t]", " ").trim();
            leftColor = persistentMessageColor;

            
            if (persistentMessageColor.equals(COLOR_BRIGHT_RED)) {
                leftInfo = "❌ " + leftInfo; 
            } else if (persistentMessageColor.equals(COLOR_BRIGHT_GREEN)) {
                leftInfo = "✅ " + leftInfo; 
            } else {
                leftInfo = "💬 " + leftInfo; 
            }
        }

        String playerInfo = "Players: " + game.getConnectedPlayers() + "/" + game.getNumPlayers();

        
        String historyInfo = "Use ↑↓ for command history";

        
        int rightInfoLength = playerInfo.length() + 4; 
        int centerInfoLength = historyInfo.length();
        int availableSpace = screenBuffer.getWidth() - rightInfoLength - centerInfoLength - 6; 

        
        if (leftInfo.length() > availableSpace) {
            leftInfo = leftInfo.substring(0, Math.max(10, availableSpace - 3)) + "...";
        }

        screenBuffer.writeString(2, footerY + 1, leftInfo, leftColor);

        
        int centerX = (screenBuffer.getWidth() - historyInfo.length()) / 2;
        screenBuffer.writeString(centerX, footerY + 1, historyInfo, COLOR_BRIGHT_BLUE);

        screenBuffer.writeString(screenBuffer.getWidth() - playerInfo.length() - 2, footerY + 1, playerInfo, COLOR_GREEN);
    }


    
    private void renderWaitingScreen() {
        int startY = 3; 
        int centerX = screenBuffer.getWidth() / 2;

        
        int boxWidth = 60;
        int boxHeight = 8; 
        int boxX = centerX - boxWidth / 2;

        screenBuffer.drawUnicodeBox(boxX, startY, boxWidth, boxHeight, COLOR_YELLOW);

        
        screenBuffer.writeCenteredString(startY + 2, "WAITING FOR PLAYERS", COLOR_BRIGHT_YELLOW);
        screenBuffer.writeCenteredString(startY + 4, "Connected players: " + game.getConnectedPlayers() + "/" + game.getNumPlayers(), COLOR_WHITE);
        screenBuffer.writeCenteredString(startY + 5, "Waiting for " + (game.getNumPlayers() - game.getConnectedPlayers()) + " more players...", COLOR_CYAN);

        
        screenBuffer.writeCenteredString(startY + 6, "Commands: quit", COLOR_GREEN); 
    }

    private void renderGameScreen() {
        int contentStartY = 3; 
        int contentHeight = screenBuffer.getHeight() - 6; 

        try {
            
            if (game != null && game.getCurrState() != null) {
                renderStateSpecificContent(contentStartY, contentHeight);
            } else if (tuiView != null) {
                
                renderTUIViewContent(contentStartY, contentHeight);
            } else {
                screenBuffer.writeCenteredString(contentStartY + contentHeight/2,
                    "TUI View not available", COLOR_RED);
            }
        } catch (Exception e) {
            screenBuffer.writeCenteredString(contentStartY + contentHeight/2,
                "Game rendering error: " + e.getMessage(), COLOR_RED);
        }
    }

    
    private void renderStateSpecificContent(int contentStartY, int contentHeight) {
        try {
            String currentStateName = game.getCurrState().stateToString();

            
            StateTUIView stateView = createStateView(currentStateName);

            if (stateView != null) {
                
                stateView.render(screenBuffer, player, contentStartY, contentHeight);
            } else {
                
                renderTUIViewContent(contentStartY, contentHeight);
            }

        } catch (Exception e) {
            
            renderTUIViewContent(contentStartY, contentHeight);
        }
    }

    
    private StateTUIView createStateView(String stateName) {

        switch (stateName) {
            case "Ship Building":
                ShipBuildingStateTUIView shipBuildingView = new ShipBuildingStateTUIView(game, player.getShip(), game.getLevel());
                if (serverSnapshot != null) {
                    shipBuildingView.setGameSnapshot(serverSnapshot);
                }
                return shipBuildingView;

            case "No Action":
                NoActionStateTUIView noActionView = new NoActionStateTUIView();
                if (serverSnapshot != null) {
                    noActionView.setGameSnapshot(serverSnapshot);
                }
                return noActionView;

            case "Draw Card":
                DrawCardStateTUIView drawCardView = new DrawCardStateTUIView();
                drawCardView.setGameSnapshot(serverSnapshot);
                return drawCardView;

            case "Populate Ship":
                PopulateShipStateTUIView populateShipStateTUIView = new PopulateShipStateTUIView();
                if(serverSnapshot != null){
                    populateShipStateTUIView.setGameSnapshot(serverSnapshot);
                }
                return populateShipStateTUIView;

            case "Activate Engine":
                ActivateEngineStateTUIView activateEngineView = new ActivateEngineStateTUIView();
                if (serverSnapshot != null) {
                    activateEngineView.setGameSnapshot(serverSnapshot);
                }
                return activateEngineView;

            case "Big Cannon Fire":
                BigCannonFireStateTUIView bigCannonFireView = new BigCannonFireStateTUIView();
                bigCannonFireView.setGameSnapshot(serverSnapshot);
                return bigCannonFireView;

            case "Small Cannon Fire":
                SmallCannonFireStateTUIView smallCannonFireView = new SmallCannonFireStateTUIView();
                if (serverSnapshot != null) {
                    smallCannonFireView.setGameSnapshot(serverSnapshot);
                }
                return smallCannonFireView;

            case "Defend Cannon Fire":
                DefendCannonFireStateTUIView defendCannonFireStateTUIView = new DefendCannonFireStateTUIView();
                if(serverSnapshot != null){
                    defendCannonFireStateTUIView.setGameSnapshot(serverSnapshot);
                }
                return defendCannonFireStateTUIView;

            case "Declare Cannon":
                DeclareCannonStateTUIView declareCannonView = new DeclareCannonStateTUIView();
                if (serverSnapshot != null) {
                    declareCannonView.setGameSnapshot(serverSnapshot);
                }
                return declareCannonView;

            case "Declare Cannon Power Slavers":
                DeclareCannonPowerStateSlaversTUIView declareCannonPowerSlaversView = new DeclareCannonPowerStateSlaversTUIView();
                declareCannonPowerSlaversView.setGameSnapshot(serverSnapshot);
                return declareCannonPowerSlaversView;

            case "Declare Cannon Power Smugglers":
                DeclareCannonPowerStateSmugglersTUIView declareCannonPowerSmugglersView = new DeclareCannonPowerStateSmugglersTUIView();
                declareCannonPowerSmugglersView.setGameSnapshot(serverSnapshot);
                return declareCannonPowerSmugglersView;

            case "Declare Cannon Power Pirates":
                DeclareCannonPowerStatePiratesTUIView declareCannonPowerPiratesView = new DeclareCannonPowerStatePiratesTUIView();
                declareCannonPowerPiratesView.setGameSnapshot(serverSnapshot);
                return declareCannonPowerPiratesView;

            case "Choose To Attack Slavers":
                ChooseToAttackStateSlaversTUIView chooseToAttackSlaversView = new ChooseToAttackStateSlaversTUIView();
                chooseToAttackSlaversView.setGameSnapshot(serverSnapshot);
                return chooseToAttackSlaversView;

            case "Choose To Attack Smugglers":
                ChooseToAttackStateSmugglersTUIView chooseToAttackSmugglersView = new ChooseToAttackStateSmugglersTUIView();
                chooseToAttackSmugglersView.setGameSnapshot(serverSnapshot);
                return chooseToAttackSmugglersView;

            case "Choose To Attack Pirates":
                ChooseToAttackStatePiratesTUIView chooseToAttackPiratesView = new ChooseToAttackStatePiratesTUIView();
                chooseToAttackPiratesView.setGameSnapshot(serverSnapshot);
                return chooseToAttackPiratesView;

            case "Defeat Smugglers":
                DefeatSmugglersStateTUIView defeatSmugglersView = new DefeatSmugglersStateTUIView();
                defeatSmugglersView.setGameSnapshot(serverSnapshot);
                return defeatSmugglersView;

            case "Defeat Slavers":
                DefeatSlaversStateTUIView defeatSlaversView = new DefeatSlaversStateTUIView();
                defeatSlaversView.setGameSnapshot(serverSnapshot);
                return defeatSlaversView;

            case "Victory Smugglers":
                VictorySmugglersStateTUIView victorySmugglersView = new VictorySmugglersStateTUIView();
                victorySmugglersView.setGameSnapshot(serverSnapshot);
                return victorySmugglersView;

            case "Land Ship":
                LandShipTUIView landShipTUIView = new LandShipTUIView();
                landShipTUIView.setGameSnapshot(serverSnapshot);
                return landShipTUIView;

            case "Land Station":
                LandStationTUIView landStationTUIView = new LandStationTUIView();
                landStationTUIView.setGameSnapshot(serverSnapshot);
                return landStationTUIView;

            case "Land Planet":
                LandPlanetTUIView landPlanetView = new LandPlanetTUIView();
                landPlanetView.setGameSnapshot(serverSnapshot);
                return landPlanetView;

            case "Declare Engine Power":
                DeclareEnginePowerStateTUIView declareEnginePowerStateTUIView = new DeclareEnginePowerStateTUIView();
                if(serverSnapshot != null){
                    declareEnginePowerStateTUIView.setGameSnapshot(serverSnapshot);
                }
                return declareEnginePowerStateTUIView;

            case "Remove Cargo":
                RemoveCargoStateTUIView removeCargoStateTUIView = new RemoveCargoStateTUIView();
                removeCargoStateTUIView.setGameSnapshot(serverSnapshot);
                return removeCargoStateTUIView;

            case "Remove Astronaut":
                RemoveAstronautStateTUIView removeAstronautView = new RemoveAstronautStateTUIView();
                if (serverSnapshot != null) {
                    removeAstronautView.setGameSnapshot(serverSnapshot);
                }
                return removeAstronautView;

            case "Choose Astronaut":
                ChooseAstronautStateTUIView chooseAstronautStateTUIView = new ChooseAstronautStateTUIView();
                if(serverSnapshot != null){
                    chooseAstronautStateTUIView.setGameSnapshot(serverSnapshot);
                }
                return chooseAstronautStateTUIView;

            case "MinAstronautState":
                MinAstronautStateTUIView minAstronautStateTUIView = new MinAstronautStateTUIView();
                if(serverSnapshot != null){
                    minAstronautStateTUIView.setGameSnapshot(serverSnapshot);
                }
                return minAstronautStateTUIView;

            case "Cargo Station":
                CargoStationTUIView cargoStationTUIView = new CargoStationTUIView();
                cargoStationTUIView.setGameSnapshot(serverSnapshot);
                return cargoStationTUIView;

            case "Planet Cargo":
                PlanetCargoTUIView planetCargoTUIView = new PlanetCargoTUIView();
                planetCargoTUIView.setGameSnapshot(serverSnapshot);
                return planetCargoTUIView;

            case "Defend Small Meteor":
                DefendSmallMeteorTUIView defendSmallMeteorView = new DefendSmallMeteorTUIView();
                defendSmallMeteorView.setGameSnapshot(serverSnapshot);
                return defendSmallMeteorView;

            case "Defend Big Meteor":
                DefendBigMeteorTUIView defendBigMeteorView = new DefendBigMeteorTUIView();
                defendBigMeteorView.setGameSnapshot(serverSnapshot);
                return defendBigMeteorView;

            case "Epidemic":
                EpidemicStateTUIView epidemicTUIView = new EpidemicStateTUIView();
                epidemicTUIView.setGameSnapshot(serverSnapshot);
                return epidemicTUIView;

            case "StarDust":
                StarDustStateTUIView starDustTUIView = new StarDustStateTUIView();
                starDustTUIView.setGameSnapshot(serverSnapshot);
                return starDustTUIView;

            case "EndGame":
                EndGameStateTUIView endGameView = new EndGameStateTUIView();
                endGameView.setGameSnapshot(serverSnapshot);
                return endGameView;

            default:
                return new StateTUIView() {
                    @Override
                    public void render(TUIScreenBuffer buffer, Player player, int startY, int maxHeight) {
                        buffer.writeString(2, startY, "No specific TUI view for state: " + stateName, TUIRenderer.COLOR_RED);
                    }
                    @Override
                    public String renderAvailableCommands() { return "No commands for this state."; }
                    @Override
                    public String getStateTitle() { return "Unknown State"; }
                };
        }
    }

    
    private void renderTUIViewContent(int startY, int maxHeight) {
        try {
            
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            PrintStream originalOut = System.out;
            System.setOut(new PrintStream(baos));

            
            tuiView.renderGame();

            
            System.setOut(originalOut);

            
            String output = baos.toString();
            String[] lines = output.split("\n");

            int currentY = startY;
            for (String line : lines) {
                if (currentY >= startY + maxHeight - 1) break;

                
                String cleanLine = line.replaceAll("\u001B\\[[;\\d]*m", "");

                
                if (cleanLine.length() > screenBuffer.getWidth() - 4) {
                    cleanLine = cleanLine.substring(0, screenBuffer.getWidth() - 4);
                }

                screenBuffer.writeString(2, currentY, cleanLine, COLOR_WHITE);
                currentY++;
            }

        } catch (Exception e) {
            screenBuffer.writeString(2, startY, "TUIView rendering error: " + e.getMessage(), COLOR_RED);
        }
    }

    
    private void renderErrorMessage(String message) {
        int centerY = screenBuffer.getHeight() / 2;
        screenBuffer.writeCenteredString(centerY, "ERROR: " + message, COLOR_BRIGHT_RED);
    }

    
    private void renderInputBar() {
        int inputY = screenBuffer.getHeight() - 1;

        
        for (int x = 0; x < screenBuffer.getWidth(); x++) {
            screenBuffer.setChar(x, inputY, ' ', COLOR_RESET);
        }

        
        String displayPrompt = currentInputPrompt;
        String displayColor = COLOR_BRIGHT_WHITE;

        if (isNavigatingHistory) {
            displayPrompt = "📖 " + currentInputPrompt; 
            displayColor = COLOR_BRIGHT_CYAN; 
        }

        
        String inputLine = displayPrompt + currentInputText;
        if (inputLine.length() > screenBuffer.getWidth()) {
            
            inputLine = inputLine.substring(inputLine.length() - screenBuffer.getWidth());
        }

        screenBuffer.writeString(0, inputY, inputLine, displayColor);

    }

    
    private void clearGameArea() {
        try {
            if (IS_WINDOWS && USE_OPTIMIZED_CLEARING && !firstRender) {
                
                String homeCommand = "\033[H";
                if (terminal != null) {
                    terminal.writer().print(homeCommand);
                } else {
                    System.out.print(homeCommand);
                }
            } else {
                
                String clearCommand = "\033[2J\033[H";
                if (terminal != null) {
                    terminal.writer().print(clearCommand);
                } else {
                    System.out.print(clearCommand);
                }
            }
        } catch (Exception e) {
            
            System.out.print("\033[2J\033[H");
        }
    }

    
    public void updateInputText(String prompt, String text) {
        this.currentInputPrompt = prompt != null ? prompt : "> ";
        this.currentInputText = text != null ? text : "";
        this.isNavigatingHistory = false;
    }

    
    public void updateInputTextWithHistory(String prompt, String text, boolean navigatingHistory) {
        this.currentInputPrompt = prompt != null ? prompt : "> ";
        this.currentInputText = text != null ? text : "";
        this.isNavigatingHistory = navigatingHistory;
    }

    
    public void updatePersistentMessage(String message, String color) {
        this.persistentMessage = message;
        this.persistentMessageColor = color;
        this.hasPersistentMessage = true;
        this.persistentMessageTime = System.currentTimeMillis();
    }

    
    public void clearPersistentMessage() {
        this.persistentMessage = "";
        this.persistentMessageColor = COLOR_RESET;
        this.hasPersistentMessage = false;
        this.persistentMessageTime = 0;
    }

    
    private boolean isPersistentMessageExpired() {
        if (!hasPersistentMessage || persistentMessageTime == 0) {
            return false;
        }
        return (System.currentTimeMillis() - persistentMessageTime) > MESSAGE_TIMEOUT_MS;
    }


    public void updateServerSnapshot(GameStateSnapshot snapshot) {
        if (snapshot != null) {
            this.serverSnapshot = snapshot;
            this.lastSnapshotTime = System.currentTimeMillis();
        }
    }

    
    public void notifyUserInput() {
        this.lastInputTime = System.currentTimeMillis();
    }

    
    public void notifyCriticalUserInput() {
        
        this.lastInputTime = System.currentTimeMillis() + INPUT_RENDER_DELAY_MS; 
    }

    
    public void forceRender() {
        boolean wasRendering = isRendering;
        isRendering = false;
        lastInputTime = 0; 
        try {
            render();
        } finally {
            isRendering = wasRendering;
        }
    }

    
    public boolean isRendering() {
        return isRendering;
    }

    
    public void invalidateShipViews() {
        
        
        ShipTUIView.invalidateAllCaches();
        
        
        forceRender();
    }
}
