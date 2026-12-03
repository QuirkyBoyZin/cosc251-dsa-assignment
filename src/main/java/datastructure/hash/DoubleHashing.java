package datastructure.hash;

import datastructure.arrays.UnorderedArrayOptimized;

import java.math.BigInteger;
import java.util.Objects;

public class DoubleHashing<T> implements HashTable<T> {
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
    private int smallerPrime;

    public DoubleHashing(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be greater than 0");
        }
        // Ensure prime capacity >= 3 so smallerPrime < capacity is always >= 2
        int primeCapacity = nextPrime(Math.max(3, capacity));
        this.hashArray = new UnorderedArrayOptimized<>(primeCapacity);
        this.smallerPrime = previousPrime(primeCapacity);
        this.activeSize = 0;
    }

    private int nextPrime(long n) {
        BigInteger value = BigInteger.valueOf(n);
        if (value.isProbablePrime(100)) {
            return value.intValueExact();
        }
        return value.nextProbablePrime().intValueExact();
    }

    private int previousPrime(int n) {
        int candidate = n - 1;
        while (candidate > 2 && !BigInteger.valueOf(candidate).isProbablePrime(100)) {
            candidate--;
        }
        return Math.max(2, candidate);
    }

    /**
     * Secondary hash function returning a step size in [1, smallerPrime].
     * Guaranteed coprime to the prime table capacity.
     */
    private int computeStepSize(String key) {
        int rem = Math.floorMod(key.hashCode(), smallerPrime);
        return smallerPrime - rem;
    }

    private void resize() {
        UnorderedArrayOptimized<Entry<T>> oldHashArray = hashArray;
        int newCapacity = nextPrime(oldHashArray.capacity() * 2L);
        hashArray = new UnorderedArrayOptimized<>(newCapacity);
        smallerPrime = previousPrime(newCapacity);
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

        if ((double) hashArray.size() / hashArray.capacity() >= LOAD_FACTOR_THRESHOLD) {
            resize();
        }

        int capacity = hashArray.capacity();
        int hashIndex = this.hash(key, capacity);
        int startIndex = hashIndex;
        int stepSize = computeStepSize(key);
        int firstDeletedIndex = -1;

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                throw new IllegalArgumentException("Duplicate key: " + key);
            }

            if (current.isDeleted && firstDeletedIndex == -1) {
                firstDeletedIndex = hashIndex;
            }

            hashIndex = (hashIndex + stepSize) % capacity;

            if (hashIndex == startIndex) {
                if (firstDeletedIndex != -1) {
                    break;
                }
                throw new IllegalStateException("Hash table is full, cannot insert new entry");
            }
        }

        int targetIndex = (firstDeletedIndex != -1) ? firstDeletedIndex : hashIndex;
        hashArray.set(targetIndex, new Entry<>(key, value));
        activeSize++;
    }

    @Override
    public T search(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int capacity = hashArray.capacity();
        int hashIndex = this.hash(key, capacity);
        int startIndex = hashIndex;
        int stepSize = computeStepSize(key);

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                return current.value;
            }

            hashIndex = (hashIndex + stepSize) % capacity;

            if (hashIndex == startIndex) {
                break;
            }
        }
        return null;
    }

    @Override
    public void delete(String key) {
        Objects.requireNonNull(key, "Key cannot be null");

        int capacity = hashArray.capacity();
        int hashIndex = this.hash(key, capacity);
        int startIndex = hashIndex;
        int stepSize = computeStepSize(key);

        while (hashArray.get(hashIndex) != null) {
            Entry<T> current = hashArray.get(hashIndex);

            if (!current.isDeleted && current.key.equals(key)) {
                current.markDeleted();
                activeSize--;
                break;
            }

            hashIndex = (hashIndex + stepSize) % capacity;

            if (hashIndex == startIndex) {
                break;
            }
        }
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("DoubleHashing [capacity=").append(hashArray.capacity())
                .append(", size=").append(activeSize).append("]:\n");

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