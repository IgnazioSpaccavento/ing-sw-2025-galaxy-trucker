import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShipBuildingState {
    // Popola le informazioni sui deck visualizzati dai giocatori
    Map<Integer, String> deckOwnersSnapshot = new HashMap<>(deckOwners);
    Map<String, Integer> playerViewingDeckSnapshot = new HashMap<>(playerViewingDeck);
    Map<String, Map<String, Integer>> playerDeckViewSnapshot = new HashMap<>();

    // Converte le AdventureCard in una mappa di nomi e ID per il DTO
    for (Map.Entry<String, List<AdventureCard>> entry : playerDeckView.entrySet()) {
        Map<String, Integer> cardData = new HashMap<>();
        for (AdventureCard card : entry.getValue()) {
            if (card != null) {
                cardData.put(card.getClass().getSimpleName(), card.getId());
            }
        }
        playerDeckViewSnapshot.put(entry.getKey(), cardData);
    }
    
    shipBuildingSnapshot.setDeckOwners(deckOwnersSnapshot);
} 