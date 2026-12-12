package dev.tcg.poo_examen.dao;

import dev.tcg.poo_examen.conexion.ConexionBD;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.CartaSuelta;
import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.ProductoSellado;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MySQLColeccionableDAO implements ColeccionableDAO {

    private static final String SELECT_BASE =
            "SELECT c.id_cart_colec, " +
                    "       c.nom_cart_colec, " +
                    "       c.prec_cart_colec, " +
                    "       c.anio_lanz_cart_colec, " +
                    "       c.CLIENTE_run_clie, " +
                    "       cl.nom_clie, " +
                    "       cl.tel_clie, " +
                    "       c.ESTADO_STOCK_id_est_sto, " +
                    "       es.nom_est_sto, " +
                    "       c.TIPO_COLECCIONABLE_id_tip_col, " +
                    "       cs.elem_cart_suel, " +
                    "       cs.es_holo_cart_suel, " +
                    "       cg.nota_carta_grad, " +
                    "       cg.emp_carta_grad, " +
                    "       ps.cant_sobr_prod_sell, " +
                    "       ps.est_prod_sell " +
                    "FROM COLECCIONABLE c " +
                    "JOIN ESTADO_STOCK es ON c.ESTADO_STOCK_id_est_sto = es.id_est_sto " +
                    "LEFT JOIN CLIENTE cl ON c.CLIENTE_run_clie = cl.run_clie " +
                    "LEFT JOIN CARTA_SUELTA cs ON c.id_cart_colec = cs.id_cart_colec " +
                    "LEFT JOIN CARTA_GRADEADA cg ON c.id_cart_colec = cg.id_cart_colec " +
                    "LEFT JOIN PRODUCTO_SELLADO ps ON c.id_cart_colec = ps.id_cart_colec ";

    @Override
    public boolean insertar(Coleccionable c) {
        String sqlPadre =
                "INSERT INTO COLECCIONABLE " +
                        "(id_cart_colec, nom_cart_colec, prec_cart_colec, anio_lanz_cart_colec, " +
                        " CLIENTE_run_clie, ESTADO_STOCK_id_est_sto, TIPO_COLECCIONABLE_id_tip_col) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            int tipoId = obtenerIdTipo(c);
            if (c.getId() == null || c.getId().isBlank()) {
                c.setId(generarSiguienteId(con, tipoId));
            }

            try (PreparedStatement psPadre = con.prepareStatement(sqlPadre)) {
                psPadre.setString(1, c.getId());
                psPadre.setString(2, c.getNombre());
                psPadre.setInt(3, (int) Math.round(c.getPrecio()));
                psPadre.setInt(4, c.getAnioLanzamiento());
                if (c.getComprador() != null) {
                    psPadre.setString(5, c.getComprador().getRun());
                } else {
                    psPadre.setNull(5, Types.VARCHAR);
                }
                psPadre.setInt(6, obtenerIdEstado(c.getEstado()));
                psPadre.setInt(7, tipoId);

                if (psPadre.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            if (!insertarSubtipo(con, c)) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            rollbackSilencioso(con);
            throw new PersistenciaException("No se pudo registrar el coleccionable.", e);
        } finally {
            cerrarConexion(con);
        }
    }

    @Override
    public boolean actualizar(Coleccionable c) {
        String sqlPadre =
                "UPDATE COLECCIONABLE " +
                        "SET nom_cart_colec = ?, " +
                        "    prec_cart_colec = ?, " +
                        "    anio_lanz_cart_colec = ?, " +
                        "    CLIENTE_run_clie = ?, " +
                        "    ESTADO_STOCK_id_est_sto = ? " +
                        "WHERE id_cart_colec = ?";

        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            try (PreparedStatement psPadre = con.prepareStatement(sqlPadre)) {
                psPadre.setString(1, c.getNombre());
                psPadre.setInt(2, (int) Math.round(c.getPrecio()));
                psPadre.setInt(3, c.getAnioLanzamiento());
                if (c.getComprador() != null) {
                    psPadre.setString(4, c.getComprador().getRun());
                } else {
                    psPadre.setNull(4, Types.VARCHAR);
                }
                psPadre.setInt(5, obtenerIdEstado(c.getEstado()));
                psPadre.setString(6, c.getId());

                if (psPadre.executeUpdate() == 0) {
                    con.rollback();
                    return false;
                }
            }

            if (!actualizarSubtipo(con, c)) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            rollbackSilencioso(con);
            throw new PersistenciaException("No se pudo actualizar el coleccionable.", e);
        } finally {
            cerrarConexion(con);
        }
    }

    @Override
    public boolean eliminar(String id) {
        Connection con = null;
        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            String[] tablasHijas = {"CARTA_SUELTA", "CARTA_GRADEADA", "PRODUCTO_SELLADO"};
            for (String tabla : tablasHijas) {
                try (PreparedStatement psHija = con.prepareStatement(
                        "DELETE FROM " + tabla + " WHERE id_cart_colec = ?")) {
                    psHija.setString(1, id);
                    psHija.executeUpdate();
                }
            }

            int filasAfectadas;
            try (PreparedStatement psPadre = con.prepareStatement(
                    "DELETE FROM COLECCIONABLE WHERE id_cart_colec = ?")) {
                psPadre.setString(1, id);
                filasAfectadas = psPadre.executeUpdate();
            }

            if (filasAfectadas == 0) {
                con.rollback();
                return false;
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            rollbackSilencioso(con);
            throw new PersistenciaException("No se pudo eliminar el coleccionable.", e);
        } finally {
            cerrarConexion(con);
        }
    }

    @Override
    public Coleccionable buscarPorId(String id) {
        String sql = SELECT_BASE + "WHERE c.id_cart_colec = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return ColeccionableMapper.mapear(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo buscar el coleccionable.", e);
        }
    }

    @Override
    public List<Coleccionable> listar() {
        String sql = SELECT_BASE + "ORDER BY c.id_cart_colec";
        List<Coleccionable> lista = new ArrayList<>();
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(ColeccionableMapper.mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo listar los coleccionables.", e);
        }
    }

    @Override
    public int contarPorComprador(String runComprador) {
        String sql = "SELECT COUNT(*) FROM COLECCIONABLE WHERE CLIENTE_run_clie = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, runComprador);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo contar los artículos del comprador.", e);
        }
    }

    private boolean insertarSubtipo(Connection con, Coleccionable c) throws SQLException {
        if (c instanceof CartaSuelta) {
            CartaSuelta cs = (CartaSuelta) c;
            String sql = "INSERT INTO CARTA_SUELTA (id_cart_colec, elem_cart_suel, es_holo_cart_suel) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cs.getId());
                ps.setString(2, cs.getElemento());
                ps.setBoolean(3, cs.isEsHolo());
                return ps.executeUpdate() > 0;
            }
        } else if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            String sql = "INSERT INTO CARTA_GRADEADA (id_cart_colec, nota_carta_grad, emp_carta_grad) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cg.getId());
                ps.setDouble(2, cg.getNota());
                ps.setString(3, cg.getEmpresaCert());
                return ps.executeUpdate() > 0;
            }
        } else if (c instanceof ProductoSellado) {
            ProductoSellado psell = (ProductoSellado) c;
            String sql = "INSERT INTO PRODUCTO_SELLADO (id_cart_colec, cant_sobr_prod_sell, est_prod_sell) VALUES (?, ?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, psell.getId());
                ps.setInt(2, psell.getCantSobres());
                ps.setString(3, psell.getConservacionProd());
                return ps.executeUpdate() > 0;
            }
        }
        return false;
    }

    private boolean actualizarSubtipo(Connection con, Coleccionable c) throws SQLException {
        if (c instanceof CartaSuelta) {
            CartaSuelta cs = (CartaSuelta) c;
            String sql = "UPDATE CARTA_SUELTA SET elem_cart_suel = ?, es_holo_cart_suel = ? WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, cs.getElemento());
                ps.setBoolean(2, cs.isEsHolo());
                ps.setString(3, cs.getId());
                return ps.executeUpdate() > 0;
            }
        } else if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            String sql = "UPDATE CARTA_GRADEADA SET nota_carta_grad = ?, emp_carta_grad = ? WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setDouble(1, cg.getNota());
                ps.setString(2, cg.getEmpresaCert());
                ps.setString(3, cg.getId());
                return ps.executeUpdate() > 0;
            }
        } else if (c instanceof ProductoSellado) {
            ProductoSellado psell = (ProductoSellado) c;
            String sql = "UPDATE PRODUCTO_SELLADO SET cant_sobr_prod_sell = ?, est_prod_sell = ? WHERE id_cart_colec = ?";
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setInt(1, psell.getCantSobres());
                ps.setString(2, psell.getConservacionProd());
                ps.setString(3, psell.getId());
                return ps.executeUpdate() > 0;
            }
        }
        return false;
    }

    private String generarSiguienteId(Connection con, int tipoId) throws SQLException {
        String sql =
                "SELECT id_cart_colec FROM COLECCIONABLE " +
                        "WHERE TIPO_COLECCIONABLE_id_tip_col = ? " +
                        "ORDER BY id_cart_colec DESC LIMIT 1";
        int siguiente = 1;
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, tipoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String ultimo = rs.getString(1);
                    siguiente = Integer.parseInt(ultimo.substring(6)) + 1;
                }
            }
        }
        return String.format("TCG-%d-%03d", tipoId, siguiente);
    }

    private int obtenerIdTipo(Coleccionable c) {
        if (c instanceof CartaSuelta) return 1;
        if (c instanceof CartaGradeada) return 2;
        if (c instanceof ProductoSellado) return 3;
        throw new IllegalArgumentException("Subtipo de coleccionable no soportado.");
    }

    private int obtenerIdEstado(String estado) {
        if (estado == null) return 1;
        switch (estado.trim().toLowerCase()) {
            case "en bodega":
                return 1;
            case "en venta":
                return 2;
            case "listo para retiro":
                return 3;
            case "entregado":
                return 4;
            default:
                return 1;
        }
    }

    private void rollbackSilencioso(Connection con) {
        if (con != null) {
            try {
                con.rollback();
            } catch (SQLException ignored) {
            }
        }
    }

    private void cerrarConexion(Connection con) {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (SQLException ignored) {
            }
        }
    }
}