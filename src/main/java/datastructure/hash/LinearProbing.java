package datastructure.hash;

import datastructure.arrays.UnorderedArrayOptimized;

import java.util.Objects;

public class LinearProbing<T> implements HashTable<T> {
    private static class Entry<T> {
        final String key;
        final T value;
        boolean isDeleted;

        Entry(String key, T value) {
            this.key = key;
            this.value = value;
            this.isDeleted = false;
        }

        void markDeleted() {
            this.isDeleted = true;
        }
    }

    private static final double LOAD_FACTOR_THRESHOLD = 0.5;
    private UnorderedArrayOptimized<Entry<T>> hashArray;
    private int activeSize;

    public LinearProbing(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        hashArray = new UnorderedArrayOptimized<>(capacity);
        activeSize = 0;
    }

    private void resize() {
        UnorderedArrayOptimized<Entry<T>> oldHashArray = hashArray;

        hashArray = new UnorderedArrayOptimized<>(oldHashArray.capacity() * 2);
        activeSize = 0; // reset before inserting again

        for (int i = 0; i < oldHashArray.capacity(); i++) {
            Entry<T> entry = oldHashArray.get(i);

            if (entry != null && !entry.isDeleted) {
                insert(entry.key, entry.value);
            }
        }
    }

    @Override
    public void insert(String key, T value) {
        Objects.requireNonNull(key, "Key cannot be null");
        Objects.requireNonNull(value, "Value cannot be null");

        if ((double) hashArray.size() / hashArray.capacity() >= LOAD_FACTOR_THRESHOLD) {
            resize();
        }

        int hashIndex = this.hash(key, hashArray.capacity());
        int startIndex = hashIndex;
        int firstDeletedIndex = -1;

        Entry<T> entry = new Entry<>(key, value);

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }

            if (current.isDeleted && firstDeletedIndex == -1) {
                firstDeletedIndex = hashIndex;
            }

            hashIndex = (hashIndex + 1) % hashArray.capacity();

            if (hashIndex == startIndex) {
                if (firstDeletedIndex != -1) {
                    break;
                }
                throw new IllegalStateException("Hash table is full, cannot insert new entry");
            }
        }

        int targetIndex = (firstDeletedIndex != -1) ? firstDeletedIndex : hashIndex;
        hashArray.set(targetIndex, entry);
        activeSize++;
    }

    @Override
    public T search(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = this.hash(key, hashArray.capacity());
        int startIndex = hashIndex;

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                return current.value;
            }

            hashIndex = (hashIndex + 1) % hashArray.capacity();

            if (hashIndex == startIndex) {
                break;
            }
        }
        return null;
    }

    @Override
    public void delete(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = this.hash(key, hashArray.capacity());
        int startIndex = hashIndex;

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (current.key.equals(key) && !current.isDeleted) {
                current.markDeleted();
                activeSize--;
                break;
            }

            hashIndex = (hashIndex + 1) % hashArray.capacity();

            if (hashIndex == startIndex) {
                break;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("HashTable [capacity=").append(hashArray.capacity()).append(", size=").append(activeSize).append("]:\n");

        for (int i = 0; i < hashArray.capacity(); i++) {
            Entry<T> entry = hashArray.get(i);
            sb.append("  [").append(i).append("]: ");

            if (entry == null) {
                sb.append("<empty>");
            } else if (entry.isDeleted) {
                sb.append("<deleted>");
            } else {
                sb.append(entry.key).append(" => ").append(entry.value);
            }
            sb.append("\n");
        }

        return sb.toString();
    }

    public static void main(String[] args) {
        LinearProbing<Integer> linearProbing = new LinearProbing<>(10);

        linearProbing.insert("one", 1);
        linearProbing.insert("two", 2);
        linearProbing.insert("three", 3);
        linearProbing.insert("four", 4);
        linearProbing.insert("five", 5);
        linearProbing.insert("six", 6);
        linearProbing.insert("seven", 7);
        linearProbing.insert("eight", 8);
        linearProbing.insert("nine", 9);
        linearProbing.insert("ten", 10);

        System.out.println(linearProbing);
    }
}