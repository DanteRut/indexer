package ru.kaspersky.indexer.tokenizer;

import java.util.stream.Stream;

/**
 * Интерфейс стратегии для разбиения текста на нормализованные токены.
 */
public interface Tokenizer {

    /**
     * Разбивает входной текст на поток нормализованных токенов.
     *
     * @param text входной текст
     * @return поток токенов (никогда не null)
     */
    Stream<String> tokenize(String text);
}