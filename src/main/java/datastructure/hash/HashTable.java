package datastructure.hash;

public interface HashTable<T> {
    void insert(String key, T value);

    T search(String key);

    void delete(String key);

    // void toString() is renamed to String toString() to match the naming convention of the Object class in Java.

    // String toString() is removed from the interface because it is already inherited in the Object class
    // and does not need to be explicitly declared in the interface.
    String toString();

    default int hash(String key, int capacity) {
        return Math.floorMod(key.hashCode(), capacity);
    }
}