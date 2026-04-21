package ru.kaspersky.indexer.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.kaspersky.indexer.tokenizer.SimpleTokenizer;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Реализация сервиса индексации.
 */
public class IndexServiceImpl implements IndexService {

    private static final Logger logger = LoggerFactory.getLogger(IndexServiceImpl.class);

    private final InvertedIndex index = new InvertedIndex();
    private final FileIndexer fileIndexer = new FileIndexer(new SimpleTokenizer());

    // Виртуальные потоки более легковесные и подходят
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    @Override
    public void addPath(Path path) {
        if (path == null || !Files.exists(path)) {
            logger.warn("Путь не существует: {}", path);
            return;
        }

        if (Files.isDirectory(path)) {
            indexDirectory(path);
        } else {
            indexFileAsync(path);
        }
    }

    private void indexDirectory(Path directory) {
        try {
            Files.walk(directory)
                    .filter(Files::isRegularFile)
                    .forEach(this::indexFileAsync);
        } catch (IOException e) {
            logger.error("Ошибка при обходе каталога: {}", directory, e);
        }
    }

    private void indexFileAsync(Path file) {
        executor.submit(() -> {
            Set<String> words = fileIndexer.extractWords(file);
            index.indexFile(file, words);
            logger.info("Файл проиндексирован: {}", file);
        });
    }

    @Override
    public Set<Path> search(String word) {
        return index.search(word);
    }

    @Override
    public void shutdown() {
        executor.shutdown();
        logger.info("Сервис индексации остановлен");
    }
}