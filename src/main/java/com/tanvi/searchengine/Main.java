package com.tanvi.searchengine;

import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        System.out.println("Loading articles...");
        List<Document> docs = DocumentLoader.load("data/bbc_news.csv");

        InvertedIndex index = new InvertedIndex();
        index.build(docs);
        TfIdfRanker ranker = new TfIdfRanker(index);

        Trie trie = new Trie();
        for (String word : index.getVocabulary()) {
            trie.insert(word, index.search(word).getTotalCount());
        }

        LRUCache<String, List<SearchResult>> cache = new LRUCache<>(100);

        System.out.println("Ready: " + docs.size() + " articles, "
                + index.getVocabulary().size() + " unique words.");
        System.out.println("Type a query, 'suggest <prefix>', or 'exit'.\n");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("search> ");
            if (!scanner.hasNextLine()) break;
            String query = scanner.nextLine().trim();

            if (query.isEmpty()) continue;
            if (query.equalsIgnoreCase("exit")) break;

            if (query.toLowerCase().startsWith("suggest ")) {
                String prefix = query.substring(8).trim();
                List<Trie.Suggestion> suggestions = trie.suggest(prefix, 5);
                if (suggestions.isEmpty()) System.out.println("No suggestions.");
                for (Trie.Suggestion s : suggestions) {
                    System.out.println("  " + s.word + " (" + s.freq + ")");
                }
                System.out.println();
                continue;
            }

            String key = query.toLowerCase();
            long start = System.nanoTime();
            List<SearchResult> results = cache.get(key);
            boolean hit = results != null;
            if (!hit) {
                results = ranker.rank(query);
                Sorter.sortByScoreDesc(results);
                cache.put(key, results);
            }
            double ms = (System.nanoTime() - start) / 1_000_000.0;

            System.out.printf("%d results in %.3f ms (cache %s)%n",
                    results.size(), ms, hit ? "HIT" : "MISS");
            int shown = Math.min(10, results.size());
            for (int i = 0; i < shown; i++) {
                SearchResult r = results.get(i);
                Document d = docs.get(r.getDocId());
                System.out.printf("%d. [%.4f] %s  (%s)%n", i + 1, r.getScore(), d.getTitle(), d.getTag());
                System.out.println("   " + snippet(d));
            }
            System.out.println();
        }
        System.out.println("Bye!");
    }

    private static String snippet(Document d) {
        String body = d.getText();
        if (body.startsWith(d.getTitle())) {
            body = body.substring(d.getTitle().length()).trim();
        }
        return body.length() > 100 ? body.substring(0, 100) + "..." : body;
    }
}