package dev.tcg.poo_examen.dao;

import dev.tcg.poo_examen.conexion.ConexionBD;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.CartaSuelta;
import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.Comprador;
import dev.tcg.poo_examen.model.ProductoSellado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MySQLColeccionableDAO implements ColeccionableDAO {


    private static final String ID_ESTADO_POR_NOMBRE =
            "(SELECT id_est_sto FROM ESTADO_STOCK WHERE nom_est_sto = ?)";

    @Override
    public boolean insertar(Coleccionable c) {
        String sql = "INSERT INTO COLECCIONABLE (id_cart_colec, nom_cart_colec, prec_cart_colec, "
                + "anio_lanz_cart_colec, CLIENTE_run_clie, ESTADO_STOCK_id_est_sto, "
                + "TIPO_COLECCIONABLE_id_tip_col) VALUES (?, ?, ?, ?, ?, " + ID_ESTADO_POR_NOMBRE + ", ?)";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, c.getId());
                ps.setString(2, c.getNombre());
                ps.setInt(3, (int) Math.round(c.getPrecio()));
                ps.setInt(4, c.getAnioLanzamiento());
                asignarComprador(ps, 5, c.getComprador());
                ps.setString(6, c.getEstado());
                ps.setInt(7, idTipo(c));
                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
                insertarHijo(con, c);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new PersistenciaException("Ya existe un articulo con ese identificador.", e);
            }
            throw new PersistenciaException("No se pudo registrar el articulo.", e);
        }
    }

    private void insertarHijo(Connection con, Coleccionable c) throws SQLException {
        if (c instanceof CartaSuelta) {
            CartaSuelta cs = (CartaSuelta) c;
            String sql = "INSERT INTO CARTA_SUELTA (id_cart_colec, elem_cart_suel, es_holo_cart_suel) "
                    + "VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cs.getId());
                ps.setString(2, cs.getElemento());
                ps.setBoolean(3, cs.isEsHolo());
                ps.executeUpdate();
            }
        } else if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            String sql = "INSERT INTO CARTA_GRADEADA (id_cart_colec, nota_carta_grad, emp_carta_grad) "
                    + "VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cg.getId());
                ps.setDouble(2, cg.getNota());
                ps.setString(3, cg.getEmpresaCert());
                ps.executeUpdate();
            }
        } else if (c instanceof ProductoSellado) {
            ProductoSellado ps2 = (ProductoSellado) c;
            String sql = "INSERT INTO PRODUCTO_SELLADO (id_cart_colec, cant_sobr_prod_sell, est_prod_sell) "
                    + "VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, ps2.getId());
                ps.setInt(2, ps2.getCantSobres());
                ps.setString(3, ps2.getConservacionProd());
                ps.executeUpdate();
            }
        } else {
            throw new IllegalArgumentException("Tipo de coleccionable no soportado.");
        }
    }

    @Override
    public List<Coleccionable> listar() {
        List<Coleccionable> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(ColeccionableMapper.SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(ColeccionableMapper.mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar el inventario.", e);
        }
    }

    @Override
    public boolean actualizar(Coleccionable c) {
        String sql = "UPDATE COLECCIONABLE SET nom_cart_colec = ?, prec_cart_colec = ?, "
                + "anio_lanz_cart_colec = ?, CLIENTE_run_clie = ?, "
                + "ESTADO_STOCK_id_est_sto = " + ID_ESTADO_POR_NOMBRE + " WHERE id_cart_colec = ?";
        try (Connection con = ConexionBD.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, c.getNombre());
                ps.setInt(2, (int) Math.round(c.getPrecio()));
                ps.setInt(3, c.getAnioLanzamiento());
                asignarComprador(ps, 4, c.getComprador());
                ps.setString(5, c.getEstado());
                ps.setString(6, c.getId());
                if (ps.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
                actualizarHijo(con, c);
                con.commit();
                return true;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el articulo.", e);
        }
    }

    private void actualizarHijo(Connection con, Coleccionable c) throws SQLException {
        if (c instanceof CartaSuelta) {
            CartaSuelta cs = (CartaSuelta) c;
            String sql = "UPDATE CARTA_SUELTA SET elem_cart_suel = ?, es_holo_cart_suel = ? "
                    + "WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cs.getElemento());
                ps.setBoolean(2, cs.isEsHolo());
                ps.setString(3, cs.getId());
                ps.executeUpdate();
            }
        } else if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            String sql = "UPDATE CARTA_GRADEADA SET nota_carta_grad = ?, emp_carta_grad = ? "
                    + "WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, cg.getNota());
                ps.setString(2, cg.getEmpresaCert());
                ps.setString(3, cg.getId());
                ps.executeUpdate();
            }
        } else if (c instanceof ProductoSellado) {
            ProductoSellado pr = (ProductoSellado) c;
            String sql = "UPDATE PRODUCTO_SELLADO SET cant_sobr_prod_sell = ?, est_prod_sell = ? "
                    + "WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, pr.getCantSobres());
                ps.setString(2, pr.getConservacionProd());
                ps.setString(3, pr.getId());
                ps.executeUpdate();
            }
        }
    }

    @Override
    public boolean eliminar(String id) {

        String sql = "DELETE FROM COLECCIONABLE WHERE id_cart_colec = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo eliminar el articulo.", e);
        }
    }

    @Override
    public String generarSiguienteId(int idTipo) {
        String sql = "SELECT MAX(id_cart_colec) FROM COLECCIONABLE WHERE TIPO_COLECCIONABLE_id_tip_col = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idTipo);
            try (ResultSet rs = ps.executeQuery()) {
                int siguiente = 1;
                if (rs.next() && rs.getString(1) != null) {
                    String maximo = rs.getString(1);
                    siguiente = Integer.parseInt(maximo.substring(6)) + 1;
                }
                return String.format("TCG-%d-%03d", idTipo, siguiente);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo generar el identificador.", e);
        }
    }

    @Override
    public boolean actualizarEstado(String id, int idEstado) {
        String sql = "UPDATE COLECCIONABLE SET ESTADO_STOCK_id_est_sto = ? WHERE id_cart_colec = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idEstado);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo actualizar el estado.", e);
        }
    }

    @Override
    public boolean asignarComprador(String id, String run) {
        String sql = "UPDATE COLECCIONABLE SET CLIENTE_run_clie = ? WHERE id_cart_colec = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, run);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo asignar el comprador.", e);
        }
    }

    private int idTipo(Coleccionable c) {
        if (c instanceof CartaSuelta) return 1;
        if (c instanceof CartaGradeada) return 2;
        if (c instanceof ProductoSellado) return 3;
        throw new IllegalArgumentException("Tipo de coleccionable no soportado.");
    }

    private void asignarComprador(PreparedStatement ps, int indice, Comprador comprador)
            throws SQLException {
        if (comprador == null) {
            ps.setNull(indice, Types.VARCHAR);
        } else {
            ps.setString(indice, comprador.getRun());
        }
    }
}