package ru.kaspersky.tokenizer;

import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Splits by any non-alphanumeric character
 */
public class SimpleTokenizer implements Tokenizer {

    private static final Pattern SPLIT_PATTERN =
            Pattern.compile("[^a-zA-Z0-9]+");

    @Override
    public Stream<String> tokenize(String text) {
        if (text == null || text.isBlank()) {
            return Stream.empty();
        }

        return SPLIT_PATTERN
                .splitAsStream(text)
                .filter(token -> !token.isBlank())
                .map(String::toLowerCase);
    }
}