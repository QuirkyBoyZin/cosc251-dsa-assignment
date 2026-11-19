package datastructure.hash;

class Entry<T> {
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