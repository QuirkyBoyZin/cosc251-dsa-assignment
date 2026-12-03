package datastructure.arrays;

import java.util.Arrays;
import java.util.Objects;

public class UnorderedArrayOptimized<T> {
    private final T[] arr;
    private int size;

    @SuppressWarnings("unchecked")
    public UnorderedArrayOptimized(int capacity) {
        if (capacity < 0) {
            throw new IllegalArgumentException("Capacity cannot be negative: " + capacity);
        }
        // Allocate raw array with the given capacity
        this.arr = (T[]) new Object[capacity];
        this.size = 0;
    }

    public T get(int index) {
        checkBounds(index);
        return arr[index];
    }

    public void set(int index, T value) {
        Objects.requireNonNull(value, "Value cannot be null");
        checkBounds(index);

        if (arr[index] == null) {
            size++;
        }

        arr[index] = value;
    }

    public void delete(int index) {
        checkBounds(index);

        if (arr[index] == null) return;

        arr[index] = null;
        size--;
    }

    private void checkBounds(int index) {
        if (index < 0 || index >= arr.length) {
            throw new IndexOutOfBoundsException("Index out of bounds: " + index + ", Capacity: " + arr.length);
        }
    }

    public int size() {
        return size;
    }

    public int capacity() {
        return arr.length;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    @Override
    public String toString() {
        return Arrays.toString(arr);
    }

}