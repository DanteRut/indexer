package ru.kaspersky.indexer.core;

import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Потокобезопасная реализация инвертированного индекса в памяти.
 *
 * Хранит две структуры:
 * 1. wordToFiles — отображение слова в набор файлов
 * 2. fileToWords — отображение файла в набор слов
 */
public class InvertedIndex {

    // Слово -> набор файлов, содержащих это слово
    private final ConcurrentHashMap<String, Set<Path>> wordToFiles = new ConcurrentHashMap<>();

    // Файл -> набор слов, содержащихся в файле
    private final ConcurrentHashMap<Path, Set<String>> fileToWords = new ConcurrentHashMap<>();

    /**
     * Индексирует файл с заданным набором слов.
     * Если файл уже индексировался ранее, старые данные заменяются.
     *
     * @param file  путь к файлу
     * @param words множество слов файла
     */
    public void indexFile(Path file, Set<String> words) {
        if (file == null || words == null) {
            throw new IllegalArgumentException("Файл и набор слов не должны быть null");
        }

        // Удаляем старые связи, если файл уже индексировался
        Set<String> oldWords = fileToWords.get(file);
        if (oldWords != null) {
            for (String oldWord : oldWords) {
                Set<Path> files = wordToFiles.get(oldWord);
                if (files != null) {
                    files.remove(file);
                    if (files.isEmpty()) {
                        wordToFiles.remove(oldWord, files);
                    }
                }
            }
        }

        // Добавляем новые связи
        for (String word : words) {
            wordToFiles
                    .computeIfAbsent(word, w -> ConcurrentHashMap.newKeySet())
                    .add(file);
        }

        // Обновляем отображение файл -> слова
        fileToWords.put(file, words);
    }

    /**
     * Полностью удаляет файл из индекса.
     *
     * @param file путь к файлу
     */
    public void removeFile(Path file) {
        Set<String> words = fileToWords.remove(file);
        if (words == null) {
            return;
        }

        for (String word : words) {
            Set<Path> files = wordToFiles.get(word);
            if (files != null) {
                files.remove(file);
                if (files.isEmpty()) {
                    wordToFiles.remove(word, files);
                }
            }
        }
    }

    /**
     * Возвращает неизменяемую копию набора файлов,
     * содержащих заданное слово.
     *
     * @param word слово для поиска
     * @return множество файлов (никогда не null)
     */
    public Set<Path> search(String word) {
        if (word == null) {
            return Set.of();
        }

        Set<Path> files = wordToFiles.get(word.toLowerCase());
        if (files == null) {
            return Set.of();
        }

        // Возвращаем копию, чтобы защитить внутреннее состояние
        return Set.copyOf(files);
    }
}