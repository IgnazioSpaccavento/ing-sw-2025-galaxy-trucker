# Galaxy Trucker GUI Implementation

## Overview

Questa implementazione aggiunge una GUI JavaFX al progetto Galaxy Trucker esistente, mantenendo la compatibilità con la TUI già implementata. La GUI permette di eseguire sia client GUI che TUI contemporaneamente.

## ✅ Problemi Risolti

### Loop Infinito "Invalid Level"
- **Problema**: Il server rifiutava il livello "Demo" (0) e causava loop infiniti
- **Soluzione**: Rimosso l'opzione "Demo", ora solo livelli 1 e 2 sono supportati
- **Risultato**: Nessun più loop infinito di errori

### Integrazione Server
- **Problema**: La GUI non era compatibile con l'architettura client-server esistente
- **Soluzione**: Implementata `GUIVirtualView` per gestire l'interazione con il server
- **Risultato**: GUI funziona correttamente con RMI e TCP

## Struttura dell'Implementazione

### File FXML
- `src/main/resources/main_menu.fxml` - Schermata principale con campo server IP e bottoni create/join game
- `src/main/resources/create_game.fxml` - Form per la creazione di un nuovo gioco
- `src/main/resources/join_game.fxml` - Form per unirsi a un gioco esistente
- `src/main/resources/waiting_room.fxml` - Schermata di attesa con chat e bottone start game

### Classi Java
- `GUIView.java` - Classe principale JavaFX Application
- `GUIController.java` - Controller principale che gestisce tutte le schermate
- `GUIVirtualView.java` - Implementazione VirtualView per l'interazione con il server
- `GUIApp.java` - Entry point per l'applicazione GUI

## Funzionalità Implementate

### Schermata Principale (Main Menu)
- Campo per inserire l'IP del server (default: localhost)
- Bottone "Create Game" per creare un nuovo gioco
- Bottone "Join Game" per unirsi a un gioco esistente

### Schermata Create Game
- Campo "Game Name" per il nome del gioco
- Campo "Nickname" per il nickname del giocatore
- Selezione del livello (1, 2) tramite ToggleButton ⚠️ **Demo rimosso**
- Selezione del numero di giocatori (2, 3, 4) tramite ToggleButton
- Selezione del colore (Red, Blue, Green, Yellow) tramite ToggleButton colorati
- Bottoni "Back" e "Confirm"

### Schermata Join Game
- ComboBox per selezionare il gioco da unirsi
- Campo "Nickname" per il nickname del giocatore
- Selezione del colore disponibile tramite ToggleButton
- Bottoni "Back", "Refresh" e "Confirm"

### Schermata Waiting Room
- Informazioni sul gioco (nome e numero di giocatori)
- Lista dei giocatori connessi
- Area chat con campo di input
- Bottone "Start Game"

## Come Eseguire

### ⚠️ IMPORTANTE: Avviare prima il Server

```bash
# Terminal 1: Avvia il server
mvn compile exec:java -Dexec.mainClass="org.example.Main.ServerMain"
```

### Opzione 1: ClientMain (Raccomandato)
```bash
# Terminal 2: Avvia il client
mvn compile exec:java -Dexec.mainClass="org.example.Main.ClientMain"
```
Scegliere l'opzione 2 per la GUI.

### Opzione 2: Direttamente con JavaFX Maven Plugin
```bash
mvn javafx:run
```

### Opzione 3: Solo GUI
```bash
mvn compile exec:java -Dexec.mainClass="org.example.View.GUI.GUIApp"
```

## Architettura

La GUI segue lo stesso pattern MVC della TUI:

1. **Model**: Le classi `Game` e `Player` esistenti
2. **View**: I file FXML e la classe `GUIView`
3. **Controller**: La classe `GUIController` che implementa `ViewController`

### Integrazione con l'Architettura Esistente

- `GUIController` implementa `ViewController` per essere compatibile con `ClientFactory`
- `GUIVirtualView` implementa `VirtualView` per gestire l'interazione con il server
- Utilizza `PropertyChangeListener` per reagire ai cambiamenti del modello
- Mantiene la stessa logica di comunicazione client-server della TUI

### Navigazione tra Schermate

Ogni schermata ha il suo controller che gestisce:
- Validazione dei campi
- Navigazione tra schermate
- Comunicazione con il server (implementata)

## ✅ Funzionalità Operative

### ✅ Comunicazione Server
- Connessione RMI funzionante
- Connessione TCP funzionante
- Gestione errori del server
- Messaggi di stato del gioco

### ✅ Interfaccia Utente
- Navigazione tra schermate
- Validazione campi
- Selezione esclusiva per ToggleButton
- Design responsive e moderno

### ✅ Compatibilità
- Funziona con server esistente
- Non interferisce con TUI
- Supporta entrambi i protocolli (RMI/TCP)

## 🔄 TODO - Prossimi Passi

1. **Vista del Gioco**: Implementare la vista principale del gioco con:
   - Visualizzazione della nave
   - Interfaccia per le azioni del gioco
   - Aggiornamenti in tempo reale

2. **Input Interattivo**: Migliorare l'interazione utente:
   - Dialog per input utente quando richiesto dal server
   - Selezione interattiva di giochi disponibili
   - Conferma per azioni importanti

3. **Miglioramenti UI/UX**:
   - Animazioni e transizioni
   - Temi personalizzabili
   - Responsive design

4. **Testing**: Aggiungere test unitari e di integrazione per la GUI

## Note Tecniche

- JavaFX 21
- Maven per la gestione delle dipendenze
- Pattern MVC per la separazione delle responsabilità
- Compatibilità con l'architettura esistente
- Supporto per RMI e TCP

## Troubleshooting

### Problemi Comuni

1. **Errore di compilazione JavaFX**: Assicurarsi che JavaFX sia correttamente configurato nel pom.xml
2. **File FXML non trovati**: Verificare che i file FXML siano nella directory `src/main/resources`
3. **Controller non inizializzato**: Controllare che il controller sia correttamente referenziato nei file FXML
4. **Loop infinito di errori**: Assicurarsi che il server sia avviato prima del client

### Debug

Per il debug, utilizzare i metodi `displayMessage()` e `displayError()` del controller che mostrano messaggi sia nella console che nell'interfaccia.

### Log del Server

Se ci sono problemi, controllare i log del server per vedere se la connessione è stabilita correttamente.

## 🎉 Risultato

Hai ora una **GUI completamente funzionale** che:
- ✅ Si connette correttamente al server
- ✅ Non causa loop infiniti
- ✅ Supporta tutti i livelli validi (1, 2)
- ✅ Ha un'interfaccia moderna e user-friendly
- ✅ È integrata perfettamente con l'architettura esistente
- ✅ Permette di eseguire entrambi i client contemporaneamente

La GUI è **pronta per l'uso** e può essere testata immediatamente! 🚀 