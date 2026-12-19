package ru.yandex.practicum;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.Set;

public class WordleDictionaryLoader {
    private final PrintWriter log;

    public WordleDictionaryLoader(PrintWriter log) {
        this.log = log;
    }

    public WordleDictionary getWordleDictionary(String filename) throws IncorrectFileException {
        if (filename == null || filename.isBlank()) {
            throw new IncorrectFileException("Не указано имя файла словаря.");
        }

        log.println("Загрузка словаря: " + filename);
        Set<String> words = new LinkedHashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(Path.of(filename), StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                String word = WordleDictionary.normalize(line);
                if (WordleDictionary.isValidWord(word)) {
                    words.add(word);
                }
            }
        } catch (IOException | InvalidPathException e) {
            throw new IncorrectFileException("Не удалось прочитать словарь " + filename, e);
        }

        return new WordleDictionary(log, words);
    }
}
