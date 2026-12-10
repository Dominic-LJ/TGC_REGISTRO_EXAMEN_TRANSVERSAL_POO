package dev.tcg.poo_examen.repository;

import dev.tcg.poo_examen.dao.ColeccionableDAO;
import dev.tcg.poo_examen.dao.CompradorDAO;
import dev.tcg.poo_examen.exception.DatoInvalidoException;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.Comprador;

import java.util.List;

public class ColeccionableRepository {

    private final ColeccionableDAO coleccionableDAO;
    private final CompradorDAO compradorDAO;

    public ColeccionableRepository(ColeccionableDAO coleccionableDAO,
                                   CompradorDAO compradorDAO) {
        this.coleccionableDAO = coleccionableDAO;
        this.compradorDAO = compradorDAO;
    }

    public void registrarComprador(Comprador c) {
        validarComprador(c);
        if (!compradorDAO.insertar(c)) {
            throw new PersistenciaException("No se pudo registrar el comprador.");
        }
    }

    public void editarComprador(Comprador c) {
        validarComprador(c);
        if (!compradorDAO.actualizar(c)) {
            throw new PersistenciaException("No existe un comprador con ese RUN.");
        }
    }

    public void eliminarComprador(String run) {
        if (!compradorDAO.eliminar(run)) {
            throw new PersistenciaException("No existe un comprador con ese RUN.");
        }
    }

    public Comprador buscarComprador(String run) {
        return compradorDAO.buscarPorRun(run);
    }

    public List<Comprador> listarCompradores() {
        return compradorDAO.listar();
    }

    private void validarComprador(Comprador c) {
        if (c == null) {
            throw new DatoInvalidoException("Debe ingresar los datos del comprador.");
        }
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new DatoInvalidoException("El nombre es obligatorio.");
        }
        if (c.getNombre().length() > 50) {
            throw new DatoInvalidoException("El nombre no puede superar los 50 caracteres.");
        }
        if (c.getRun() == null || !c.getRun().matches("\\d{7,8}-[0-9K]")) {
            throw new DatoInvalidoException(
                    "El RUN debe ir sin puntos, con guion y K mayúscula. Ejemplo: 12345678-K");
        }
        if (c.getTelefono() == null || !c.getTelefono().matches("\\d{9}")) {
            throw new DatoInvalidoException("El teléfono debe tener exactamente 9 dígitos.");
        }
    }
}

