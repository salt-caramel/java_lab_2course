package ru.tkachenko.businesslogic.messaging;

public class MyMessageException extends RuntimeException {
    public MyMessageException(String message) {
        super(message);
    }
}
