package ru.yandex.practicum;

public class NoHintsLeftException extends Exception {
    public NoHintsLeftException() {
        super("Новых подсказок нет. Введите слово.");
    }
}
