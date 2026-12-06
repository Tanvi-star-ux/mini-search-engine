package com.tanvi.searchengine;

import java.util.Collections;
import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Document> docs = DocumentLoader.load("data/bbc_news.csv");
        System.out.println("Loaded " + docs.size() + " articles");

        InvertedIndex index = new InvertedIndex();
        index.build(docs);

        TfIdfRanker ranker = new TfIdfRanker(index);
        String[] queries = {"chelsea", "football chelsea", "government"};

        for (String q : queries) {
            List<SearchResult> results = ranker.rank(q);
            // Temporary: built-in sort, highest score first. Day 6 replaces this.
            Collections.sort(results, (a, b) -> Double.compare(b.getScore(), a.getScore()));

            System.out.println("\nQuery: " + q + "  (" + results.size() + " matches)");
            for (int i = 0; i < Math.min(5, results.size()); i++) {
                SearchResult r = results.get(i);
                System.out.printf("%d. [%.4f] %s%n", i + 1, r.getScore(), docs.get(r.getDocId()).getTitle());
            }
        }
    }
}