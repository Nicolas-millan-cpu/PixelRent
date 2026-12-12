package org.example.pixelrent.bbdd;

public class PersistenceException extends RuntimeException {
    public PersistenceException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenceException(String mensaje) {
        super(mensaje);
    }
}
