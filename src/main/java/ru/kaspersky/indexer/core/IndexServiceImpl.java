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
import java.util.concurrent.TimeUnit;

/**
 * Реализация сервиса индексации.
 */
public class IndexServiceImpl implements IndexService {

    private static final Logger logger = LoggerFactory.getLogger(IndexServiceImpl.class);

    private DirectoryWatcher watcher;
    private Thread watcherThread;
    private final InvertedIndex index;
    private final FileIndexer fileIndexer;

    // Виртуальные потоки более легковесные и подходят для IO стримов
    private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

    public IndexServiceImpl(InvertedIndex index, FileIndexer fileIndexer) {
        this.index = index;
        this.fileIndexer = fileIndexer;

        try {
            watcher = new DirectoryWatcher(this);
            watcherThread = Thread.ofVirtual().start(watcher);
        } catch (IOException e) {
            throw new RuntimeException("Не удалось запустить watcher", e);
        }
    }

    public IndexServiceImpl() {
        this(new InvertedIndex(),
                new FileIndexer(new SimpleTokenizer()));
    }

    @Override
    public boolean addPath(Path path) {
        if (path == null || !Files.exists(path)) {
            logger.warn("Путь не существует: {}", path);
            return false;
        }

        if (Files.isDirectory(path)) {
            try {
                watcher.registerAll(path);
            } catch (IOException e) {
                logger.error("Ошибка регистрации каталога в watcher: {}", path, e);
            }
            indexDirectory(path);
        } else {
            indexFileAsync(path);
        }

        return true;
    }

    private void indexDirectory(Path directory) {
        try {
            Files.walk(directory)
                    .filter(Files::isRegularFile)
                    .filter(this::isTextFile)
                    .forEach(this::indexFileAsync);
        } catch (IOException e) {
            logger.error("Ошибка при обходе каталога: {}", directory, e);
        }
    }

    private void indexFileAsync(Path file) {
        if (!isTextFile(file)) {
            return;
        }

        executor.submit(() -> {
            Set<String> words = fileIndexer.extractWords(file);
            index.indexFile(file, words);
            logger.info("Файл проиндексирован: {}", file);
        });
    }

    void removeFileFromIndex(Path file) {
        index.removeFile(file);
    }

    @Override
    public Set<Path> search(String word) {
        return index.search(word);
    }

    @Override
    public void shutdown() {
        watcher.stop();

        executor.shutdown();
        try {
            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }

        logger.info("Сервис индексации остановлен");
    }

    private boolean isTextFile(Path file) {
        return file.toString().toLowerCase().endsWith(".txt");
    }
}