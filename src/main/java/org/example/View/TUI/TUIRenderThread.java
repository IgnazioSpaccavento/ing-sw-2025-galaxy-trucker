package org.example.View.TUI;

/**
 * Thread dedicato al rendering della TUI a 60 FPS.
 * Gestisce il loop di rendering e la sincronizzazione con il buffer dello schermo.
 */
public class TUIRenderThread extends Thread {
    private static final int TARGET_FPS = 60;
    private static final long FRAME_TIME_MS = 1000 / TARGET_FPS; // ~16.67ms per frame
    private static final long FRAME_TIME_NS = 1_000_000_000 / TARGET_FPS; // ~16.67ms in nanosecondi
    
    private final TUIRenderer renderer;
    private volatile boolean running;
    private volatile boolean paused;
    private long frameCount;
    private long lastFpsTime;
    private int currentFps;
    private long lastFrameTime;

    public TUIRenderThread(TUIRenderer renderer) {
        this.renderer = renderer;
        this.running = false;
        this.paused = false;
        this.frameCount = 0;
        this.lastFpsTime = System.nanoTime();
        this.currentFps = 0;
        this.lastFrameTime = 0;
        setName("TUI-Render-Thread");
        setDaemon(true); // Thread daemon per non bloccare l'uscita dell'applicazione
    }

    @Override
    public void run() {
        System.out.println("TUI Render Thread avviato - Target: " + TARGET_FPS + " FPS");
        
        while (running) {
            if (!paused) {
                long frameStartTime = System.nanoTime();
                
                try {
                    // Esegue il rendering
                    renderer.render();
                    frameCount++;
                    
                    // Calcola FPS ogni secondo
                    long currentTime = System.nanoTime();
                    if (currentTime - lastFpsTime >= 1_000_000_000) { // 1 secondo in nanosecondi
                        currentFps = (int) frameCount;
                        frameCount = 0;
                        lastFpsTime = currentTime;
                    }
                    
                } catch (Exception e) {
                    System.err.println("Errore nel rendering: " + e.getMessage());
                }
                
                // Calcola il tempo di attesa per mantenere i 60 FPS
                long frameEndTime = System.nanoTime();
                long frameTime = frameEndTime - frameStartTime;
                lastFrameTime = frameTime;
                
                long sleepTime = FRAME_TIME_NS - frameTime;
                if (sleepTime > 0) {
                    try {
                        // Converte nanosecondi in millisecondi e nanosecondi
                        long sleepMs = sleepTime / 1_000_000;
                        int sleepNs = (int) (sleepTime % 1_000_000);
                        Thread.sleep(sleepMs, sleepNs);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            } else {
                // Se in pausa, aspetta un po' prima di controllare di nuovo
                try {
                    Thread.sleep(50);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        System.out.println("TUI Render Thread terminato");
    }

    /**
     * Avvia il thread di rendering
     */
    public void startRendering() {
        running = true;
        if (!isAlive()) {
            start();
        }
        paused = false;
    }

    /**
     * Ferma il thread di rendering
     */
    public void stopRendering() {
        running = false;
        interrupt();
    }

    /**
     * Mette in pausa il rendering
     */
    public void pauseRendering() {
        paused = true;
    }

    /**
     * Riprende il rendering
     */
    public void resumeRendering() {
        paused = false;
    }

    /**
     * Verifica se il thread è in esecuzione
     */
    public boolean isRunning() {
        return running && isAlive();
    }

    /**
     * Verifica se il rendering è in pausa
     */
    public boolean isPaused() {
        return paused;
    }

    /**
     * Ottiene gli FPS correnti
     */
    public int getCurrentFps() {
        return currentFps;
    }

    /**
     * Ottiene il numero totale di frame renderizzati
     */
    public long getTotalFrames() {
        return frameCount;
    }

    /**
     * Forza un frame di rendering immediato (utile per debug)
     */
    public void forceRender() {
        if (running && !paused) {
            try {
                renderer.render();
            } catch (Exception e) {
                System.err.println("Errore nel rendering forzato: " + e.getMessage());
            }
        }
    }
} 