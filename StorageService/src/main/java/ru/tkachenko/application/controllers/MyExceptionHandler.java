package ru.tkachenko.application.controllers;

import org.springdoc.api.ErrorMessage;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import ru.tkachenko.application.AuthorizationException;
import ru.tkachenko.businesslogic.BadRequestException;
import ru.tkachenko.businesslogic.DomainValidationException;
import ru.tkachenko.businesslogic.IncompatibleComponentException;
import ru.tkachenko.businesslogic.messaging.MyMessageException;
import ru.tkachenko.dataaccess.EntityNotFoundException;
import ru.tkachenko.mapper.MyMappingException;

@RestControllerAdvice
public class MyExceptionHandler {



    @ExceptionHandler(DomainValidationException.class)
    public ResponseEntity<ErrorMessage> DomainValidationExceptionHandler(DomainValidationException exception) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ErrorMessage> EntityNotFoundExceptionHandler(EntityNotFoundException exception) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(IncompatibleComponentException.class)
    public ResponseEntity<ErrorMessage> IncompatibleComponentExceptionHandler(IncompatibleComponentException exception) {
        return ResponseEntity
                .status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(MyMappingException.class)
    public ResponseEntity<ErrorMessage> MyMappingExceptionHandler(MyMappingException exception){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorMessage(exception.getMessage()));
    }
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorMessage> IllegalArgumentExceptionExceptionHandler(IllegalArgumentException exception){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorMessage> BadRequestExceptionHandler(BadRequestException exception){
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<ErrorMessage> AuthorizationExceptionHandler(AuthorizationException exception){
        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ErrorMessage(exception.getMessage()));
    }

    @ExceptionHandler(MyMessageException.class)
    public ResponseEntity<ErrorMessage> MuMEssageExceptionHandler(MyMessageException exception){
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorMessage(exception.getMessage()));
    }


}
