package ru.kaspersky.tokenizer;

import java.util.stream.Stream;

/**
 * interface for splitting text into normalized tokens
 */
public interface Tokenizer {

    /**
     * Split input text into a stream of normalized tokens.
     *
     * @param text input text
     * @return stream of tokens
     */
    Stream<String> tokenize(String text);
}