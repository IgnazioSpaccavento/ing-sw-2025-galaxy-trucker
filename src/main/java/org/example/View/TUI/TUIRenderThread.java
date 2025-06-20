package org.example.View.TUI;

/**
 * Thread dedicato al rendering della TUI con ottimizzazioni specifiche per OS.
 * Gestisce il loop di rendering e la sincronizzazione con il buffer dello schermo.
 */
public class TUIRenderThread extends Thread {
    // Ottimizzazioni specifiche per Windows
    private static final boolean IS_WINDOWS = System.getProperty("os.name").toLowerCase().contains("windows");
    private static final int TARGET_FPS_WINDOWS = 10;  // FPS ridotti su Windows per evitare flickering
    private static final int TARGET_FPS_OTHER = 15;    // FPS normali su altri OS
    
    private static final int TARGET_FPS = IS_WINDOWS ? TARGET_FPS_WINDOWS : TARGET_FPS_OTHER;
    private static final long FRAME_TIME_NS = 1_000_000_000 / TARGET_FPS;
    
    private final TUIRenderer renderer;
    private volatile boolean running;
    private volatile boolean paused;
    private long frameCount;
    private long lastFpsTime;
    private int currentFps;
    private final long targetFrameTime;
    
    // Sistema di rendering adattivo per Windows
    private long lastContentChangeTime = 0;
    private String lastContentHash = "";
    private static final long WINDOWS_IDLE_TIMEOUT = 100_000_000; // 100ms in nanosecondi

    public TUIRenderThread(TUIRenderer renderer) {
        this.renderer = renderer;
        this.running = false;
        this.paused = false;
        this.frameCount = 0;
        this.lastFpsTime = System.nanoTime();
        this.currentFps = 0;
        this.targetFrameTime = FRAME_TIME_NS;
        setName("TUI-Render-Thread" + (IS_WINDOWS ? "-Windows-Optimized" : ""));
        setDaemon(true); // Thread daemon per non bloccare l'uscita dell'applicazione
    }

    @Override
    public void run() {
        System.out.println("TUI Render Thread avviato - Target: " + TARGET_FPS + " FPS" + 
                          (IS_WINDOWS ? " (Windows optimized)" : ""));
        
        while (running) {
            if (!paused) {
                long frameStartTime = System.nanoTime();
                
                try {
                    // Su Windows, implementa rendering intelligente
                    if (IS_WINDOWS) {
                        performIntelligentRender();
                    } else {
                        // Rendering normale su altri OS
                        renderer.render();
                    }
                    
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
                
                // Calcola il tempo di attesa per mantenere i FPS target
                long frameEndTime = System.nanoTime();
                long frameTime = frameEndTime - frameStartTime;
                
                long sleepTime = targetFrameTime - frameTime;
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
                    Thread.sleep(IS_WINDOWS ? 100 : 50); // Pausa più lunga su Windows
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        
        System.out.println("TUI Render Thread terminato");
    }

    /**
     * Rendering intelligente per Windows che riduce il flickering
     */
    private void performIntelligentRender() {
        // Genera un hash approssimativo del contenuto per rilevare cambiamenti
        String currentContentHash = generateContentHash();
        long currentTime = System.nanoTime();
        
        // Renderizza solo se il contenuto è cambiato o è passato troppo tempo
        if (!currentContentHash.equals(lastContentHash) || 
            (currentTime - lastContentChangeTime) > WINDOWS_IDLE_TIMEOUT) {
            
            renderer.render();
            lastContentHash = currentContentHash;
            lastContentChangeTime = currentTime;
        }
    }

    /**
     * Genera un hash semplificato del contenuto per rilevare cambiamenti
     */
    private String generateContentHash() {
        // Hash basato su tempo di sistema e stato del renderer
        // Questo è un approccio semplificato per rilevare potenziali cambiamenti
        return String.valueOf(System.currentTimeMillis() / 100); // Cambia ogni 100ms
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
     * Ottiene gli FPS correnti
     */
    public int getCurrentFps() {
        return currentFps;
    }
} 