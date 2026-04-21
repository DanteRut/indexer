package ru.kaspersky.indexer.core;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.*;
import java.util.HashMap;
import java.util.Map;

import static java.nio.file.StandardWatchEventKinds.*;

/**
 * Отслеживает изменения в каталогах и обновляет индекс.
 */
public class DirectoryWatcher implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(DirectoryWatcher.class);

    private final WatchService watchService;
    private final Map<WatchKey, Path> keys = new HashMap<>();
    private final IndexServiceImpl indexService;

    private volatile boolean running = true;

    public DirectoryWatcher(IndexServiceImpl indexService) throws IOException {
        this.watchService = FileSystems.getDefault().newWatchService();
        this.indexService = indexService;
    }

    /**
     * Регистрирует каталог и все его подкаталоги.
     */
    public void registerAll(Path start) throws IOException {
        Files.walk(start)
                .filter(Files::isDirectory)
                .forEach(this::registerDirectory);
    }

    private void registerDirectory(Path dir) {
        try {
            WatchKey key = dir.register(
                    watchService,
                    ENTRY_CREATE,
                    ENTRY_DELETE,
                    ENTRY_MODIFY
            );
            keys.put(key, dir);
        } catch (IOException e) {
            logger.error("Ошибка регистрации каталога: {}", dir, e);
        }
    }

    @Override
    public void run() {
        logger.info("Watcher запущен");

        while (running) {
            WatchKey key;
            try {
                key = watchService.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }

            Path dir = keys.get(key);
            if (dir == null) {
                continue;
            }

            for (WatchEvent<?> event : key.pollEvents()) {
                WatchEvent.Kind<?> kind = event.kind();

                Path name = (Path) event.context();
                Path child = dir.resolve(name);

                if (kind == ENTRY_CREATE) {
                    handleCreate(child);
                } else if (kind == ENTRY_MODIFY) {
                    handleModify(child);
                } else if (kind == ENTRY_DELETE) {
                    handleDelete(child);
                }
            }

            boolean valid = key.reset();
            if (!valid) {
                keys.remove(key);
            }
        }

        logger.info("Watcher остановлен");
    }

    private void handleCreate(Path path) {
        if (Files.isDirectory(path)) {
            try {
                registerAll(path);
            } catch (IOException e) {
                logger.error("Ошибка регистрации нового каталога: {}", path, e);
            }
        } else {
            indexService.addPath(path);
        }
    }

    private void handleModify(Path path) {
        if (Files.isRegularFile(path)) {
            indexService.addPath(path);
        }
    }

    private void handleDelete(Path path) {
        indexService.removeFileFromIndex(path);
    }

    public void stop() {
        running = false;
        try {
            watchService.close();
        } catch (IOException e) {
            logger.error("Ошибка закрытия WatchService", e);
        }
    }
}