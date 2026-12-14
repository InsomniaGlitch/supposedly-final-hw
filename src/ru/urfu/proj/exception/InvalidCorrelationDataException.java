package ru.urfu.proj.exception;

public class InvalidCorrelationDataException extends Exception {
    public InvalidCorrelationDataException(String message) {
        super(message);
    }

    public InvalidCorrelationDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
