package org.example.View.TUI;

public class TUIRenderThread extends Thread {
    
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private static final int TARGET_FPS_WINDOWS = 8;   
    private static final int TARGET_FPS_OTHER = 12;    
    
    private static final int TARGET_FPS = IS_WINDOWS ? TARGET_FPS_WINDOWS : TARGET_FPS_OTHER;
    private static final long FRAME_TIME_NS = 1_000_000_000 / TARGET_FPS;
    
    private final TUIRenderer renderer;
    private volatile boolean running;
    private volatile boolean paused;
    private long frameCount;
    private long lastFpsTime;
    private int currentFps;
    private final long targetFrameTime;
    
    
    private long lastContentChangeTime = 0;
    private String lastContentHash = "";
    private static final long WINDOWS_IDLE_TIMEOUT = 150_000_000; 

    public TUIRenderThread(TUIRenderer renderer) {
        this.renderer = renderer;
        this.running = false;
        this.paused = false;
        this.frameCount = 0;
        this.lastFpsTime = System.nanoTime();
        this.currentFps = 0;
        this.targetFrameTime = FRAME_TIME_NS;
        setName("TUI-Render-Thread" + (IS_WINDOWS ? "-Windows-Optimized" : ""));
        setDaemon(true); 
    }

    @Override
    public void run() {
        System.out.println("TUI Render Thread started - Target: " + TARGET_FPS + " FPS" + 
                          (IS_WINDOWS ? " (Windows optimized)" : ""));
        
        while (running) {
            if (!paused) {
                long frameStartTime = System.nanoTime();
                
                try {
                    
                    if (IS_WINDOWS) {
                        performIntelligentRender();
                    } else {
                        
                        if (!renderer.isRendering()) {
                            renderer.render();
                        }
                    }
                    
                    frameCount++;
                    
                    
                    long currentTime = System.nanoTime();
                    if (currentTime - lastFpsTime >= 1_000_000_000) { 
                        currentFps = (int) frameCount;
                        frameCount = 0;
                        lastFpsTime = currentTime;
                    }
                    
                } catch (Exception e) {
                    System.err.println("Rendering error: " + e.getMessage());
                }
                
                
                long frameEndTime = System.nanoTime();
                long frameTime = frameEndTime - frameStartTime;
                
                long sleepTime = targetFrameTime - frameTime;
                if (sleepTime > 0) {
                    try {
                        
                        long sleepMs = sleepTime / 1_000_000;
                        int sleepNs = (int) (sleepTime % 1_000_000);
                        Thread.sleep(sleepMs, sleepNs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } else {
                
                try {
                    Thread.sleep(IS_WINDOWS ? 200 : 100); 
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        System.out.println("TUI Render Thread terminated");
    }

    
    private void performIntelligentRender() {
        
        String currentContentHash = generateContentHash();
        long currentTime = System.nanoTime();
        
        
        if (renderer.isRendering()) {
            return;
        }
        
        
        if (!currentContentHash.equals(lastContentHash) || 
            (currentTime - lastContentChangeTime) > WINDOWS_IDLE_TIMEOUT) {
            
            renderer.render();
            lastContentHash = currentContentHash;
            lastContentChangeTime = currentTime;
        }
    }

    
    private String generateContentHash() {
        
        
        return String.valueOf(System.currentTimeMillis() / 100); 
    }

    
    public void startRendering() {
        running = true;
        if (!isAlive()) {
            start();
        }
        paused = false;
    }

    
    public void stopRendering() {
        running = false;
        interrupt();
    }

    
    public void pauseRendering() {
        paused = true;
    }

    
    public void resumeRendering() {
        paused = false;
    }

    
    public boolean isRunning() {
        return running && isAlive();
    }


    public int getCurrentFps() {
        return currentFps;
    }
} 