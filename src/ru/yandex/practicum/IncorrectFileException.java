package ru.yandex.practicum;

public class IncorrectFileException extends Exception {
    public IncorrectFileException(String message) {
        super(message);
    }

    public IncorrectFileException(String message, Throwable cause) {
        super(message, cause);
    }
}
