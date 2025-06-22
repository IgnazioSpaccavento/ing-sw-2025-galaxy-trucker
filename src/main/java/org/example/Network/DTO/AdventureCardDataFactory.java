package org.example.Network.DTO;

import org.example.AdventureCard.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Factory per convertire le AdventureCard in AdventureCardData DTO
 */
public class AdventureCardDataFactory {
    
    /**
     * Converte un oggetto AdventureCard in AdventureCardData
     */
    public static AdventureCardData createAdventureCardData(AdventureCard card) {
        Map<String, Object> specificData = card.createSpecificData();
        
        return new AdventureCardData(
            card.getId(),
            card.getLevel(),
            card.getClass().getSimpleName(),
            specificData
        );
    }
    
    /**
     * Converte una lista di AdventureCard in una lista di AdventureCardData
     */
    public static List<AdventureCardData> createAdventureCardDataList(List<AdventureCard> cards) {
        if (cards == null) {
            return new ArrayList<>();
        }
        
        List<AdventureCardData> cardDataList = new ArrayList<>();
        for (AdventureCard card : cards) {
            cardDataList.add(createAdventureCardData(card));
        }
        return cardDataList;
    }
} 