# Galaxy Trucker GUI - Documentazione Completa

## Indice
1. [Panoramica Generale](#panoramica-generale)
2. [Architettura del Sistema](#architettura-del-sistema)
3. [Flusso di Connessione](#flusso-di-connessione)
4. [Gestione delle Sessioni di Gioco](#gestione-delle-sessioni-di-gioco)
5. [Fasi di Gioco](#fasi-di-gioco)
6. [Componenti UI](#componenti-ui)
7. [Gestione degli Eventi](#gestione-degli-eventi)
8. [Comunicazione di Rete](#comunicazione-di-rete)
9. [Gestione degli Errori](#gestione-degli-errori)
10. [File di Configurazione](#file-di-configurazione)

---

## Panoramica Generale

La GUI di Galaxy Trucker è un'interfaccia grafica completa sviluppata in JavaFX che gestisce tutte le interazioni utente del gioco. Il sistema è progettato per supportare sia il gioco locale che quello in rete, con supporto per più livelli di difficoltà e modalità di gioco.

### Caratteristiche Principali
- **Interfaccia Multi-Stage**: Navigazione fluida tra diverse schermate
- **Supporto Multi-Livello**: Livello 1 e 2 con navi diverse
- **Comunicazione in Tempo Reale**: Aggiornamenti automatici dello stato di gioco
- **Gestione Componenti**: Sistema drag-and-drop per la costruzione navale
- **Visualizzazione Carte**: Modalità per visualizzare le carte avventura

---

## Architettura del Sistema

### Componenti Principali

#### 1. GUIController
Il controller principale che gestisce tutta la logica dell'interfaccia utente.

**Responsabilità:**
- Gestione delle transizioni tra schermate
- Comunicazione con il server di gioco
- Aggiornamento dell'interfaccia utente
- Gestione degli eventi utente
- Sincronizzazione dello stato di gioco

#### 2. GUIView
Classe che gestisce la visualizzazione principale dell'applicazione.

**Responsabilità:**
- Inizializzazione della finestra principale
- Gestione delle transizioni di scena
- Configurazione dell'aspetto visivo

#### 3. GUIVirtualView
Interfaccia virtuale che gestisce la comunicazione tra il controller e il server.

**Responsabilità:**
- Traduzione delle richieste del server in azioni GUI
- Gestione delle risposte del server
- Sincronizzazione dello stato

### Struttura dei File FXML

```
src/main/resources/
├── ServerConnection.fxml          # Schermata di connessione
├── ModeSelection.fxml             # Selezione modalità
├── MainMenu.fxml                  # Menu principale
├── CreateGame.fxml                # Creazione partita
├── JoinGame.fxml                  # Unione partita
├── WaitingRoom.fxml               # Sala d'attesa
├── ShipBuilding.fxml              # Costruzione nave (Livello 1)
├── shipBuilding_2.fxml            # Costruzione nave (Livello 2)
├── DrawCard.fxml                  # Fase pesca carte
└── c_*.fxml                       # Schermate delle carte avventura
```

---

## Flusso di Connessione

### 1. Connessione al Server

**Schermata:** `ServerConnection.fxml`

**Processo:**
1. **Inserimento IP**: L'utente inserisce l'indirizzo IP del server
2. **Test Connessione**: Verifica della raggiungibilità del server
3. **Validazione**: Controllo del formato IP e connessione RMI
4. **Stabilimento**: Creazione della connessione persistente

**Codice Chiave:**
```java
private boolean testServerConnection(String serverIp) {
    Registry registry = LocateRegistry.getRegistry(serverIp, 1099);
    VirtualServer testStub = (VirtualServer) registry.lookup("GameServer");
    Set<String> activeGames = testStub.getActiveGames();
    // ...
}
```

### 2. Selezione Modalità

**Schermata:** `ModeSelection.fxml`

**Opzioni:**
- **Crea Nuova Partita**: Inizia una nuova sessione di gioco
- **Unisciti a Partita**: Partecipa a una partita esistente

---

## Gestione delle Sessioni di Gioco

### Creazione Partita

**Schermata:** `CreateGame.fxml`

**Parametri Richiesti:**
- **Nome Partita**: Identificativo univoco
- **Nickname**: Nome del giocatore
- **Livello**: 1 (nave semplice) o 2 (nave complessa)
- **Numero Giocatori**: 2-4 partecipanti
- **Colore**: Rosso, Blu, Verde, Giallo

**Validazione:**
```java
private boolean validateCreateGameFields() {
    if (gameNameField.getText().trim().isEmpty()) {
        displayError("Please enter a game name");
        return false;
    }
    // ... altre validazioni
}
```

### Unione Partita

**Schermata:** `JoinGame.fxml`

**Processo:**
1. **Aggiornamento Lista**: Recupero partite attive dal server
2. **Selezione**: Scelta della partita da un ComboBox
3. **Configurazione**: Inserimento nickname e selezione colore
4. **Connessione**: Entrata nella partita selezionata

### Sala d'Attesa

**Schermata:** `WaitingRoom.fxml`

**Funzionalità:**
- **Lista Giocatori**: Visualizzazione partecipanti connessi
- **Stato Partita**: Informazioni sulla partita
- **Aggiornamento Automatico**: Refresh periodico dello stato
- **Avvio Automatico**: Transizione quando tutti sono pronti

---

## Fasi di Gioco

### 1. Costruzione Nave

#### Livello 1
**File:** `ShipBuilding.fxml`
**Griglia:** 6x8 posizioni
**Componenti Base:** Motori, Cabine, Cargo, Batterie

#### Livello 2
**File:** `shipBuilding_2.fxml`
**Griglia:** 8x12 posizioni
**Componenti Avanzati:** Componenti speciali aggiuntivi

#### Sistema di Costruzione

**Drag & Drop:**
```java
private boolean handleComponentDrop(int gameRow, int gameCol) {
    if (componentInHand == null) return false;
    
    // Validazione posizione
    if (currentShipGrid[gameRow][gameCol] != null) {
        displayError("Position already occupied");
        return false;
    }
    
    // Controllo adiacenza
    if (!hasAdjacentComponent(gameRow, gameCol)) {
        displayError("Must be adjacent to existing component");
        return false;
    }
    
    // Posizionamento
    pendingComponent = componentInHand;
    pendingRow = gameRow;
    pendingCol = gameCol;
    // ...
}
```

**Rotazione Componenti:**
- Click su componente posizionato
- Rotazione di 90° in senso orario
- Motori non possono essere ruotati

**Validazione Nave:**
- Controllo connessioni tra componenti
- Verifica presenza cabina centrale
- Controllo integrità strutturale

### 2. Fase Pesca Carte

**Schermata:** `DrawCard.fxml`

**Funzionalità:**
- **Visualizzazione Nave**: Mostra la nave costruita
- **Navi Avversarie**: Miniature delle navi degli altri giocatori
- **Mazzo Carte**: Click per pescare una carta
- **Transizione Automatica**: Passaggio alla carta pescata

### 3. Carte Avventura

**File Pattern:** `c_*.fxml` (es. `c_0View.fxml`)

**Tipologie Carte:**
- **Spazio Aperto**: Navigazione semplice
- **Pianeti**: Opportunità di commercio
- **Pirati**: Combattimenti
- **Meteore**: Pericoli ambientali
- **Stazioni Abbandonate**: Esplorazione
- **Navi Abbandonate**: Recupero risorse

**Gestione Azioni:**
```java
@FXML public void onLandShip(ActionEvent event) {}
@FXML public void onReady(ActionEvent event) {}
@FXML public void onChooseCabin(ActionEvent event) {}
// ... altri handler per azioni specifiche
```

---

## Componenti UI

### Griglia di Costruzione

**Implementazione:**
```java
private void initializeShipGrid() {
    for (int row = 0; row < 6; row++) {
        for (int col = 0; col < 8; col++) {
            if (isValidShipPosition(row, col)) {
                StackPane cell = createShipCell(row, col);
                shipGridPane.add(cell, col, row);
            }
        }
    }
}
```

**Caratteristiche:**
- **Posizioni Valide**: Solo celle che fanno parte della nave
- **Celle Interattive**: Supporto drag & drop
- **Feedback Visivo**: Evidenziazione posizioni valide

### Gestione Componenti

**Stati Componente:**
1. **In Mano**: Componente selezionato ma non posizionato
2. **In Sospeso**: Componente posizionato ma non confermato
3. **Confermato**: Componente definitivamente posizionato

**Operazioni:**
- **Prelievo**: Click su componente disponibile
- **Posizionamento**: Drag & drop su griglia
- **Rotazione**: Click su componente in sospeso
- **Conferma**: Click su altro componente o pulsante Ready
- **Annullamento**: Pulsante "Leave Component"

### Visualizzazione Avversari

**Implementazione:**
```java
private void displayOpponentShips(Map<String, PlayerShipData> opponentShips) {
    opponentShipsContainer.getChildren().clear();
    
    for (Map.Entry<String, PlayerShipData> entry : opponentShips.entrySet()) {
        String playerName = entry.getKey();
        PlayerShipData shipData = entry.getValue();
        
        VBox shipContainer = new VBox(5);
        Label nameLabel = new Label(playerName);
        GridPane shipGrid = createOpponentShipGrid(shipData);
        
        shipContainer.getChildren().addAll(nameLabel, shipGrid);
        opponentShipsContainer.getChildren().add(shipContainer);
    }
}
```

---

## Gestione degli Eventi

### Eventi Mouse

**Drag & Drop:**
```java
private void setupDragAndDrop(StackPane cell, int row, int col) {
    cell.setOnDragOver(event -> {
        if (event.getGestureSource() != cell && 
            event.getDragboard().hasString()) {
            event.acceptTransferModes(TransferMode.COPY_OR_MOVE);
        }
        event.consume();
    });
    
    cell.setOnDragDropped(event -> {
        Dragboard db = event.getDragboard();
        boolean success = false;
        if (db.hasString()) {
            handleComponentDrop(row, col);
            success = true;
        }
        event.setDropCompleted(success);
        event.consume();
    });
}
```

**Click Events:**
- **Selezione Componente**: Click su componente disponibile
- **Rotazione**: Click su componente in sospeso
- **Rimozione**: Click su componente in modalità correzione errori

### Eventi Tastiera

**Gestione Input:**
```java
@Override
public String getUserInput(String prompt) {
    // Implementazione per input testuale
    // Usato per nickname, nome partita, ecc.
}

@Override
public int selectFromOptions(String prompt, List<String> options) {
    // Implementazione per selezione da lista
    // Usato per selezione colore, livello, ecc.
}
```

---

## Comunicazione di Rete

### Protocollo RMI

**Interfaccia Server:**
```java
public interface VirtualServer extends Remote {
    Set<String> getActiveGames() throws RemoteException;
    Set<String> getAvailableColors(String gameName) throws RemoteException;
    GameStateSnapshot getGameSnapshot(String gameName, String nickname) throws RemoteException;
    // ... altri metodi
}
```

**Gestione Connessione:**
```java
private boolean testServerConnection(String serverIp) {
    try {
        Registry registry = LocateRegistry.getRegistry(serverIp, 1099);
        VirtualServer testStub = (VirtualServer) registry.lookup("GameServer");
        Set<String> activeGames = testStub.getActiveGames();
        
        this.connectedServerStub = testStub;
        this.serverIp = serverIp;
        this.isServerConnected = true;
        
        return true;
    } catch (Exception e) {
        return false;
    }
}
```

### Sincronizzazione Stato

**Aggiornamento Automatico:**
```java
private void startShipBuildingAutoRefresh() {
    shipBuildingRefreshTimer = new Timer(true);
    shipBuildingRefreshTimer.scheduleAtFixedRate(new TimerTask() {
        @Override
        public void run() {
            refreshFullStateFromServer();
        }
    }, 5000, 10000); // Ogni 10 secondi
}
```

**Gestione Cambiamenti:**
```java
@Override
public void propertyChange(PropertyChangeEvent evt) {
    String propertyName = evt.getPropertyName();
    
    switch (propertyName) {
        case "gameStateChanged":
            handleGameStateChange(evt);
            break;
        case "playerAction":
            handlePlayerAction(evt);
            break;
        case "shipUpdated":
            handleShipUpdated(evt);
            break;
        // ... altri casi
    }
}
```

---

## Gestione degli Errori

### Tipologie di Errori

#### 1. Errori di Connessione
- **Server Non Raggiungibile**: Timeout di connessione
- **Servizio Non Disponibile**: RMI registry non trovato
- **Connessione Persa**: Interruzione durante il gioco

#### 2. Errori di Validazione
- **Campi Vuoti**: Nome partita, nickname mancanti
- **Selezioni Non Valide**: Colore, livello non selezionati
- **Posizioni Non Valide**: Componenti in posizioni non consentite

#### 3. Errori di Gioco
- **Nave Non Valida**: Connessioni mancanti o errate
- **Azioni Non Consentite**: Operazioni fuori fase
- **Stato Inconsistente**: Sincronizzazione fallita

### Gestione Errori

**Display Errori:**
```java
@Override
public void displayError(String error) {
    Platform.runLater(() -> {
        if (errorArea != null) {
            errorArea.appendText(error + "\n");
            errorScrollPane.setVisible(true);
        }
    });
}
```

**Recovery Automatico:**
- **Riconnessione**: Tentativo automatico di riconnessione
- **Refresh Stato**: Aggiornamento automatico dello stato
- **Fallback**: Modalità offline quando possibile

---

## File di Configurazione

### Risorse Immagini

**Struttura:**
```
src/main/resources/images/
├── components/           # Immagini componenti
│   ├── engine.jpg
│   ├── cabin.jpg
│   ├── cargo.jpg
│   └── battery.jpg
├── ships/               # Immagini navi
│   ├── ship1.jpg
│   └── ship2.jpg
├── cards/               # Immagini carte
│   ├── c_0.jpg
│   ├── c_1.jpg
│   └── ...
└── ui/                  # Elementi UI
    ├── buttons/
    ├── backgrounds/
    └── icons/
```

### Font e Stili

**Font Personalizzati:**
- **Distant-Galaxy.ttf**: Font principale del gioco
- **DejaVu**: Font di fallback per compatibilità

**Stili CSS:**
```css
.root {
    -fx-background-color: #1a1a1a;
    -fx-font-family: "Distant Galaxy";
}

.button {
    -fx-background-color: #333333;
    -fx-text-fill: white;
    -fx-border-color: #666666;
}
```

---

## Considerazioni Tecniche

### Performance

**Ottimizzazioni:**
- **Lazy Loading**: Caricamento immagini on-demand
- **Caching**: Memorizzazione componenti e stati
- **Aggiornamenti Incrementali**: Solo modifiche necessarie
- **Threading**: Operazioni di rete in thread separati

### Scalabilità

**Supporto Multi-Giocatore:**
- **Gestione Connessioni**: Supporto fino a 4 giocatori
- **Sincronizzazione**: Aggiornamenti in tempo reale
- **Latency**: Gestione ritardi di rete

### Manutenibilità

**Pattern Utilizzati:**
- **MVC**: Separazione logica, vista, controller
- **Observer**: Aggiornamenti automatici UI
- **Factory**: Creazione componenti dinamica
- **Strategy**: Gestione diversi livelli di gioco

---

## Troubleshooting

### Problemi Comuni

#### 1. Connessione Fallita
**Sintomi:** "Connection failed" error
**Soluzioni:**
- Verificare che il server sia in esecuzione
- Controllare l'indirizzo IP inserito
- Verificare la porta 1099 (RMI)

#### 2. Componenti Non Posizionabili
**Sintomi:** Drag & drop non funziona
**Soluzioni:**
- Verificare che il componente sia in mano
- Controllare che la posizione sia valida
- Assicurarsi che sia adiacente a un componente esistente

#### 3. Sincronizzazione Lenta
**Sintomi:** Aggiornamenti ritardati
**Soluzioni:**
- Verificare la connessione di rete
- Controllare i log per errori di comunicazione
- Riavviare l'applicazione se necessario

### Log e Debug

**Abilitazione Debug:**
```java
private void log(String message) {
    System.out.println("[GUI] " + message);
}
```

**Monitoraggio Stato:**
- **Connessione**: Stato connessione server
- **Gioco**: Fase corrente e stato
- **Componenti**: Componenti in mano e posizionati
- **Sincronizzazione**: Timestamp ultimo aggiornamento

---

## Conclusioni

La GUI di Galaxy Trucker rappresenta un sistema completo e robusto per la gestione di un gioco da tavolo complesso in ambiente digitale. L'architettura modulare e la gestione degli eventi permettono una user experience fluida e reattiva, mentre il sistema di comunicazione di rete garantisce la sincronizzazione in tempo reale tra i giocatori.

Il codice è progettato per essere estensibile e manutenibile, con chiare separazioni di responsabilità e pattern di design consolidati. La documentazione completa e la gestione degli errori rendono il sistema affidabile e facile da debuggare in caso di problemi.
