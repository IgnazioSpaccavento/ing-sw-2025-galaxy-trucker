# Prova finale Ingegneria del Software - scaglione RAG - ZZZ
Prova finale del corso **Ingegneria del Software** con il professor Gianpaolo Cugola per l'anno accademico 2024/2025

<img width="800" alt="Screenshot 2025-06-27 alle 06 45 49" src="https://github.com/user-attachments/assets/c1ec8119-beed-4d34-8e87-e9e8e66154a6" />

# Membri del gruppo
- **[Ignazio Spaccavento](https://github.com/IgnazioSpaccavento)**
- **[Greta Severi](https://github.com/gretaseveri04)**
- **[Alessandro Selva](https://github.com/Alesselva)**
- **[Dong Ha Shin](https://github.com/DongHaShin03)**

# Obiettivi del progetto
L'obiettivo della prova finale dell'anno accademico 2024/2025 è l'implementazione software del gioco da tavolo Galaxy Trucker, che rispetti determinate convenzioni di strutturazione e implementazione di applicazioni Java distribuite in rete. 
A tal fine abbiamo effettuato determinate scelte progettuali, utilizzando specifici design pattern. 
In particolar modo abbiamo scelto di utilizzare le seguenti: 
- State Pattern per la gestione delle transizioni delle fasi di gioco (costruzione nave, pescaggio della carta e applicazione dell'effetto della carta).
- Snapshot Pattern per la renderizzazione dell'interfaccia testuale (TUI)
- Observer Pattern per la renderizzazione dell'interfaccia grafica (GUI)

Il nostro progetto non gestisce soddisfacentemente la connessione TCP con la TUI, in quanto non garantisce l'aggiornamento in tempo reale della finestra di visualizzazione. 
Inoltre, la GUI del nostro progetto non è completa. 

**N.B.**: Le cartelle "Main", "View", "Network" hanno basso livello di copertura in quanto non da testare. 

# Librerie utilizzate per la UI
- Text-based User Interface --> JLine
- Graphical User Interface --> JavaFX

# Funzionalità aggiuntive implementate
- **Partite multiple**
- **Volo di prova** (digitare 1 quando viene richiesto di inserire il livello di gioco che si vuole inizializzare)
- **Resilienza alle disconnessioni**

# Avvio del gioco tramite terminale
1. java -jar Server.jar
2. java -jar Client.jar
3. Una volta selezionata l'interfaccia e il protocollo di comunicazione, inserire l'IP del server, che si può visualizzare dal terminale su cui è stato avviato il ServerMain

# Informazioni aggiuntive per l'esperienza di gioco
- In caso di test del gioco tramite TUI, aprire il terminale a schermo intero per la corretta renderizzazione delle informazioni grafiche.
- Si consiglia di utilizzare dimensioni del terminale 2600 x 1600 px per una migliore visualizzazione delle informazioni grafiche del gioco. 
- Legenda delle corrispondenze emoticon/componente per la TUI:
  1. " 🔋 ": Batterie
  2. " 🛸 ": Cabina astronauti
  3. " 📦 ": Scomparto merci
  4. " 🔫 ": Cannone singolo
  5. " 🔫 D ": Cannone doppio
  6. " 🚂 ": Motore singolo
  7. " 🚂 D ": Motore doppio
  8. " 🪖 ": Scudo
  9. " ⚙️ ": Tubature
  10. " 👽 ": Unità abitativa speciale

- Per ogni stato del gioco, sarà sempre presente un sommario con le azioni performabili per quello stato "💡 Commands" o "💡 Available Commands".

<img width="1422" alt="Screenshot 2025-06-27 alle 06 42 27" src="https://github.com/user-attachments/assets/20d794b2-0aba-4371-88de-a30f5ed66625" />
