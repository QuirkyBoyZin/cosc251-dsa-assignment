package datastructure.hash;

class Entry<T> {
    final String key;
    final T value;

    Entry(String key, T value) {
        this.key = key;
        this.value = value;
    }
}