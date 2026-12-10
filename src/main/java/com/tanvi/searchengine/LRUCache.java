package com.tanvi.searchengine;

public class LRUCache<k,v>
{
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev, next;

        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }

    private final int capacity;
    private final MyHashMap<k, Node<k, v>> map = new MyHashMap<>();
    private final Node<k, v> head = new Node<>(null, null);   // dummy: newest is right after it
    private final Node<k, v> tail = new Node<>(null, null);   // dummy: oldest is right before it

    public LRUCache(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    public v get(k key) {
        Node<k, v> node = map.get(key);
        if (node == null) return null;      // cache miss
        unlink(node);                       // used just now: move to the front
        addFirst(node);
        return node.value;
    }

    public void put(k key, v value) {
        Node<k, v> node = map.get(key);
        if (node != null) {                 // already cached: update and refresh
            node.value = value;
            unlink(node);
            addFirst(node);
            return;
        }
        if (map.size() == capacity) {       // full: evict the oldest
            Node<k, v> oldest = tail.prev;
            unlink(oldest);
            map.remove(oldest.key);
        }
        node = new Node<>(key, value);
        map.put(key, node);
        addFirst(node);
    }

    public int size() {
        return map.size();
    }

    private void unlink(Node<k,v> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private void addFirst(Node<k,v> node) {
        node.next = head.next;
        node.prev = head;
        head.next.prev = node;
        head.next = node;
    }
}
