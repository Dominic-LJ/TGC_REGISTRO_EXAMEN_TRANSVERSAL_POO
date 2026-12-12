package dev.tcg.poo_examen.dao;

import dev.tcg.poo_examen.model.Coleccionable;
import java.util.List;

public interface ColeccionableDAO {
    boolean insertar(Coleccionable coleccionable);
    boolean actualizar(Coleccionable coleccionable);
    boolean eliminar(String id);
    Coleccionable buscarPorId(String id);
    List<Coleccionable> listar();
    int contarPorComprador(String runComprador);
}
