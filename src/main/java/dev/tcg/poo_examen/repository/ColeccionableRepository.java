package dev.tcg.poo_examen.repository;

import dev.tcg.poo_examen.dao.ColeccionableDAO;
import dev.tcg.poo_examen.dao.CompradorDAO;
import dev.tcg.poo_examen.exception.DatoInvalidoException;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.Coleccionable;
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

    //coleccionable
    public void registrarColeccionable(Coleccionable c) {
        validarColeccionable(c);
        if (!coleccionableDAO.insertar(c)) {
            throw new PersistenciaException("No se pudo registrar el coleccionable.");
        }
    }

    public void editarColeccionable(Coleccionable c) {
        validarColeccionable(c);
        if (!coleccionableDAO.actualizar(c)) {
            throw new PersistenciaException("No existe un coleccionable con ese ID.");
        }
    }

    public void eliminarColeccionable(String id) {
        if (!coleccionableDAO.eliminar(id)) {
            throw new PersistenciaException("No existe un coleccionable con ese ID.");
        }
    }

    public Coleccionable buscarColeccionable(String id) {
        return coleccionableDAO.buscarPorId(id);
    }

    public List<Coleccionable> listarColeccionables() {
        return coleccionableDAO.listar();
    }

    public void venderColeccionable(Coleccionable c, Comprador comprador) {
        if (c == null) {
            throw new DatoInvalidoException("Debe seleccionar un artículo de la tabla.");
        }
        if (comprador == null) {
            throw new DatoInvalidoException("Debe cargar un cliente válido antes de vender.");
        }
        c.setComprador(comprador);
        c.setEstado("Listo para retiro");
        if (!coleccionableDAO.actualizar(c)) {
            throw new PersistenciaException("No se pudo completar la venta del artículo.");
        }
    }

    // R4: 10% de descuento si el comprador tiene 3 o más artículos
    public double calcularPrecioConDescuento(Coleccionable c) {
        double precioFinal = c.calcularPrecioFinal();
        if (c.getComprador() != null) {
            int cantidad = coleccionableDAO.contarPorComprador(c.getComprador().getRun());
            if (cantidad >= 3) {
                return precioFinal * 0.90;
            }
        }
        return precioFinal;
    }

    private void validarColeccionable(Coleccionable c) {
        if (c == null) {
            throw new DatoInvalidoException("Debe ingresar los datos del coleccionable.");
        }
        if (c.getNombre() == null || c.getNombre().isBlank()) {
            throw new DatoInvalidoException("El nombre del producto es obligatorio.");
        }
        if (c.getNombre().length() > 50) {
            throw new DatoInvalidoException("El nombre no puede superar los 50 caracteres.");
        }
        if (c.getPrecio() < 0) {
            throw new DatoInvalidoException("El precio no puede ser negativo.");
        }
        if (c.getAnioLanzamiento() < 1996 || c.getAnioLanzamiento() > 2026) {
            throw new DatoInvalidoException("El año de lanzamiento debe estar entre 1996 y 2026.");
        }
        if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            if (cg.getNota() < 1.0 || cg.getNota() > 10.0) {
                throw new DatoInvalidoException("La nota debe estar entre 1,0 y 10,0.");
            }
            if (cg.getEmpresaCert() == null || cg.getEmpresaCert().isBlank()) {
                throw new DatoInvalidoException("Debe ingresar la empresa certificadora.");
            }
        }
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

