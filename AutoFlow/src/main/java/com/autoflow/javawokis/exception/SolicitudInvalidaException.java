package com.autoflow.javawokis.exception;

/** Se traduce a HTTP 400 para reglas de negocio (carrito vacío, cupón inválido...). */
public class SolicitudInvalidaException extends RuntimeException {
    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
