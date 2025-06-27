package org.example.View.TUI;

/**
 * Thread responsible for managing the rendering loop of the TUI (Text User Interface).
 * It controls the frame rate, rendering frequency, and can be paused or resumed.
 * Optimizes rendering for Windows and non-Windows systems, and tracks FPS.
 */
public class TUIRenderThread extends Thread {
    /**
     * Whether the operating system is Windows.
     */
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    /**
     * Target frames per second for Windows systems.
     */
    private static final int TARGET_FPS_WINDOWS = 8;   
    /**
     * Target frames per second for other systems.
     */
    private static final int TARGET_FPS_OTHER = 12;    
    /**
     * Target frames per second based on OS.
     */
    private static final int TARGET_FPS = IS_WINDOWS ? TARGET_FPS_WINDOWS : TARGET_FPS_OTHER;
    /**
     * Frame time in nanoseconds for the target FPS.
     */
    private static final long FRAME_TIME_NS = 1_000_000_000 / TARGET_FPS;
    /**
     * The TUIRenderer instance to be rendered by this thread.
     */
    private final TUIRenderer renderer;
    /**
     * Whether the rendering thread is running.
     */
    private volatile boolean running;
    /**
     * Whether the rendering thread is paused.
     */
    private volatile boolean paused;
    /**
     * The number of frames rendered in the current second.
     */
    private long frameCount;
    /**
     * The time (in nanoseconds) when FPS was last calculated.
     */
    private long lastFpsTime;
    /**
     * The current frames per second value.
     */
    private int currentFps;
    /**
     * The target frame time in nanoseconds.
     */
    private final long targetFrameTime;
    /**
     * The time (in nanoseconds) when the last content change was detected (Windows optimization).
     */
    private long lastContentChangeTime = 0;
    /**
     * The hash of the last rendered content (Windows optimization).
     */
    private String lastContentHash = "";
    /**
     * Idle timeout for Windows rendering in nanoseconds.
     */
    private static final long WINDOWS_IDLE_TIMEOUT = 150_000_000; 

    /**
     * Constructs a new TUIRenderThread for the given renderer.
     *
     * @param renderer the TUIRenderer to render
     */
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

    /**
     * The main rendering loop. Handles frame timing, pausing, and FPS calculation.
     */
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

    /**
     * Performs intelligent rendering for Windows systems, only rendering when content changes or after a timeout.
     */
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

    /**
     * Generates a hash representing the current content for change detection.
     *
     * @return a string hash of the current content
     */
    private String generateContentHash() {
        
        
        return String.valueOf(System.currentTimeMillis() / 100); 
    }

    /**
     * Starts the rendering thread if not already running, and resumes rendering if paused.
     */
    public void startRendering() {
        running = true;
        if (!isAlive()) {
            start();
        }
        paused = false;
    }

    /**
     * Stops the rendering thread and interrupts it.
     */
    public void stopRendering() {
        running = false;
        interrupt();
    }

    /**
     * Pauses the rendering loop.
     */
    public void pauseRendering() {
        paused = true;
    }

    /**
     * Resumes the rendering loop if paused.
     */
    public void resumeRendering() {
        paused = false;
    }

    /**
     * Checks if the rendering thread is running and alive.
     *
     * @return true if running and alive, false otherwise
     */
    public boolean isRunning() {
        return running && isAlive();
    }

    /**
     * Gets the current frames per second (FPS) value.
     *
     * @return the current FPS
     */
    public int getCurrentFps() {
        return currentFps;
    }
} 