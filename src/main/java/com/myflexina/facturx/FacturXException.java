package com.myflexina.facturx;

public class FacturXException extends RuntimeException {
    public FacturXException(String message) {
        super(message);
    }

    public FacturXException(String message, Throwable cause) {
        super(message, cause);
    }
}
