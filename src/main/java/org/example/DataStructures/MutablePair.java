package org.example.DataStructures;

import java.util.*;
import java.io.Serializable;

public class MutablePair<K, V> implements Serializable {
    private static final long serialVersionUID = 1L;
    private final K key;
    private V value;

    public MutablePair(K key, V value) {
        this.key = key;
        this.value = value;
    }

    public K getKey() {
        return key;
    }

    public V getValue() {
        return value;
    }

    public void setValue(V value) {
        this.value = value;
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == this)
            return true;
        if (obj == null || getClass() != obj.getClass())
            return false;

        MutablePair<?, ?> aux = (MutablePair<?, ?>) obj;

        return Objects.equals(this.key, aux.key) && Objects.equals(this.value, aux.value);
    }

    @Override
    public int hashCode() {
        return Objects.hash(key, value);
    }
}
