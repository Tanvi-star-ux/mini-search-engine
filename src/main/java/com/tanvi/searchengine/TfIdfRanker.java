package com.tanvi.searchengine;
import java.util.ArrayList;
import java.util.List;


public class TfIdfRanker {
    private final InvertedIndex index;

    public TfIdfRanker(InvertedIndex index) {
        this.index = index;

    }

    public List<SearchResult> rank(String query) {
        List<String> word = Tokenizer.tokenize(query);
        int total = index.getTotalDocs();

        double[] scores = new double[total];
        boolean[] touched = new boolean[total];

        for (String words : word) {
            PostingList list = index.search(words);
            if (list == null) continue;

            double idf = Math.log((double) total / list.size());
            for (PostingList.Node n = list.gethead(); n != null; n = n.next) {
                double tf = (double) n.count / index.getDocLength(n.docId);
                scores[n.docId] += tf * idf;
                touched[n.docId] = true;

            }

        }
        List<SearchResult> results = new ArrayList<>();
        for (int id = 0; id < total; id++)
        {
            if (touched[id])
            {
                results.add(new SearchResult(id, scores[id]));
            }


        }
        return results;
    }

}
