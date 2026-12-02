package com.tanvi.searchengine;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class Tokenizer
{
    private static final String[] Stopwords= {
                    "the", "is", "and", "of", "a", "an", "to", "in", "on", "for", "at", "by",
                    "with", "as", "it", "its", "that", "this", "was", "were", "are", "be",
                    "been", "has", "have", "had", "from", "or", "but", "not", "he", "she",
                    "they", "we", "you", "i"
            };
    public static List<String> tokenize(String text) {
    List<String> tokens = new ArrayList<>();
    if (text == null) return tokens;

    String cleaned = text.toLowerCase().replaceAll("[^a-z0-9]+", " ").trim();
    if (cleaned.isEmpty()) return tokens;
    for (String word : cleaned.split(" ")) {
        if (word.length() > 1 && !isStopword(word))
        {
               tokens.add(word);
        }
    }
    return tokens;

}
    private static boolean isStopword(String word) {
        for (String s : Stopwords) {
            if (s.equals(word)) return true;
        }
        return false;
    }
}
