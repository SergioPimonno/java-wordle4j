package ru.yandex.practicum;

public class WordNotFoundInDictionaryException extends IncorrectGuessException {
    public WordNotFoundInDictionaryException(String word) {
        super("Слова «" + word + "» нет в словаре. Попробуйте другое.");
    }
}
