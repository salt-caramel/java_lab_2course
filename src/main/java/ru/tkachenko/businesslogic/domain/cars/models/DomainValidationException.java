package ru.tkachenko.businesslogic.domain.cars.models;

public class DomainValidationException extends Exception {
    public DomainValidationException(String message) {
        super(message);
    }
}
