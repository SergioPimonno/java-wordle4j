package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class WordleDictionary {
    public static final int WORD_LENGTH = 5;

    private final List<String> words;
    private final Set<String> uniqueWords;

    public WordleDictionary(PrintWriter log, Set<String> words) {
        this.words = new ArrayList<>(words);
        this.uniqueWords = new HashSet<>(words);
        log.println("Слов в словаре: " + size());
    }

    public static String normalize(String word) {
        return word.strip().toLowerCase().replace('ё', 'е');
    }

    public static boolean isValidWord(String word) {
        if (word.length() != WORD_LENGTH) {
            return false;
        }
        for (int i = 0; i < word.length(); i++) {
            char letter = word.charAt(i);
            if (letter < 'а' || letter > 'я') {
                return false;
            }
        }
        return true;
    }

    public boolean contains(String word) {
        return uniqueWords.contains(word);
    }

    public int size() {
        return words.size();
    }

    public String get(int index) {
        return words.get(index);
    }

    public List<String> getWords() {
        return new ArrayList<>(words);
    }
}
