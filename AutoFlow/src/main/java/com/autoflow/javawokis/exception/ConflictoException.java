package com.autoflow.javawokis.exception;

/** Se traduce a HTTP 409: correo repetido, producto con ventas, etc. */
public class ConflictoException extends RuntimeException {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
