package dev.tcg.poo_examen.dao;
import dev.tcg.poo_examen.model.Comprador;
import java.util.List;

public interface CompradorDAO {
    boolean insertar(Comprador c);
    boolean actualizar(Comprador c);
    boolean eliminar(String run);
    Comprador buscarPorRun(String run);
    List<Comprador> listar();

}
