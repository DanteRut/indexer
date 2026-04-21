package ru.kaspersky.indexer.core;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class InvertedIndexTest {

    private final InvertedIndex index = new InvertedIndex();

    @Test
    void shouldIndexFile() {
        Path file = Path.of("file1.txt");

        index.indexFile(file, Set.of("java", "thread"));

        assertThat(index.search("java")).contains(file);
        assertThat(index.search("thread")).contains(file);
    }

    @Test
    void shouldReplaceOldIndexWhenReindexing() {
        Path file = Path.of("file1.txt");

        index.indexFile(file, Set.of("java", "thread"));
        index.indexFile(file, Set.of("kotlin"));

        assertThat(index.search("java")).isEmpty();
        assertThat(index.search("thread")).isEmpty();
        assertThat(index.search("kotlin")).contains(file);
    }

    @Test
    void shouldRemoveFile() {
        Path file = Path.of("file1.txt");

        index.indexFile(file, Set.of("java"));
        index.removeFile(file);

        assertThat(index.search("java")).isEmpty();
    }

    @Test
    void searchShouldBeCaseInsensitive() {
        Path file = Path.of("file1.txt");

        index.indexFile(file, Set.of("java"));

        assertThat(index.search("JAVA")).contains(file);
    }
}