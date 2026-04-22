package ru.kaspersky.indexer.core;

import java.nio.file.Path;
import java.util.Set;

/**
 * Публичный API сервиса индексации.
 */
public interface IndexService {

    /**
     * Добавляет файл или каталог в индекс.
     *
     * @param path путь к файлу или каталогу
     */
    boolean addPath(Path path);

    /**
     * Ищет файлы, содержащие заданное слово.
     *
     * @param word слово для поиска
     * @return множество файлов
     */
    Set<Path> search(String word);

    /**
     * Останавливает сервис и освобождает ресурсы.
     */
    void shutdown();
}