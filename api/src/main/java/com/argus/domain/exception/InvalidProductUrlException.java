package com.argus.domain.exception;

public class InvalidProductUrlException extends RuntimeException {

    public InvalidProductUrlException(String url) {
        super("No hay ninguna estrategia de scraping que soporte la URL: " + url);
    }
}
