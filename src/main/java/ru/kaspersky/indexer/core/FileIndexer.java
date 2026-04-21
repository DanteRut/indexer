package ru.kaspersky.indexer.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.kaspersky.indexer.tokenizer.Tokenizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Отвечает за чтение файла и извлечение из него множества слов.
 */
public class FileIndexer {

    private static final Logger logger = LoggerFactory.getLogger(FileIndexer.class);

    private final Tokenizer tokenizer;

    public FileIndexer(Tokenizer tokenizer) {
        this.tokenizer = tokenizer;
    }

    /**
     * Читает файл и возвращает множество уникальных слов.
     *
     * @param file путь к файлу
     * @return множество слов
     */
    public Set<String> extractWords(Path file) {
        try {
            String content = Files.readString(file);

            return tokenizer.tokenize(content)
                    .collect(Collectors.toSet());

        } catch (IOException e) {
            logger.error("Ошибка при чтении файла: {}", file, e);
            return Set.of();
        }
    }
}