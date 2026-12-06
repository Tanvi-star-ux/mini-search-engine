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

        System.out.println("Ready: " + docs.size() + " articles indexed.");
        System.out.println("Type a query, or 'exit' to quit.\n");

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.print("search> ");
            if (!scanner.hasNextLine()) break;
            String query = scanner.nextLine().trim();

            if (query.isEmpty()) continue;
            if (query.equalsIgnoreCase("exit")) break;

            long start = System.nanoTime();
            List<SearchResult> results = ranker.rank(query);
            Sorter.sortByScoreDesc(results);
            double ms = (System.nanoTime() - start) / 1_000_000.0;

            System.out.printf("%d results in %.2f ms%n", results.size(), ms);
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

    // First 100 characters of the article body (the text starts with the title, so skip it)
    private static String snippet(Document d) {
        String body = d.getText();
        if (body.startsWith(d.getTitle())) {
            body = body.substring(d.getTitle().length()).trim();
        }
        return body.length() > 100 ? body.substring(0, 100) + "..." : body;
    }
}