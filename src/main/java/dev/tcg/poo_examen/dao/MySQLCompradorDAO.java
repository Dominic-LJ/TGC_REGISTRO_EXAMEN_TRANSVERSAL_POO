package dev.tcg.poo_examen.dao;
import dev.tcg.poo_examen.conexion.ConexionBD;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.Comprador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
public class MySQLCompradorDAO implements  CompradorDAO {
    @Override
    public boolean insertar(Comprador c) {
        String sql = "INSERT INTO cliente (run_clie, nom_clie, tel_clie) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getRun());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un comprador con ese RUN.", e);
            }
            throw new PersistenciaException("No se pudo registrar el comprador.", e);
        }
    }
    @Override
    public boolean actualizar(Comprador c) {
        String sql = "UPDATE cliente SET nom_clie = ?, tel_clie = ? WHERE run_clie = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getRun());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el comprador.", e);
        }
    }

    @Override
    public boolean eliminar(String run) {
        String sql = "DELETE FROM cliente WHERE run_clie = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, run);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            if (e.getErrorCode() == 1451) {   // tiene artículos asociados (clave foránea)
                throw new PersistenciaException(
                        "No se puede eliminar: el comprador tiene artículos asociados.", e);
            }
            throw new PersistenciaException("No se pudo eliminar el comprador.", e);
        }
    }

    @Override
    public Comprador buscarPorRun(String run) {
        String sql = "SELECT run_clie, nom_clie, tel_clie FROM cliente WHERE run_clie = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, run);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Comprador(rs.getString("run_clie"),
                            rs.getString("nom_clie"),
                            rs.getString("tel_clie"));
                }
                return null;   // no existe
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el comprador.", e);
        }
    }

    @Override
    public List<Comprador> listar() {
        String sql = "SELECT run_clie, nom_clie, tel_clie FROM cliente ORDER BY nom_clie";
        List<Comprador> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Comprador(rs.getString("run_clie"),
                        rs.getString("nom_clie"),
                        rs.getString("tel_clie")));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los compradores.", e);
        }
    }
}
