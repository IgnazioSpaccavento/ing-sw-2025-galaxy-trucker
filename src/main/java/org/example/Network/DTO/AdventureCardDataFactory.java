package org.example.Network.DTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;


public class AdventureCardDataFactory {
    

    public static AdventureCardData createAdventureCardData(AdventureCard card) {
        Map<String, Object> specificData = card.createSpecificData();
        
        return new AdventureCardData(
            card.getId(),
            card.getLevel(),
            card.getClass().getSimpleName(),
            specificData
        );
    }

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