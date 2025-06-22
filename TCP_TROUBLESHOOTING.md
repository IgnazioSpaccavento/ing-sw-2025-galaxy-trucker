# TCP Troubleshooting Guide

## Problemi Comuni e Soluzioni

### 1. TUI non si aggiorna dopo aver ricevuto snapshot

**Sintomi:**
- Il client riceve snapshot ma la TUI rimane statica
- Messaggi di debug mostrano che gli snapshot arrivano ma l'interfaccia non cambia

**Possibili cause:**
- Il parsing JSON non funziona correttamente
- Il gioco locale non viene sincronizzato
- Il TUIController non riceve gli aggiornamenti

**Soluzioni:**
1. **Verifica il parsing JSON:**
   ```java
   // Aggiungi questo debug nel TCPClient
   System.out.println("Raw JSON: " + snapshotData);
   String level = extractJsonValue(snapshotData, "level");
   System.out.println("Parsed level: " + level);
   ```

2. **Verifica la sincronizzazione del gioco:**
   ```java
   // Nel metodo parseAndApplySnapshot
   System.out.println("Game level before: " + localGame.getLevel());
   localGame.setLevel(Integer.parseInt(levelStr));
   System.out.println("Game level after: " + localGame.getLevel());
   ```

3. **Forza l'aggiornamento della TUI:**
   ```java
   // Nel metodo forceTUIUpdate
   tuiController.forceUpdate();
   if (tuiController.getRenderer() != null) {
       tuiController.getRenderer().render();
   }
   ```

### 2. Snapshot non arrivano al client

**Sintomi:**
- Il client si connette ma non riceve snapshot
- Nessun messaggio "SNAPSHOT RECEIVED" nei log

**Possibili cause:**
- Il server non invia snapshot
- Problemi di connessione
- Il client non è associato correttamente

**Soluzioni:**
1. **Verifica che il server invii snapshot:**
   ```java
   // Nel ClientHandler, aggiungi più debug
   System.out.println("Sending snapshot to: " + playerNick);
   System.out.println("Game state: " + game.getCurrState().stateToString());
   ```

2. **Verifica la connessione:**
   ```java
   // Nel TCPClient
   System.out.println("Socket connected: " + socket.isConnected());
   System.out.println("Socket closed: " + socket.isClosed());
   ```

3. **Verifica l'associazione del player:**
   ```java
   // Nel handlePlayerAssociation
   System.out.println("Player associated: " + nickname);
   System.out.println("Game context set: " + gameContextSet);
   ```

### 3. Parsing JSON fallisce

**Sintomi:**
- Errori "Error parsing snapshot"
- Valori null o incorretti negli snapshot

**Possibili cause:**
- Formato JSON non valido
- Pattern regex non corretti
- Caratteri speciali non gestiti

**Soluzioni:**
1. **Usa pattern regex più robusti:**
   ```java
   private static final Pattern JSON_STRING_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\"([^\"]*)\"");
   private static final Pattern JSON_NUMBER_PATTERN = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(\\d+)");
   ```

2. **Aggiungi fallback per oggetti complessi:**
   ```java
   // Nel metodo extractJsonValue, aggiungi gestione per oggetti
   if (json.charAt(startIndex) == '{') {
       // Gestisci oggetti JSON
   } else if (json.charAt(startIndex) == '[') {
       // Gestisci array JSON
   }
   ```

3. **Debug del JSON ricevuto:**
   ```java
   System.out.println("Raw JSON: " + json);
   System.out.println("JSON length: " + json.length());
   ```

### 4. Stati del gioco non sincronizzati

**Sintomi:**
- Il client mostra uno stato diverso dal server
- Azioni non disponibili quando dovrebbero esserlo

**Possibili cause:**
- Gli stati non vengono aggiornati correttamente
- Stati mock non corrispondono agli stati reali

**Soluzioni:**
1. **Verifica l'aggiornamento degli stati:**
   ```java
   // Nel updateLocalGameState
   System.out.println("Updating state to: " + stateName);
   System.out.println("Previous state: " + localGame.getCurrState().stateToString());
   ```

2. **Usa stati reali invece di mock:**
   ```java
   // Crea stati reali basati sul nome
   GameState newState = createStateFromName(stateName, localGame);
   localGame.forceUpdateGameState(newState);
   ```

### 5. Componenti non sincronizzati

**Sintomi:**
- Componenti presi non appaiono nella TUI
- Componenti prenotati non sincronizzati

**Possibili cause:**
- Parsing dei componenti fallisce
- Componenti mock non corretti
- Ship non aggiornata

**Soluzioni:**
1. **Verifica il parsing dei componenti:**
   ```java
   // Nel parsePlayerShipData
   System.out.println("Took component JSON: " + tookComponentStr);
   System.out.println("Component type: " + componentType);
   ```

2. **Verifica la sincronizzazione della ship:**
   ```java
   // Dopo aver aggiornato i componenti
   System.out.println("Ship took component: " + associatedPlayer.getShip().getTookComponent());
   System.out.println("Ship credits: " + associatedPlayer.getCredit());
   ```

## Debug Avanzato

### Abilita debug completo
```java
// Nel TCPClient, aggiungi questo flag
private static final boolean DEBUG_MODE = true;

// Poi usa questo per i messaggi di debug
if (DEBUG_MODE) {
    System.out.println("DEBUG: " + message);
}
```

### Test della connessione
Usa il file `test_tcp_connection.java` per testare la connessione:
```bash
javac test_tcp_connection.java
java TestTCPConnection localhost 8080
```

### Monitoraggio dei messaggi
Aggiungi logging dettagliato per monitorare tutti i messaggi:
```java
// Nel handleServerMessage
System.out.println("=== MESSAGE RECEIVED ===");
System.out.println("Length: " + message.length());
System.out.println("Content: " + message);
System.out.println("========================");
```

## Checklist di Verifica

Prima di segnalare un problema, verifica:

- [ ] Il server è in esecuzione e accetta connessioni
- [ ] Il client si connette correttamente
- [ ] Il player viene associato correttamente
- [ ] Gli snapshot vengono inviati dal server
- [ ] Gli snapshot vengono ricevuti dal client
- [ ] Il parsing JSON funziona
- [ ] Il gioco locale viene sincronizzato
- [ ] La TUI viene aggiornata
- [ ] Non ci sono errori nei log

## Comandi Utili

### Verifica porte in uso (Windows)
```cmd
netstat -an | findstr :8080
```

### Verifica porte in uso (Linux/Mac)
```bash
netstat -an | grep :8080
```

### Test connessione TCP
```bash
telnet localhost 8080
```

### Monitoraggio log in tempo reale
```bash
tail -f server.log
```
