package ru.yandex.practicum;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Wordle {
    public static void main(String[] args) {
        try (PrintWriter log = new PrintWriter(new FileWriter("logs.txt", StandardCharsets.UTF_8, true), true)) {
            runGame(log);
            if (log.checkError()) {
                System.err.println("Не удалось записать все события в logs.txt.");
            }
        } catch (IOException e) {
            System.err.println("Не удалось открыть журнал игры: " + e.getMessage());
        }
    }

    private static void runGame(PrintWriter log) {
        log.println("Запуск игры");
        try (Scanner input = new Scanner(System.in)) {
            WordleDictionaryLoader loader = new WordleDictionaryLoader(log);
            WordleDictionary dictionary = loader.getWordleDictionary("words_ru.txt");
            WordleGame game = new WordleGame(log, dictionary);
            startGameProcess(game, input, log);
        } catch (IncorrectFileException | IncorrectGameLoadingException e) {
            e.printStackTrace(log);
            System.out.println("Не удалось начать игру. " + e.getMessage());
        } catch (RuntimeException e) {
            e.printStackTrace(log);
            System.err.println("Ошибка игры. Подробности в logs.txt.");
        }
    }

    static void startGameProcess(WordleGame game, Scanner input, PrintWriter log) {
        System.out.println("Угадайте слово из пяти букв. Нажмите Enter для подсказки.");
        System.out.println("+ верная позиция, ^ другая позиция, - буквы нет.");

        while (!game.isFinished()) {
            System.out.println("Осталось попыток: " + game.getSteps() + ". Введите слово:");
            if (!input.hasNextLine()) {
                log.println("Ввод завершён. Игра прервана.");
                return;
            }

            String guess = input.nextLine();
            try {
                if (guess.isBlank()) {
                    System.out.println("Подсказка: " + game.generateHint());
                } else {
                    System.out.println(game.checkGuess(guess));
                }
            } catch (IncorrectGuessException e) {
                log.println("Отклонён ход: " + guess + ". " + e.getMessage());
                System.out.println(e.getMessage());
            } catch (NoHintsLeftException e) {
                log.println(e.getMessage());
                System.out.println(e.getMessage());
            }
        }

        String outcome;
        if (game.isWon()) {
            outcome = "Вы выиграли!";
        } else {
            outcome = "Попытки закончились.";
        }
        System.out.println(outcome + " Загаданное слово: " + game.getAnswer());
        log.println(outcome + " Сделано ходов: " + game.getPrevGuesses().size());
    }
}
