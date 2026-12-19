package ru.yandex.practicum;

public class IncorrectGuessException extends Exception {
    public IncorrectGuessException(String message) {
        super(message);
    }
}
