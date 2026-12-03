package datastructure.hash;

import datastructure.arrays.UnorderedArrayOptimized;

import java.util.LinkedList;
import java.util.Objects;

public class SeparateChaining<T> implements HashTable<T> {
    private record Entry<T>(String key, T value) {
    }

    private static final double LOAD_FACTOR_THRESHOLD = 0.75;
    private UnorderedArrayOptimized<LinkedList<Entry<T>>> hashArray;
    private int activeSize;

    public SeparateChaining(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        this.hashArray = new UnorderedArrayOptimized<>(capacity);
        this.activeSize = 0;
    }

    private void resize() {
        UnorderedArrayOptimized<LinkedList<Entry<T>>> oldHashArray = hashArray;
        hashArray = new UnorderedArrayOptimized<>(oldHashArray.capacity() * 2);
        activeSize = 0;

        for (int i = 0; i < oldHashArray.capacity(); i++) {
            LinkedList<Entry<T>> chain = oldHashArray.get(i);
            if (chain != null) {
                for (Entry<T> entry : chain) {
                    insert(entry.key(), entry.value());
                }
            }
        }
    }

    @Override
    public void insert(String key, T value) {
        Objects.requireNonNull(key, "Key cannot be null");
        Objects.requireNonNull(value, "Value cannot be null");

        if ((double) activeSize / hashArray.capacity() >= LOAD_FACTOR_THRESHOLD) {
            resize();
        }

        int hashIndex = this.hash(key, hashArray.capacity());
        LinkedList<Entry<T>> chain = hashArray.get(hashIndex);

        if (chain == null) {
            chain = new LinkedList<>();
            hashArray.set(hashIndex, chain);
        }

        for (Entry<T> entry : chain) {
            if (entry.key().equals(key)) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }
        }

        chain.add(new Entry<>(key, value));
        activeSize++;
    }

    @Override
    public T search(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = this.hash(key, hashArray.capacity());
        LinkedList<Entry<T>> chain = hashArray.get(hashIndex);

        if (chain != null) {
            for (Entry<T> entry : chain) {
                if (entry.key().equals(key)) {
                    return entry.value();
                }
            }
        }
        return null;
    }

    @Override
    public void delete(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = this.hash(key, hashArray.capacity());
        LinkedList<Entry<T>> chain = hashArray.get(hashIndex);

        if (chain != null && chain.removeIf(entry -> entry.key().equals(key))) {
            activeSize--;
            if (chain.isEmpty()) {
                hashArray.delete(hashIndex);
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < hashArray.capacity(); i++) {
            LinkedList<Entry<T>> chain = hashArray.get(i);
            if (chain != null) {
                sb.append("Index ").append(i).append(": ");
                for (Entry<T> entry : chain) {
                    sb.append("[").append(entry.key()).append(": ").append(entry.value()).append("] ");
                }
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}