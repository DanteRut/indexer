package ru.kaspersky.indexer.tokenizer;

import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Простая реализация токенизатора на основе регулярного выражения.
 *
 * Разделяет текст по любым неалфавитно-цифровым символам
 * и приводит токены к нижнему регистру.
 */
public class SimpleTokenizer implements Tokenizer {

    // Регулярное выражение для разделения по любым неалфавитно-цифровым символам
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