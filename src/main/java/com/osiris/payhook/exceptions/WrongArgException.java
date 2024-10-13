package com.osiris.payhook.exceptions;

public class WrongArgException extends Exception{
    public WrongArgException() {
        super();
    }

    public WrongArgException(String message) {
        super(message);
    }

    public WrongArgException(String message, Throwable cause) {
        super(message, cause);
    }

    public WrongArgException(Throwable cause) {
        super(cause);
    }

    protected WrongArgException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
