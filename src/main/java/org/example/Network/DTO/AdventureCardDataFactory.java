package org.example.Network.DTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;

/**
 * Factory class for creating AdventureCardData objects.
 * This class provides static methods to convert AdventureCard objects
 * into AdventureCardData objects usable for network data transmission.
 * 
 * <p>The factory handles the conversion of single adventure cards and lists
 * of cards, ensuring proper serialization of each card's specific data.</p>
 * 
 * @version 1.0
 * @since 1.0
 */
public class AdventureCardDataFactory {
    
    /**
     * Creates an AdventureCardData object from an AdventureCard object.
     * 
     * <p>This method extracts all necessary data from the adventure card,
     * including specific data obtained through the createSpecificData()
     * method of the original card.</p>
     * 
     * @param card the adventure card to convert, must not be null
     * @return a new AdventureCardData object containing all the card's data
     * @throws IllegalArgumentException if card is null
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
     * Creates a list of AdventureCardData objects from a list of AdventureCard objects.
     * 
     * <p>This method converts each card in the original list into a corresponding
     * AdventureCardData object. If the input list is null, an empty list
     * is returned.</p>
     * 
     * @param cards the list of adventure cards to convert, can be null
     * @return a list of AdventureCardData objects, never null (empty list if input is null)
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