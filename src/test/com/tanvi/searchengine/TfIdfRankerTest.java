package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
public class TfIdfRankerTest
{
    private TfIdfRanker buildRanker() {
        List<Document> docs = List.of(
                new Document(0, "t0", "cats chase mice", "x"),
                new Document(1, "t1", "dogs chase cats cats", "x"),
                new Document(2, "t2", "birds fly high", "x")
        );
        InvertedIndex index = new InvertedIndex();
        index.build(docs);
        return new TfIdfRanker(index);
    }

    private double scoreOf(List<SearchResult> results, int docId) {
        for (SearchResult r : results) {
            if (r.getDocId() == docId) return r.getScore();
        }
        return -1;
    }

    @Test
    void scoreMatchesTheFormula() {
        // "mice": only in doc 0. tf = 1/3, idf = ln(3/1)
        List<SearchResult> results = buildRanker().rank("mice");
        assertEquals(1, results.size());
        assertEquals(0, results.get(0).getDocId());
        assertEquals((1.0 / 3) * Math.log(3.0), results.get(0).getScore(), 1e-9);
    }

    @Test
    void higherTermFrequencyGivesHigherScore() {
        // "cats": doc 1 has it 2 times out of 4, doc 0 has it 1 time out of 3
        List<SearchResult> results = buildRanker().rank("cats");
        assertTrue(scoreOf(results, 1) > scoreOf(results, 0));
    }

    @Test
    void rareWordCountsMoreThanCommonWord() {
        // "mice" (rare) vs "chase" (in 2 docs): doc 0 has both, doc 1 only has chase
        List<SearchResult> results = buildRanker().rank("chase mice");
        assertTrue(scoreOf(results, 0) > scoreOf(results, 1));
    }

    @Test
    void unknownWordGivesNoResults() {
        assertTrue(buildRanker().rank("elephant").isEmpty());
    }

    @Test
    void emptyQueryGivesNoResults() {
        assertTrue(buildRanker().rank("").isEmpty());
    }
}
