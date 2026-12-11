package dev.tcg.poo_examen.dao;
import dev.tcg.poo_examen.model.Coleccionable;
import java.util.List;

public interface ColeccionableDAO {

    boolean insertar(Coleccionable c);
    boolean actualizar(Coleccionable c);
    boolean eliminar(String id);
    List<Coleccionable> listar();
    String generarSiguienteId(int idTipo);
    boolean actualizarEstado(String id, int idEstado);
    boolean asignarComprador(String id, String run);

}
