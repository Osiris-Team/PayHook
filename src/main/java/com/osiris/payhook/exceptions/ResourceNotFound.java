package com.osiris.payhook.exceptions;

import com.paypal.base.exception.HttpErrorException;

public class ResourceNotFound extends HttpErrorException {
    public ResourceNotFound(String msg) {
        super(msg);
    }

    public ResourceNotFound(String msg, Throwable exception) {
        super(msg, exception);
    }

    public ResourceNotFound(int responsecode, String errorResponse, String msg, Throwable exception) {
        super(responsecode, errorResponse, msg, exception);
    }
}
