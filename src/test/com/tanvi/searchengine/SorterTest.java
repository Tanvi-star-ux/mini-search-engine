package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

public class SorterTest
{
    private List<SearchResult> make(double... scores) {
        List<SearchResult> list = new ArrayList<>();
        for (int i = 0; i < scores.length; i++) {
            list.add(new SearchResult(i, scores[i]));
        }
        return list;
    }

    private void assertSortedDescending(List<SearchResult> list) {
        for (int i = 1; i < list.size(); i++) {
            assertTrue(list.get(i - 1).getScore() >= list.get(i).getScore());
        }
    }

    @Test
    void emptyList() {
        List<SearchResult> list = make();
        Sorter.sortByScoreDesc(list);
        assertTrue(list.isEmpty());
    }

    @Test
    void oneElement() {
        List<SearchResult> list = make(0.5);
        Sorter.sortByScoreDesc(list);
        assertEquals(1, list.size());
    }

    @Test
    void sortsHighestFirst() {
        List<SearchResult> list = make(0.2, 0.9, 0.5, 0.1);
        Sorter.sortByScoreDesc(list);
        assertEquals(0.9, list.get(0).getScore());
        assertEquals(0.1, list.get(3).getScore());
        assertSortedDescending(list);
    }

    @Test
    void handlesDuplicates() {
        List<SearchResult> list = make(0.5, 0.5, 0.5, 0.9, 0.5, 0.1);
        Sorter.sortByScoreDesc(list);
        assertEquals(6, list.size());
        assertSortedDescending(list);
    }

    @Test
    void handlesAlreadySortedAndReversed() {
        List<SearchResult> asc = make(1, 2, 3, 4, 5);
        Sorter.sortByScoreDesc(asc);
        assertSortedDescending(asc);

        List<SearchResult> desc = make(5, 4, 3, 2, 1);
        Sorter.sortByScoreDesc(desc);
        assertSortedDescending(desc);
    }

    @Test
    void matchesJavaSortOnRandomData() {
        Random rnd = new Random(7);
        List<SearchResult> mine = new ArrayList<>();
        for (int i = 0; i < 10_000; i++) {
            mine.add(new SearchResult(i, rnd.nextInt(500))); // many repeated scores
        }
        List<SearchResult> java = new ArrayList<>(mine);

        Sorter.sortByScoreDesc(mine);
        java.sort(Comparator.comparingDouble(SearchResult::getScore).reversed());

        for (int i = 0; i < mine.size(); i++) {
            assertEquals(java.get(i).getScore(), mine.get(i).getScore());
        }
    }

}
