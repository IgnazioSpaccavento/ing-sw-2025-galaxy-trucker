package org.example.View.TUI;

/**
 * Thread dedicated to rendering the TUI with specific optimizations for OS.
 * Handles the rendering loop and synchronization with the screen buffer.
 */
public class TUIRenderThread extends Thread {
    // Specific optimizations for Windows
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private static final int TARGET_FPS_WINDOWS = 8;   // Ridotto ulteriormente per Windows
    private static final int TARGET_FPS_OTHER = 12;    // Ridotto per altri OS
    
    private static final int TARGET_FPS = IS_WINDOWS ? TARGET_FPS_WINDOWS : TARGET_FPS_OTHER;
    private static final long FRAME_TIME_NS = 1_000_000_000 / TARGET_FPS;
    
    private final TUIRenderer renderer;
    private volatile boolean running;
    private volatile boolean paused;
    private long frameCount;
    private long lastFpsTime;
    private int currentFps;
    private final long targetFrameTime;
    
    // Adaptive rendering system for Windows
    private long lastContentChangeTime = 0;
    private String lastContentHash = "";
    private static final long WINDOWS_IDLE_TIMEOUT = 150_000_000; // Aumentato a 150ms per ridurre il carico

    public TUIRenderThread(TUIRenderer renderer) {
        this.renderer = renderer;
        this.running = false;
        this.paused = false;
        this.frameCount = 0;
        this.lastFpsTime = System.nanoTime();
        this.currentFps = 0;
        this.targetFrameTime = FRAME_TIME_NS;
        setName("TUI-Render-Thread" + (IS_WINDOWS ? "-Windows-Optimized" : ""));
        setDaemon(true); // Daemon thread to not block application exit
    }

    @Override
    public void run() {
        System.out.println("TUI Render Thread started - Target: " + TARGET_FPS + " FPS" + 
                          (IS_WINDOWS ? " (Windows optimized)" : ""));
        
        while (running) {
            if (!paused) {
                long frameStartTime = System.nanoTime();
                
                try {
                    // On Windows, implement intelligent rendering
                    if (IS_WINDOWS) {
                        performIntelligentRender();
                    } else {
                        // Normal rendering on other OS - but check if renderer is busy
                        if (!renderer.isRendering()) {
                            renderer.render();
                        }
                    }
                    
                    frameCount++;
                    
                    // Calculate FPS every second
                    long currentTime = System.nanoTime();
                    if (currentTime - lastFpsTime >= 1_000_000_000) { // 1 second in nanoseconds
                        currentFps = (int) frameCount;
                        frameCount = 0;
                        lastFpsTime = currentTime;
                    }
                    
                } catch (Exception e) {
                    System.err.println("Rendering error: " + e.getMessage());
                }
                
                // Calculate the wait time to maintain target FPS
                long frameEndTime = System.nanoTime();
                long frameTime = frameEndTime - frameStartTime;
                
                long sleepTime = targetFrameTime - frameTime;
                if (sleepTime > 0) {
                    try {
                        // Convert nanoseconds to milliseconds and nanoseconds
                        long sleepMs = sleepTime / 1_000_000;
                        int sleepNs = (int) (sleepTime % 1_000_000);
                        Thread.sleep(sleepMs, sleepNs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } else {
                // If paused, wait a bit before checking again
                try {
                    Thread.sleep(IS_WINDOWS ? 200 : 100); // Aumentato il timeout di pausa per ridurre il carico
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        System.out.println("TUI Render Thread terminated");
    }

    /**
     * Intelligent rendering for Windows that reduces flickering
     */
    private void performIntelligentRender() {
        // Generate a simplified hash of the content to detect changes
        String currentContentHash = generateContentHash();
        long currentTime = System.nanoTime();
        
        // Controlla se il renderer è occupato prima di tentare il rendering
        if (renderer.isRendering()) {
            return;
        }
        
        // Render only if the content has changed or too much time has passed
        if (!currentContentHash.equals(lastContentHash) || 
            (currentTime - lastContentChangeTime) > WINDOWS_IDLE_TIMEOUT) {
            
            renderer.render();
            lastContentHash = currentContentHash;
            lastContentChangeTime = currentTime;
        }
    }

    /**
     * Generates a simplified hash of the content to detect changes
     */
    private String generateContentHash() {
        // Hash based on system time and renderer state
        // This is a simplified approach to detect potential changes
        return String.valueOf(System.currentTimeMillis() / 100); // Changes every 100ms
    }

    /**
     * Starts the rendering thread
     */
    public void startRendering() {
        running = true;
        if (!isAlive()) {
            start();
        }
        paused = false;
    }

    /**
     * Stops the rendering thread
     */
    public void stopRendering() {
        running = false;
        interrupt();
    }

    /**
     * Pauses the rendering
     */
    public void pauseRendering() {
        paused = true;
    }

    /**
     * Resumes the rendering
     */
    public void resumeRendering() {
        paused = false;
    }

    /**
     * Checks if the thread is running
     */
    public boolean isRunning() {
        return running && isAlive();
    }


    /**
     * Gets the current FPS
     */
    public int getCurrentFps() {
        return currentFps;
    }
} 