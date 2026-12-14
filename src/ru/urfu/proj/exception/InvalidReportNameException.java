package ru.urfu.proj.exception;

public class InvalidReportNameException extends RuntimeException {
    public InvalidReportNameException(String message) {
        super(message);
    }
}
