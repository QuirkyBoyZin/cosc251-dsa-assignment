package datastructure.hashtable;

public interface HashTable<T> {

    void insert(String key, T value);

    void search(String key);

    void delete(String key);

    String toString();


}
