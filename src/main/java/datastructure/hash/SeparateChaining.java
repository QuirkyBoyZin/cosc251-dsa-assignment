package datastructure.hash;

import datastructure.arrays.UnorderedArrayOptimized;

import java.util.LinkedList;

public class SeparateChaining<T> implements HashTable<T> {
    private record Entry<T>(String key, T value) {
    }

    private static final double LOAD_FACTOR_THRESHOLD = 0.75;
    private UnorderedArrayOptimized<LinkedList<Entry<T>>> hashArray;

    private void resize() {
        UnorderedArrayOptimized<LinkedList<Entry<T>>> oldHashArray = hashArray;
        hashArray = new UnorderedArrayOptimized<>(oldHashArray.capacity() * 2);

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
        if ((double) hashArray.size() / hashArray.capacity() >= LOAD_FACTOR_THRESHOLD) {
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
    }

    @Override
    public T search(String key) {
        int hashIndex = this.hash(key, hashArray.capacity());
        LinkedList<Entry<T>> chain = hashArray.get(hashIndex);

        for (Entry<T> entry : chain) {
            if (entry.key().equals(key)) {
                return entry.value();
            }
        }
        return null;
    }

    @Override
    public void delete(String key) {
        int hashIndex = this.hash(key, hashArray.capacity());
        LinkedList<Entry<T>> chain = hashArray.get(hashIndex);

        if (chain != null) {
            chain.removeIf(entry -> entry.key().equals(key));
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
