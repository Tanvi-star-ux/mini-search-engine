package com.tanvi.searchengine;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class TokenizerTest
{
    @Test
    void removesStopwordsAndPunctuation() {
        assertEquals(List.of("cats", "running"), Tokenizer.tokenize("The Cats are Running!"));
    }

    @Test
    void emptyTextGivesEmptyList() {
        assertEquals(List.of(), Tokenizer.tokenize(""));
    }
}
