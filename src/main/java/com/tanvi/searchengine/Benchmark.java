package com.tanvi.searchengine;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
public class Benchmark
{
    public static void main(String[] args) throws Exception {
        List<Document> docs = DocumentLoader.load("data/bbc_news.csv");
        InvertedIndex index = new InvertedIndex();
        long t = System.nanoTime();
        index.build(docs);
        System.out.printf("Index build: %.0f ms for %d articles, %d unique words%n%n",
                (System.nanoTime() - t) / 1e6, docs.size(), index.getVocabulary().size());

        List<String> vocab = index.getVocabulary();
        Random rnd = new Random(1);
        int Q = 200;
        String[] queries = new String[Q];
        for (int i = 0; i < Q; i++) queries[i] = vocab.get(rnd.nextInt(vocab.size()));

        indexVsLinear(docs, index, queries);
        myMapVsJavaMap();
        cacheEffect(index, queries);
    }

    // ----  Inverted index vs scanning every article ----
    private static void indexVsLinear(List<Document> docs, InvertedIndex index, String[] queries) {
        List<List<String>> tokenized = new ArrayList<>();   // fair: tokenizing is done once, up front
        for (Document d : docs) tokenized.add(Tokenizer.tokenize(d.getText()));

        // correctness check: both methods must agree
        for (String q : queries) {
            PostingList l = index.search(q);
            int viaIndex = l == null ? 0 : l.size();
            if (viaIndex != linearCount(tokenized, q)) throw new IllegalStateException("mismatch: " + q);
        }

        long sink = 0;
        long t = System.nanoTime();
        for (String q : queries) sink += linearCount(tokenized, q);
        double linearPerQuery = (System.nanoTime() - t) / 1e3 / queries.length;   // microseconds

        int reps = 1000;
        t = System.nanoTime();
        for (int r = 0; r < reps; r++) {
            for (String q : queries) {
                PostingList l = index.search(q);
                sink += l == null ? 0 : l.size();
            }
        }
        double indexPerQuery = (System.nanoTime() - t) / 1e3 / (queries.length * (double) reps);

        System.out.println("1) Index vs linear scan (single-word lookup, avg per query)");
        System.out.printf("   linear scan : %.2f us%n", linearPerQuery);
        System.out.printf("   inverted idx: %.3f us%n", indexPerQuery);
        System.out.printf("   speedup     : %.0fx   (checksum %d)%n%n", linearPerQuery / indexPerQuery, sink);
    }

    private static int linearCount(List<List<String>> tokenized, String word) {
        int count = 0;
        for (List<String> tokens : tokenized) {
            for (String tok : tokens) {
                if (tok.equals(word)) { count++; break; }
            }
        }
        return count;
    }

    // ----  Your MyHashMap vs java.util.HashMap ----
    private static void myMapVsJavaMap() {
        int n = 200_000;
        String[] keys = new String[n];
        for (int i = 0; i < n; i++) keys[i] = "word" + i;
        long sink = 0;

        MyHashMap<String, Integer> mine = new MyHashMap<>();
        long t = System.nanoTime();
        for (int i = 0; i < n; i++) mine.put(keys[i], i);
        double minePut = (System.nanoTime() - t) / 1e6;
        t = System.nanoTime();
        for (int i = 0; i < n; i++) sink += mine.get(keys[i]);
        double mineGet = (System.nanoTime() - t) / 1e6;

        HashMap<String, Integer> java = new HashMap<>();
        t = System.nanoTime();
        for (int i = 0; i < n; i++) java.put(keys[i], i);
        double javaPut = (System.nanoTime() - t) / 1e6;
        t = System.nanoTime();
        for (int i = 0; i < n; i++) sink += java.get(keys[i]);
        double javaGet = (System.nanoTime() - t) / 1e6;

        System.out.println("2) MyHashMap vs java.util.HashMap (200,000 string keys)");
        System.out.printf("   put: mine %.0f ms | java %.0f ms%n", minePut, javaPut);
        System.out.printf("   get: mine %.0f ms | java %.0f ms   (checksum %d)%n%n", mineGet, javaGet, sink);
    }

    // ---- 3. With and without the LRU cache ----
    private static void cacheEffect(InvertedIndex index, String[] queries) {
        TfIdfRanker ranker = new TfIdfRanker(index);
        int distinct = 100, rounds = 50;

        long t = System.nanoTime();
        for (int r = 0; r < rounds; r++) {
            for (int i = 0; i < distinct; i++) {
                List<SearchResult> res = ranker.rank(queries[i]);
                Sorter.sortByScoreDesc(res);
            }
        }
        double noCache = (System.nanoTime() - t) / 1e3 / (distinct * (double) rounds);

        LRUCache<String, List<SearchResult>> cache = new LRUCache<>(100);
        int hits = 0;
        t = System.nanoTime();
        for (int r = 0; r < rounds; r++) {
            for (int i = 0; i < distinct; i++) {
                List<SearchResult> res = cache.get(queries[i]);
                if (res != null) { hits++; continue; }
                res = ranker.rank(queries[i]);
                Sorter.sortByScoreDesc(res);
                cache.put(queries[i], res);
            }
        }
        double withCache = (System.nanoTime() - t) / 1e3 / (distinct * (double) rounds);

        System.out.println("3) Query pipeline with and without LRU cache (avg per query)");
        System.out.printf("   no cache  : %.2f us%n", noCache);
        System.out.printf("   with cache: %.2f us  (hit rate %.0f%%)%n",
                withCache, 100.0 * hits / (distinct * rounds));
    }
}
