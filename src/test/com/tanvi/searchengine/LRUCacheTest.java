package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class LRUCacheTest
{
    @Test
    void storesAndReturnsValues() {
        LRUCache<String, Integer> c = new LRUCache<>(2);
        c.put("a", 1);
        assertEquals(1, c.get("a"));
        assertNull(c.get("zzz"));
    }

    @Test
    void evictsLeastRecentlyUsed() {
        LRUCache<String, Integer> c = new LRUCache<>(2);
        c.put("a", 1);
        c.put("b", 2);
        c.put("c", 3);               // "a" is the oldest, so it goes
        assertNull(c.get("a"));
        assertEquals(2, c.get("b"));
        assertEquals(3, c.get("c"));
    }

    @Test
    void getRefreshesRecentUse() {
        LRUCache<String, Integer> c = new LRUCache<>(2);
        c.put("a", 1);
        c.put("b", 2);
        c.get("a");                  // "a" is now newest, "b" is oldest
        c.put("c", 3);
        assertNull(c.get("b"));
        assertEquals(1, c.get("a"));
    }

    @Test
    void updatingExistingKeyDoesNotGrow() {
        LRUCache<String, Integer> c = new LRUCache<>(2);
        c.put("a", 1);
        c.put("a", 99);
        assertEquals(99, c.get("a"));
        assertEquals(1, c.size());
    }

    @Test
    void neverExceedsCapacity() {
        LRUCache<Integer, Integer> c = new LRUCache<>(100);
        for (int i = 0; i < 1000; i++) c.put(i, i);
        assertEquals(100, c.size());
        assertNull(c.get(0));
        assertEquals(999, c.get(999));
    }
}
