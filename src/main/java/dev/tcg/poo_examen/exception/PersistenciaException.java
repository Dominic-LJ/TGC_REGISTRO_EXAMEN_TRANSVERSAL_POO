package dev.tcg.poo_examen.exception;

public class PersistenciaException extends RuntimeException {
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
    public PersistenciaException(String mensaje, Throwable causa) {super(mensaje, causa);}
}
