package org.example.DataStructures;

import java.io.Serializable;
import java.util.Objects;

/**
 * A generic mutable pair class that stores a key-value pair.
 * The key is immutable while the value can be modified after creation.
 * This class implements Serializable for object persistence.
 * 
 * @param <K> the type of the key
 * @param <V> the type of the value
 */
public class MutablePair<K, V> implements Serializable {
    /** Serialization version identifier */
    private static final long serialVersionUID = 1L;
    /** The immutable key of the pair */
    private final K key;
    /** The mutable value of the pair */
    private V value;

    /**
     * Constructs a new MutablePair with the specified key and value.
     * 
     * @param key the key for this pair (cannot be changed after creation)
     * @param value the initial value for this pair
     */
    public MutablePair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    /**
     * Returns the key of this pair.
     * 
     * @return the key
     */
    public K getKey() {
        return key;
    }

    /**
     * Returns the current value of this pair.
     * 
     * @return the current value
     */
    public V getValue() {
        return value;
    }

    /**
     * Sets a new value for this pair.
     * 
     * @param value the new value to set
     */
    public void setValue(V value) {
        this.value = value;
    }

    /**
     * Compares this pair with another object for equality.
     * Two pairs are considered equal if both their keys and values are equal.
     * 
     * @param obj the object to compare with
     * @return true if the objects are equal, false otherwise
     */
    @Override
    public boolean equals(Object obj) {
        if (obj == this)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;

        MutablePair<?, ?> aux = (MutablePair<?, ?>) obj;

        return Objects.equals(this.key, aux.key) && Objects.equals(this.value, aux.value);
    }

    /**
     * Returns a hash code for this pair based on both key and value.
     * 
     * @return the hash code for this pair
     */
    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }
}
