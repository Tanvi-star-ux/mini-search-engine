package com.tanvi.searchengine;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

public class MyHashMapTest
{
    @Test
    void putAndGet() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("cat", 1);
        map.put("dog", 2);
        assertEquals(1, map.get("cat"));
        assertEquals(2, map.get("dog"));
        assertNull(map.get("bird"));
        assertEquals(2, map.size());
    }

    @Test
    void overwritingAKeyKeepsSizeSame() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("cat", 1);
        map.put("cat", 99);
        assertEquals(99, map.get("cat"));
        assertEquals(1, map.size());
    }

    @Test
    void removeWorks() {
        MyHashMap<String, Integer> map = new MyHashMap<>();
        map.put("cat", 1);
        assertEquals(1, map.remove("cat"));
        assertFalse(map.containskey( "cat"));
        assertEquals(0, map.size());
        assertNull(map.remove("cat"));
    }

    @Test
    void survivesResizing() {
        MyHashMap<Integer, Integer> map = new MyHashMap<>();
        for (int i = 0; i < 5000; i++) map.put(i, i * 2);
        assertEquals(5000, map.size());
        for (int i = 0; i < 5000; i++) assertEquals(i * 2, map.get(i));
    }

    @Test
    void matchesJavaHashMapOnRandomData() {
        MyHashMap<Integer, Integer> mine = new MyHashMap<>();
        HashMap<Integer, Integer> java = new HashMap<>();
        Random rnd = new Random(42);

        for (int i = 0; i < 100_000; i++) {
            int key = rnd.nextInt(50_000);
            int value = rnd.nextInt();
            mine.put(key, value);
            java.put(key, value);
        }

        assertEquals(java.size(), mine.size());
        for (int key : java.keySet()) {
            assertEquals(java.get(key), mine.get(key));
        }
    }
}
