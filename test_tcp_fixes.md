# TCP Connection Fixes - Risoluzione Problemi di Aggiornamento

## Problemi Identificati e Risolti

### 1. **PROBLEMA PRINCIPALE: Snapshot non inviati al client**
**Causa:** Nel `ClientHandler.java`, il metodo `sendGameSnapshot()` creava il JSON ma **non lo inviava mai al client**.
```java
// PRIMA (ERRATO):
public void sendGameSnapshot(String gameName, String playerNick) {
    try {
        if (manager != null && manager.getGame() != null) {
            String snapshotJson = createGameSnapshotJson(manager.getGame(), playerNick);
            // MANCAVA: out.println("SNAPSHOT:" + snapshotJson);
        }
    } catch (Exception e) {
        out.println("ERROR:Failed to send game snapshot: " + e.getMessage());
    }
}

// DOPO (CORRETTO):
public void sendGameSnapshot(String gameName, String playerNick) {
    try {
        if (manager != null && manager.getGame() != null) {
            String snapshotJson = createGameSnapshotJson(manager.getGame(), playerNick);
            out.println("SNAPSHOT:" + snapshotJson);  // ✅ AGGIUNTO
            out.flush();  // ✅ AGGIUNTO
            System.out.println("ClientHandler: Sent snapshot to " + playerNick + " - Length: " + snapshotJson.length());
        }
    } catch (Exception e) {
        out.println("ERROR:Failed to send game snapshot: " + e.getMessage());
        out.flush();  // ✅ AGGIUNTO
    }
}
```

### 2. **PROBLEMA: Mismatch nel protocollo di comunicazione**
**Causa:** Il server inviava `"SNAPSHOT:"` ma il client cercava `"GAME_SNAPSHOT:"`.
```java
// AGGIUNTO nel TCPClient.java:
} else if (message.startsWith("SNAPSHOT:")) {
    String snapshotData = message.substring("SNAPSHOT:".length()).trim();
    log("TCPClient: Received SNAPSHOT - Length: " + snapshotData.length());
    handleGameSnapshot(snapshotData);
}
```

### 3. **PROBLEMA: Mancanza di flush per invio immediato**
**Causa:** I messaggi venivano bufferizzati e non inviati immediatamente.
```java
// AGGIUNTO in tutti i metodi di notifica:
out.println("GAME_STATE:" + newStateName);
out.flush();  // ✅ AGGIUNTO

out.println("PLAYER_ACTION:" + playerNick + "|" + action + "|" + details);
out.flush();  // ✅ AGGIUNTO

out.println("SHIP_UPDATE:" + playerNick);
out.flush();  // ✅ AGGIUNTO
```

## Modifiche Apportate

### ClientHandler.java
1. **sendGameSnapshot()**: Aggiunto `out.println("SNAPSHOT:" + snapshotJson)` e `out.flush()`
2. **onGameStateChanged()**: Aggiunto `out.flush()`
3. **onPlayerAction()**: Aggiunto `out.flush()`
4. **onShipUpdated()**: Aggiunto `out.flush()`
5. **onComponentsUpdated()**: Aggiunto `out.flush()`
6. **refreshView()**: Aggiunto `out.flush()`
7. **receiveMessage()**: Aggiunto `out.flush()`
8. **receiveError()**: Aggiunto `out.flush()`
9. **REQUEST_SNAPSHOT case**: Aggiunto `out.flush()` per errori

### TCPClient.java
1. **handleServerMessage()**: Aggiunto supporto per messaggi `"SNAPSHOT:"`
2. **requestGameSnapshot()**: Aggiunto `out.flush()` e logging

## Come Testare

### 1. Avvia il Server
```bash
mvn exec:java -Dexec.mainClass="org.example.Main.ServerMain"
```

### 2. Avvia il Client TCP
```bash
mvn exec:java -Dexec.mainClass="org.example.Main.ClientMain"
```
- Scegli modalità TCP
- Connettiti a un gioco esistente o creane uno nuovo

### 3. Verifica i Messaggi di Debug
Dovresti vedere:
- **Server:** `"ClientHandler: Sent snapshot to [nickname] - Length: [numero]"`
- **Client:** `"TCPClient: Received SNAPSHOT - Length: [numero]"`
- **Client:** `"TCPClient: Requested snapshot for [nickname]"`

### 4. Test di Aggiornamento
1. Connetti due client TCP
2. Esegui azioni come `take component`, `ready`, etc.
3. Verifica che la TUI si aggiorni **immediatamente** (non più lentamente di RMI)

## Indicatori di Successo

✅ **Connessione:** Client si connette senza errori
✅ **Snapshot:** Messaggi "SNAPSHOT:" vengono ricevuti dal client
✅ **Aggiornamenti:** La TUI si aggiorna immediatamente dopo azioni
✅ **Sincronizzazione:** Lo stato del gioco è sempre aggiornato
✅ **Performance:** Velocità paragonabile a RMI

## Troubleshooting

Se hai ancora problemi:

1. **Controlla i log del server:** Cerca messaggi "ClientHandler: Sent snapshot"
2. **Controlla i log del client:** Cerca messaggi "TCPClient: Received SNAPSHOT"
3. **Verifica la connessione:** Usa `netstat -an | findstr 8080` per verificare la porta
4. **Test con script:** Usa il file di test TCP esistente

## File Modificati

- `src/main/java/org/example/Network/Client/ClientHandler.java`
- `src/main/java/org/example/Network/Client/TCPClient.java`

## Risultato Atteso

Dopo queste modifiche, la connessione TCP dovrebbe avere la stessa velocità di aggiornamento della connessione RMI, con aggiornamenti immediati della TUI dopo ogni azione del giocatore.
