package ru.tkachenko.dataaccess;

public class EntiyNotFoundException extends RuntimeException {
    public EntiyNotFoundException(String message) {
        super(message);
    }
}
