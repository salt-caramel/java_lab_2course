package ru.tkachenko.businesslogic;

import io.grpc.Status;

public class MyGrpcException extends RuntimeException {

    private Status.Code code;

    public MyGrpcException(String message, Status.Code code) {
        super(message);
        this.code = code;
    }
}
