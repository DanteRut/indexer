package ru.kaspersky.indexer.cli;

import ru.kaspersky.indexer.core.IndexService;
import ru.kaspersky.indexer.core.IndexServiceImpl;

import java.nio.file.Path;
import java.util.Scanner;
import java.util.Set;

/**
 * Простое CLI-приложение для работы с сервисом индексации.
 */
public class Main {

    public static void main(String[] args) {
        IndexService indexService = new IndexServiceImpl();
        Scanner scanner = new Scanner(System.in);

        System.out.println("Сервис индексации запущен.");
        printHelp();

        while (true) {
            System.out.print("> ");
            String line = scanner.nextLine();

            if (line == null || line.isBlank()) {
                continue;
            }

            String[] parts = line.trim().split("\\s+", 2);
            String command = parts[0].toLowerCase();

            switch (command) {
                case "add" -> {
                    if (parts.length < 2) {
                        System.out.println("Укажите путь.");
                        continue;
                    }
                    Path path = Path.of(parts[1]);
                    boolean added = indexService.addPath(path);
                    if (added) {
                        System.out.println("Путь добавлен в индексирование.");
                    } else {
                        System.out.println("Указанный путь не существует.");
                    }
                }

                case "search" -> {
                    if (parts.length < 2) {
                        System.out.println("Укажите слово для поиска.");
                        continue;
                    }
                    String word = parts[1];
                    Set<Path> results = indexService.search(word);

                    if (results.isEmpty()) {
                        System.out.println("Совпадений не найдено.");
                    } else {
                        System.out.println("Найдено в файлах:");
                        results.forEach(System.out::println);
                    }
                }

                case "help" -> printHelp();

                case "exit" -> {
                    indexService.shutdown();
                    System.out.println("Завершение работы.");
                    return;
                }

                default -> System.out.println("Неизвестная команда. Введите help.");
            }
        }
    }

    private static void printHelp() {
        System.out.println("""
                Доступные команды:
                add <путь>      - добавить файл или каталог в индекс
                search <слово>  - найти файлы, содержащие слово
                help            - показать список команд
                exit            - завершить работу
                """);
    }
}