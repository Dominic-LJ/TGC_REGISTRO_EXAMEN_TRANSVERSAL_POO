package dev.tcg.poo_examen.exception;

import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.Comprador;

public class DatoInvalidoException extends RuntimeException {

    public DatoInvalidoException(String message) {
        super(message);
    }
}
