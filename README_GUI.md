# Galaxy Trucker GUI - Guida Completa

## Panoramica

La GUI (Graphical User Interface) di Galaxy Trucker è un'interfaccia grafica moderna sviluppata in JavaFX che permette ai giocatori di interagire con il gioco attraverso un'interfaccia intuitiva e visivamente accattivante. La GUI sostituisce l'interfaccia testuale (TUI) fornendo un'esperienza utente più ricca e interattiva.

## Architettura della GUI

### Componenti Principali

#### 1. **GUIView** (`src/main/java/org/example/View/GUI/GUIView.java`)
- **Ruolo**: Classe principale dell'applicazione JavaFX
- **Funzioni**:
  - Estende `Application` per essere l'applicazione JavaFX principale
  - Gestisce l'inizializzazione della GUI
  - Carica la schermata principale (main menu)
  - Configura il controller principale
  - Gestisce il ciclo di vita dell'applicazione

#### 2. **GUIController** (`src/main/java/org/example/View/GUI/GUIController.java`)
- **Ruolo**: Controller principale che gestisce tutta la logica della GUI
- **Interfacce implementate**:
  - `ViewController`: Per compatibilità con l'architettura esistente
  - `PropertyChangeListener`: Per ricevere aggiornamenti dal modello del gioco
- **Funzioni principali**:
  - Gestione delle schermate (scene management)
  - Event handling per tutti i controlli UI
  - Validazione dei dati inseriti dall'utente
  - Comunicazione con il server attraverso i metodi ViewController
  - Aggiornamento della vista in tempo reale

#### 3. **GUIVirtualView** (`src/main/java/org/example/View/GUI/GUIVirtualView.java`)
- **Ruolo**: Adapter tra la GUI e il server
- **Funzioni**:
  - Implementa l'interfaccia `VirtualView` per la comunicazione RMI/TCP
  - Fornisce valori predefiniti per evitare loop infiniti
  - Gestisce le richieste del server in modo asincrono

### Struttura dei File FXML

La GUI utilizza file FXML per definire il layout delle interfacce:

#### 1. **main_menu.fxml**
- **Schermata**: Menu principale
- **Elementi principali**:
  - Campo per inserire l'IP del server
  - Bottone "Create Game"
  - Bottone "Join Game"
  - Area messaggi (nascosta di default)

#### 2. **create_game.fxml**
- **Schermata**: Creazione di una nuova partita
- **Elementi principali**:
  - Campo nome gioco
  - Campo nickname
  - Selezione livello (1 o 2)
  - Selezione numero giocatori (2, 3, o 4)
  - Selezione colore (Rosso, Blu, Verde, Giallo)
  - Bottoni di conferma e ritorno

#### 3. **join_game.fxml**
- **Schermata**: Unirsi a una partita esistente
- **Elementi principali**:
  - ComboBox per selezionare il gioco
  - Campo nickname
  - Selezione colore
  - Bottone refresh per aggiornare la lista
  - Bottoni di conferma e ritorno

#### 4. **waiting_room.fxml**
- **Schermata**: Sala d'attesa
- **Elementi principali**:
  - Informazioni sul gioco (nome e numero giocatori)
  - Lista dei giocatori connessi
  - Area chat
  - Bottone per avviare il gioco

## Flusso di Utilizzo

### 1. Avvio dell'Applicazione

```java
// Il client viene avviato tramite ClientMain
public static void main(String[] args) {
    // L'utente sceglie l'interfaccia (1=TUI, 2=GUI)
    // L'utente sceglie il protocollo (1=RMI, 2=TCP)
    
    if (useGUI) {
        // Avvia la GUI in un thread separato
        Thread guiThread = new Thread(() -> GUIView.launchGUI(args));
        guiThread.setDaemon(true);
        guiThread.start();
    }
}
```

### 2. Inizializzazione della GUI

```java
@Override
public void start(Stage primaryStage) throws Exception {
    // Carica il file FXML del menu principale
    FXMLLoader loader = new FXMLLoader(getClass().getResource("/main_menu.fxml"));
    Parent root = loader.load();
    
    // Ottiene il controller
    controller = loader.getController();
    controller.setPrimaryStage(primaryStage);
    
    // Configura la scena
    Scene scene = new Scene(root, 600, 500);
    primaryStage.setTitle("Galaxy Trucker - Main Menu");
    primaryStage.setScene(scene);
    primaryStage.show();
}
```

### 3. Gestione delle Schermate

Il controller gestisce la navigazione tra le schermate:

```java
public void showMainMenu() {
    // Carica main_menu.fxml
    // Configura la scena
    // Aggiorna il titolo della finestra
}

public void showCreateGame() {
    // Carica create_game.fxml
    // Configura la scena
    // Aggiorna il titolo della finestra
}

public void showJoinGame() {
    // Carica join_game.fxml
    // Configura la scena
    // Aggiorna la lista dei giochi disponibili
}

public void showWaitingRoom() {
    // Carica waiting_room.fxml
    // Configura la scena
    // Aggiorna le informazioni della sala d'attesa
}
```

### 4. Gestione degli Eventi

#### Eventi del Menu Principale
- **handleCreateGame()**: Avvia il processo di creazione gioco
- **handleJoinGame()**: Avvia il processo di join gioco

#### Eventi della Creazione Gioco
- **handleConfirmCreate()**: Valida i campi e conferma la creazione
- **handleBackToMain()**: Torna al menu principale

#### Eventi del Join Gioco
- **handleConfirmJoin()**: Valida i campi e conferma il join
- **handleRefreshGames()**: Aggiorna la lista dei giochi disponibili
- **handleBackToMain()**: Torna al menu principale

#### Eventi della Sala d'Attesa
- **handleStartGame()**: Avvia la partita
- **handleSendChat()**: Invia un messaggio nella chat

### 5. Validazione dei Dati

Il controller include metodi di validazione per assicurare che tutti i campi richiesti siano compilati:

```java
private boolean validateCreateGameFields() {
    // Verifica che il nome del gioco non sia vuoto
    // Verifica che il nickname non sia vuoto
    // Verifica che sia selezionato un livello
    // Verifica che sia selezionato il numero di giocatori
    // Verifica che sia selezionato un colore
}

private boolean validateJoinGameFields() {
    // Verifica che sia selezionato un gioco
    // Verifica che il nickname non sia vuoto
    // Verifica che sia selezionato un colore
}
```

## Comunicazione con il Server

### Integrazione con l'Architettura Esistente

La GUI si integra perfettamente con l'architettura esistente attraverso:

#### 1. **Implementazione di ViewController**
```java
public class GUIController implements ViewController, PropertyChangeListener {
    // Implementa tutti i metodi richiesti da ViewController
    // Permette al server di comunicare con la GUI
}
```

#### 2. **Metodi di Input/Output**
```java
@Override
public String getUserInput(String prompt) {
    // Mostra un dialog per l'input dell'utente
    // Attende la risposta dell'utente
    // Ritorna il valore inserito
}

@Override
public int selectFromOptions(String prompt, List<String> options) {
    // Mostra un dialog con opzioni multiple
    // Permette all'utente di selezionare un'opzione
    // Ritorna l'indice dell'opzione selezionata
}

@Override
public void displayMessage(String message) {
    // Mostra il messaggio nell'area messaggi
    // Aggiorna l'UI nel thread JavaFX
}

@Override
public void displayError(String error) {
    // Mostra l'errore nell'area messaggi
    // Mostra un alert di errore
    // Aggiorna l'UI nel thread JavaFX
}
```

### Gestione degli Aggiornamenti del Gioco

Il controller implementa `PropertyChangeListener` per ricevere aggiornamenti in tempo reale:

```java
@Override
public void propertyChange(PropertyChangeEvent evt) {
    String propertyName = evt.getPropertyName();
    
    switch (propertyName) {
        case "gameState":
            // Aggiorna lo stato del gioco
            break;
        case "tuiMessage":
            // Mostra messaggi dal server
            break;
        case "playerAction":
            // Gestisce azioni dei giocatori
            break;
        case "shipUpdated":
            // Aggiorna informazioni sulla nave
            break;
        case "componentsUpdated":
            // Aggiorna componenti disponibili
            break;
    }
}
```

## Caratteristiche Tecniche

### 1. **Thread Safety**
- Tutti gli aggiornamenti dell'UI vengono eseguiti nel thread JavaFX usando `Platform.runLater()`
- La comunicazione con il server avviene in thread separati
- Utilizzo di `CountDownLatch` per sincronizzare input asincroni

### 2. **Gestione degli Errori**
- Try-catch completi per tutte le operazioni critiche
- Messaggi di errore user-friendly
- Fallback per valori predefiniti in caso di errori

### 3. **Responsive Design**
- Layout flessibile che si adatta alle dimensioni della finestra
- Controlli ben dimensionati e spaziati
- Colori e stili consistenti

### 4. **Accessibilità**
- Label descrittive per tutti i controlli
- Navigazione tramite tastiera
- Messaggi di errore chiari e informativi

## Configurazione e Personalizzazione

### Stili CSS
La GUI utilizza stili CSS inline per un aspetto moderno:
- Colore di sfondo: `#1a1a2e` (blu scuro)
- Colore secondario: `#16213e` (blu medio)
- Testo bianco per massimo contrasto
- Bottoni colorati per i colori dei giocatori

### Dimensioni delle Finestre
- **Menu principale**: 600x500 pixel
- **Creazione gioco**: 600x700 pixel
- **Join gioco**: 600x500 pixel
- **Sala d'attesa**: 600x700 pixel

### Configurazione del Server
- **IP predefinito**: localhost
- **Porta RMI**: 1099
- **Porta TCP**: 1352

## Limitazioni e TODO

### Funzionalità Non Ancora Implementate
1. **Vista del gioco**: La schermata di gioco vera e propria non è ancora implementata
2. **Chat funzionante**: La chat è solo visiva, non invia messaggi al server
3. **Aggiornamento dinamico**: La lista dei giochi disponibili non si aggiorna automaticamente
4. **Gestione disconnessioni**: Non gestisce completamente le disconnessioni dal server

### Miglioramenti Futuri
1. **Animazioni**: Aggiungere animazioni per le transizioni tra schermate
2. **Suoni**: Aggiungere effetti sonori per le azioni
3. **Temi**: Permettere la personalizzazione dei colori
4. **Accessibilità avanzata**: Supporto per screen reader e navigazione completa da tastiera

## Troubleshooting

### Problemi Comuni

#### 1. **GUI non si avvia**
- Verificare che JavaFX sia nel classpath
- Controllare che i file FXML siano nella directory resources
- Verificare che il server sia in esecuzione

#### 2. **Connessione al server fallisce**
- Verificare l'IP del server
- Controllare che le porte siano aperte
- Verificare che il server supporti il protocollo scelto (RMI/TCP)

#### 3. **Errori di validazione**
- Assicurarsi che tutti i campi obbligatori siano compilati
- Verificare che i valori inseriti siano validi
- Controllare che non ci siano caratteri speciali non supportati

#### 4. **Problemi di performance**
- Chiudere altre applicazioni JavaFX
- Verificare la memoria disponibile
- Controllare la connessione di rete

## Conclusione

La GUI di Galaxy Trucker rappresenta un'interfaccia moderna e user-friendly che mantiene la compatibilità con l'architettura esistente del gioco. Attraverso l'uso di JavaFX e FXML, fornisce un'esperienza utente ricca e interattiva, pur mantenendo la robustezza e l'affidabilità del sistema originale.

La modularità del design permette facilmente l'aggiunta di nuove funzionalità e il miglioramento dell'esperienza utente, rendendo la GUI una base solida per lo sviluppo futuro del gioco. 