package com.tanvi.searchengine;
import java.util.List;
public class Main {
    public static void main(String[] args) throws Exception {
        List<Document> docs=DocumentLoader.load("data/bbc_news.csv");
        System.out.println("Loaded " + docs.size() + " articles");
        Document first = docs.get(0);
        System.out.println("Title: " + first.getTitle());
        System.out.println("Tag: " + first.getTag());
        System.out.println("Words after tokenizing: " + Tokenizer.tokenize(first.getText()).size());
    }
}
