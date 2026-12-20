package ru.yandex.practicum;

import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class WordleGame {
    private final PrintWriter log;
    private final WordleDictionary dictionary;
    private final String answer;
    private final List<String> prevGuesses = new ArrayList<>();
    private final Set<String> shownHints = new HashSet<>();
    private List<String> candidates;
    private int steps = 6;
    private boolean won;

    private static final char CORRECT_CHAR = '+';
    private static final char CORRECT_CHAR_WRONG_PLACE = '^';
    private static final char WRONG_CHAR = '-';
    private static final char EMPTY_CHAR = ' ';

    public WordleGame(PrintWriter log, WordleDictionary dictionary) throws IncorrectGameLoadingException {
        this(log, dictionary, generateAnswer(dictionary));
    }

    private static String generateAnswer(WordleDictionary dictionary) throws IncorrectGameLoadingException {
        if (dictionary.size() == 0) {
            throw new IncorrectGameLoadingException("В словаре нет подходящих слов.");
        }
        Random random = new Random();
        return dictionary.get(random.nextInt(dictionary.size()));
    }

    WordleGame(PrintWriter log, WordleDictionary dictionary, String answer) throws IncorrectGameLoadingException {
        if (!dictionary.contains(answer)) {
            throw new IncorrectGameLoadingException("Загаданного слова нет в словаре.");
        }
        this.log = log;
        this.dictionary = dictionary;
        this.answer = answer;
        candidates = dictionary.getWords();
        Collections.shuffle(candidates);
        log.println("Начало игры. Ответ: " + answer);
    }

    public String checkGuess(String input) throws IncorrectGuessException {
        checkGameIsActive();
        if (input == null || input.isBlank()) {
            throw new IncorrectGuessException("Слово не может быть пустым.");
        }
        String guess = WordleDictionary.normalize(input);
        if (!WordleDictionary.isValidWord(guess)) {
            throw new IncorrectGuessException("Введите слово из пяти русских букв.");
        }
        if (!dictionary.contains(guess)) {
            throw new WordNotFoundInDictionaryException(guess);
        }

        String result = compare(guess, answer);
        updateCandidates(guess, result);
        prevGuesses.add(guess);
        steps--;
        won = guess.equals(answer);
        log.println("Ход: " + guess + " " + result + ", осталось попыток: " + steps
                + ", вариантов: " + candidates.size());
        return result;
    }

    static String compare(String guess, String answer) {
        StringBuilder result = new StringBuilder();
        char[] remaining = answer.toCharArray();

        for (int i = 0; i < guess.length(); i++) {
            if (guess.charAt(i) == remaining[i]) {
                result.append(CORRECT_CHAR);
                remaining[i] = EMPTY_CHAR;
            } else {
                result.append(WRONG_CHAR);
            }
        }

        for (int i = 0; i < guess.length(); i++) {
            if (result.charAt(i) == CORRECT_CHAR) {
                continue;
            }
            for (int j = 0; j < remaining.length; j++) {
                if (guess.charAt(i) == remaining[j]) {
                    result.setCharAt(i, CORRECT_CHAR_WRONG_PLACE);
                    remaining[j] = EMPTY_CHAR;
                    break;
                }
            }
        }
        return result.toString();
    }

    private void updateCandidates(String guess, String result) {
        List<String> matchingWords = new ArrayList<>();
        for (String word : candidates) {
            if (compare(guess, word).equals(result)) {
                matchingWords.add(word);
            }
        }
        if (!matchingWords.contains(answer)) {
            throw new IllegalStateException("При отборе подсказок потеряно загаданное слово.");
        }
        candidates = matchingWords;
    }

    public String generateHint() throws NoHintsLeftException {
        checkGameIsActive();
        for (String word : candidates) {
            if (!shownHints.contains(word)) {
                shownHints.add(word);
                log.println("Подсказка: " + word);
                return word;
            }
        }
        throw new NoHintsLeftException();
    }

    private void checkGameIsActive() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена.");
        }
    }

    public int getSteps() {
        return steps;
    }

    public boolean isWon() {
        return won;
    }

    public boolean isFinished() {
        return won || steps == 0;
    }

    public String getAnswer() {
        return answer;
    }

    public List<String> getPrevGuesses() {
        return new ArrayList<>(prevGuesses);
    }
}
