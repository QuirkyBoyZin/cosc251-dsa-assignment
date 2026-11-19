package datastructure.hash;

import datastructure.arrays.UnorderedArrayOptimized;

import java.util.Objects;

public class QuadraticProbing<T> implements HashTable<T> {
    private static final double LOAD_FACTOR_THRESHOLD = 0.5;
    private UnorderedArrayOptimized<Entry<T>> hashArray;
    private int activeSize;

    public QuadraticProbing(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        hashArray = new UnorderedArrayOptimized<>(isPrime(capacity) ? capacity : nextPrime(capacity));
        activeSize = 0;
    }

    private int hash(String key) {
        return Math.floorMod(key.hashCode(), hashArray.capacity());
    }

    private static int nextPrime(int n) {
        if (n < 2) return 2;

        int candidate = n + 1;
        while (!isPrime(candidate)) {
            candidate++;
        }
        return candidate;
    }

    private static boolean isPrime(int num) {
        if (num <= 1) return false;
        if (num <= 3) return true;
        if (num % 2 == 0 || num % 3 == 0) return false;

        for (int i = 5; i * i <= num; i += 6) {
            if (num % i == 0 || num % (i + 2) == 0) {
                return false;
            }
        }
        return true;
    }

    private void resize() {
        UnorderedArrayOptimized<Entry<T>> oldHashArray = hashArray;

        hashArray = new UnorderedArrayOptimized<>(nextPrime(oldHashArray.capacity() * 2));

        activeSize = 0;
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

        int hashIndex = hash(key);
        int startIndex = hashIndex;
        int firstDeletedIndex = -1;

        Entry<T> entry = new Entry<>(key, value);

        for (int i = 1; hashArray.get(hashIndex) != null; i++) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }

            if (current.isDeleted && firstDeletedIndex == -1) {
                firstDeletedIndex = hashIndex;
            }

            hashIndex = (int) ((startIndex + (long) i * i) % hashArray.capacity());

            if (i >= hashArray.capacity()) {
                if (firstDeletedIndex != -1) {
                    break;
                }
                throw new IllegalStateException("Hash table is full, cannot insert new entry");
            }
        }


        int targetIndex = (firstDeletedIndex != -1) ? firstDeletedIndex : hashIndex;
        hashArray.set(targetIndex, entry);
        activeSize++;

        if ((double) hashArray.size() / hashArray.capacity() >= LOAD_FACTOR_THRESHOLD) {
            resize();
        }
    }

    @Override
    public T search(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = hash(key);
        int startIndex = hashIndex;

        for (int i = 1; hashArray.get(hashIndex) != null; i++) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                return current.value;
            }

            hashIndex = (int) ((startIndex + (long) i * i) % hashArray.capacity());

            if (i >= hashArray.capacity()) {
                break;
            }
        }
        return null;
    }

    @Override
    public void delete(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int hashIndex = hash(key);
        int startIndex = hashIndex;

        for (int i = 1; hashArray.get(hashIndex) != null; i++) {
            Entry<T> current = hashArray.get(hashIndex);

            if (current.key.equals(key) && !current.isDeleted) {
                current.markDeleted();
                activeSize--;
                break;
            }

            hashIndex = (int) ((startIndex + (long) i * i) % hashArray.capacity());

            if (i >= hashArray.capacity()) {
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
}