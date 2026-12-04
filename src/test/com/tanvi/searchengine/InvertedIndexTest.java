package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class InvertedIndexTest
{
    private InvertedIndex buildSample() {
        List<Document> docs = List.of(
                new Document(0, "t0", "cats chase mice", "x"),
                new Document(1, "t1", "dogs chase cats cats", "x"),
                new Document(2, "t2", "birds fly high", "x")
        );
        InvertedIndex index = new InvertedIndex();
        index.build(docs);
        return index;
    }

    @Test
    void wordIsFoundInCorrectNumberOfDocs() {
        InvertedIndex index = buildSample();
        assertEquals(2, index.search("cats").size());
        assertEquals(1, index.search("birds").size());
    }

    @Test
    void countsRepeatedWordsInOneDoc() {
        InvertedIndex index = buildSample();
        PostingList.Node first = index.search("cats").gethead();
        assertEquals(0, first.docId);
        assertEquals(1, first.count);
        assertEquals(1, first.next.docId);
        assertEquals(2, first.next.count);
    }

    @Test
    void unknownWordReturnsNull() {
        assertNull(buildSample().search("elephant"));
    }

    @Test
    void andSearchWorks() {
        InvertedIndex index = buildSample();
        assertEquals(List.of(0, 1), index.searchAnd(List.of("cats", "chase")));
        assertEquals(List.of(1), index.searchAnd(List.of("dogs", "cats")));
        assertTrue(index.searchAnd(List.of("cats", "birds")).isEmpty());
        assertTrue(index.searchAnd(List.of("cats", "elephant")).isEmpty());
    }

    @Test
    void storesDocumentLengths() {
        InvertedIndex index = buildSample();
        assertEquals(4, index.getDocLength(1));
        assertEquals(3, index.getTotalDocs());
    }
}
