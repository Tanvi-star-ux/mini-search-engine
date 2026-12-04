package com.tanvi.searchengine;

import java.util.List;

public class Main {
    public static void main(String[] args) throws Exception {
        List<Document> docs = DocumentLoader.load("data/bbc_news.csv");
        System.out.println("Loaded " + docs.size() + " articles");

        InvertedIndex index = new InvertedIndex();
        long start = System.nanoTime();
        index.build(docs);
        long ms = (System.nanoTime() - start) / 1_000_000;
        System.out.println("Index built in " + ms + " ms");

        PostingList football = index.search("football");
        if (football != null) {
            System.out.println("'football' appears in " + football.size() + " articles");
        }

        List<Integer> both = index.searchAnd(List.of("football", "chelsea"));
        System.out.println("'football' AND 'chelsea': " + both.size() + " articles");
        for (int i = 0; i < Math.min(5, both.size()); i++) {
            System.out.println(" - " + docs.get(both.get(i)).getTitle());
        }
    }
}