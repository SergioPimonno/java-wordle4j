package ru.yandex.practicum;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class WordleTest {
    private final StringWriter logText = new StringWriter();
    private final PrintWriter log = new PrintWriter(logText, true);
    private final WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
    private WordleDictionary dictionary;
    private WordleGame game;

    @BeforeEach
    void setup() throws IncorrectGameLoadingException {
        dictionary = new WordleDictionary(log, Set.of("герой", "гонец", "город", "полет"));
        game = new WordleGame(log, dictionary, "герой");
    }

    @Test
    void loadsAllValidLinesWithoutDuplicates(@TempDir Path dir) throws IOException, IncorrectFileException {
        Path file = dir.resolve("words.txt");
        Files.writeString(file, "кот\nГЕРОЙ\nгонец\n\nполёт\nПОЛЕТ\nhello\nля-ля\nгород");

        WordleDictionary loaded = loader.getWordleDictionary(file.toString());

        assertEquals(4, loaded.size());
        assertTrue(loaded.contains("герой"));
        assertTrue(loaded.contains("гонец"));
        assertTrue(loaded.contains("полет"));
        assertTrue(loaded.contains("город"));
    }

    @Test
    void missingFilePreservesOriginalError(@TempDir Path dir) {
        try {
            loader.getWordleDictionary(dir.resolve("missing.txt").toString());
            fail("Загрузка отсутствующего файла должна завершиться ошибкой");
        } catch (IncorrectFileException e) {
            assertTrue(e.getCause() instanceof IOException);
        }
    }

    @Test
    void cannotStartWithEmptyDictionary() {
        WordleDictionary empty = new WordleDictionary(log, new HashSet<>());
        try {
            new WordleGame(log, empty);
            fail("Нельзя загадать слово из пустого словаря");
        } catch (IncorrectGameLoadingException e) {
            assertFalse(e.getMessage().isBlank());
        }
    }

    @Test
    void validGuessSpendsOneAttempt() throws IncorrectGuessException {
        assertEquals("+^-^-", game.checkGuess("гонец"));
        assertEquals(5, game.getSteps());
        assertEquals(List.of("гонец"), game.getPrevGuesses());
        assertFalse(game.isFinished());
    }

    @Test
    void exactMatchesTakePriorityForRepeatedLetters() {
        assertEquals("-+--+", WordleGame.compare("масса", "карта"));
        assertEquals("----+", WordleGame.compare("касса", "тропа"));
        assertEquals("-^---", WordleGame.compare("масса", "арбуз"));
    }

    @Test
    void normalizesPlayerInput() throws IncorrectGameLoadingException, IncorrectGuessException {
        WordleGame round = new WordleGame(log, dictionary, "полет");
        assertEquals("+++++", round.checkGuess("  ПоЛЁт "));
        assertEquals(List.of("полет"), round.getPrevGuesses());
        assertTrue(round.isWon());
        assertTrue(round.isFinished());
    }

    @Test
    void invalidInputDoesNotSpendAttempts() {
        for (String word : List.of("", "   ", "кот", "молоко", "abcde", "г0род")) {
            try {
                game.checkGuess(word);
                fail("Принято некорректное слово: " + word);
            } catch (IncorrectGuessException e) {
                assertEquals(6, game.getSteps());
                assertTrue(game.getPrevGuesses().isEmpty());
            }
        }
    }

    @Test
    void unknownWordDoesNotInterruptGame() throws IncorrectGuessException {
        try {
            game.checkGuess("арбуз");
            fail("Слово отсутствует в тестовом словаре");
        } catch (WordNotFoundInDictionaryException e) {
            assertEquals(6, game.getSteps());
            assertTrue(game.getPrevGuesses().isEmpty());
        }
        game.checkGuess("герой");
        assertTrue(game.isWon());
    }

    @Test
    void canWinOnLastTurn() throws IncorrectGuessException {
        for (int i = 0; i < 5; i++) {
            game.checkGuess("город");
        }
        game.checkGuess("герой");
        assertEquals(0, game.getSteps());
        assertTrue(game.isWon());
    }

    @Test
    void cannotPlayAfterSixMisses() throws IncorrectGuessException {
        for (int i = 0; i < 6; i++) {
            game.checkGuess("город");
        }
        assertTrue(game.isFinished());
        assertFalse(game.isWon());
        try {
            game.checkGuess("герой");
            fail("Игра должна закончиться после шестой попытки");
        } catch (IllegalStateException e) {
            assertEquals(0, game.getSteps());
        }
    }

    @Test
    void hintRespectsBothGuesses() throws IncorrectGameLoadingException, IncorrectGuessException, NoHintsLeftException {
        Set<String> words = Set.of("маска", "карта", "марка", "майка", "парка");
        WordleGame round = new WordleGame(log, new WordleDictionary(log, words), "марка");

        // После «маски» подходят «марка» и «майка». Одна «карта» оставила бы «марку» и «парку».
        round.checkGuess("маска");
        round.checkGuess("карта");
        assertEquals("марка", round.generateHint());
        try {
            round.generateHint();
            fail("Только одно слово подходит по обоим ходам");
        } catch (NoHintsLeftException e) {
            assertEquals(4, round.getSteps());
        }
    }

    @Test
    void hintsDoNotRepeatOrSpendAttempts() throws IncorrectGuessException, NoHintsLeftException {
        Set<String> shown = new HashSet<>();
        for (int i = 0; i < dictionary.size(); i++) {
            String hint = game.generateHint();
            assertTrue(dictionary.contains(hint));
            assertTrue(shown.add(hint), "Подсказка повторилась: " + hint);
        }
        try {
            game.generateHint();
            fail("Все подсказки уже были показаны");
        } catch (NoHintsLeftException e) {
            assertEquals(6, game.getSteps());
            assertTrue(game.getPrevGuesses().isEmpty());
            assertFalse(game.isFinished());
        }
        assertTrue(shown.contains(game.getAnswer()));
        game.checkGuess("герой");
        assertTrue(game.isWon());
    }

    @Test
    void writesGuessAndHintToLog() throws IncorrectGuessException, NoHintsLeftException {
        game.checkGuess("гонец");
        String hint = game.generateHint();

        String text = logText.toString();
        assertTrue(text.contains("Ход"));
        assertTrue(text.contains("гонец"));
        assertTrue(text.contains("+^-^-"));
        assertTrue(text.contains("Подсказка"));
        assertTrue(text.contains(hint));
    }
}
