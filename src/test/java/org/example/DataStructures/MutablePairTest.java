package org.example.DataStructures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutablePairTest {
    private MutablePair<String, Integer> pair;
    private MutablePair<String, Integer> pairEqual;
    private MutablePair<String, Integer> pairDifferent;

    @BeforeEach
    void setUp() {
        pair = new MutablePair<>("test1", 42);
        pairEqual = new MutablePair<>("test1", 42);
        pairDifferent = new MutablePair<>("test2", 24);
    }

    @Test
    void getKey() {
        assertEquals("test1", pair.getKey());
        assertNotNull(pair.getKey());

    }

    @Test
    void getValue() {
        assertEquals(42, pair.getValue());
        assertNotNull(pair.getValue());
    }

    @Test
    void setValue() {
        pair.setValue(100);
        assertEquals(100, pair.getValue());

        pair.setValue(null);
        assertNull(pair.getValue());
    }

    @Test
    void testEquals() {
        assertEquals(pair, pairEqual);
        assertEquals(pairEqual, pair);

        assertNotEquals(pair, pairDifferent);

        assertNotEquals(null, pair);

        assertNotEquals("non un pair", pair);
    }

    @Test
    void testHashCode() {
        assertEquals(pair.hashCode(), pair.hashCode());

        assertEquals(pair.hashCode(), pairEqual.hashCode());

        assertNotEquals(pair.hashCode(), pairDifferent.hashCode());
    }

    @Test
    void testNullValues() {
        MutablePair<String, Integer> pairConNull = new MutablePair<>(null, null);
        assertNull(pairConNull.getKey());
        assertNull(pairConNull.getValue());
    }
}