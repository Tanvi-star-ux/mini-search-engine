package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
public class TrieTest
{
    private Trie build() {
        Trie t = new Trie();
        t.insert("government", 10);
        t.insert("governor", 3);
        t.insert("gov", 1);
        t.insert("goal", 7);
        t.insert("cat", 5);
        return t;
    }

    @Test
    void suggestsByFrequency() {
        List<Trie.Suggestion> s = build().suggest("go", 5);
        assertEquals(4, s.size());
        assertEquals("government", s.get(0).word);
        assertEquals("goal", s.get(1).word);
        assertEquals("governor", s.get(2).word);
        assertEquals("gov", s.get(3).word);
    }

    @Test
    void respectsLimit() {
        List<Trie.Suggestion> s = build().suggest("gov", 2);
        assertEquals(2, s.size());
        assertEquals("government", s.get(0).word);
        assertEquals("governor", s.get(1).word);
    }

    @Test
    void unknownPrefixGivesEmpty() {
        assertTrue(build().suggest("xyz", 5).isEmpty());
    }

    @Test
    void prefixIsCaseInsensitive() {
        assertEquals("cat", build().suggest("CA", 5).get(0).word);
    }

    @Test
    void fullWordIsItsOwnSuggestion() {
        assertEquals("cat", build().suggest("cat", 5).get(0).word);
    }
}
