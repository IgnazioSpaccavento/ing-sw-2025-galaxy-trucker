package org.example.DataStructures;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MutablePairTest {

    private MutablePair<String, Integer> pair;
    private MutablePair<String, Integer> pairUguale;
    private MutablePair<String, Integer> pairDiverso;

    @BeforeEach
    void setUp() {
        pair = new MutablePair<>("test1", 42);
        pairUguale = new MutablePair<>("test1", 42);
        pairDiverso = new MutablePair<>("test2", 24);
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
        assertTrue(pair.equals(pair));

        assertTrue(pair.equals(pairUguale));
        assertTrue(pairUguale.equals(pair));

        assertFalse(pair.equals(pairDiverso));

        assertFalse(pair.equals(null));

        assertFalse(pair.equals("non un pair"));
    }

    @Test
    void testHashCode() {
        assertEquals(pair.hashCode(), pair.hashCode());

        assertEquals(pair.hashCode(), pairUguale.hashCode());

        assertNotEquals(pair.hashCode(), pairDiverso.hashCode());
    }

    @Test
    void testNullValues() {
        MutablePair<String, Integer> pairConNull = new MutablePair<>(null, null);
        assertNull(pairConNull.getKey());
        assertNull(pairConNull.getValue());
    }
}