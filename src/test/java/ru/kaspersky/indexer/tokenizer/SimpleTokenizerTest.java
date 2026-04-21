package ru.kaspersky.indexer.tokenizer;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class SimpleTokenizerTest {

    private final Tokenizer tokenizer = new SimpleTokenizer();

    @Test
    void shouldSplitByNonAlphanumericCharacters() {
        String text = "Java, Kotlin; C++";

        List<String> tokens = tokenizer.tokenize(text).toList();

        assertThat(tokens)
                .containsExactly("java", "kotlin", "c");
    }

    @Test
    void shouldIgnoreEmptyTokens() {
        String text = "   ---   ";

        List<String> tokens = tokenizer.tokenize(text).toList();

        assertThat(tokens).isEmpty();
    }

    @Test
    void shouldBeCaseInsensitive() {
        String text = "Java JAVA java";

        List<String> tokens = tokenizer.tokenize(text).toList();

        assertThat(tokens)
                .containsExactly("java", "java", "java");
    }

    @Test
    void shouldReturnEmptyStreamForNullOrBlank() {
        assertThat(tokenizer.tokenize(null).toList()).isEmpty();
        assertThat(tokenizer.tokenize("   ").toList()).isEmpty();
    }
}