package dev.tcg.poo_examen.dao;
import java.sql.ResultSet;
import java.sql.SQLException;
import dev.tcg.poo_examen.model.*;


public class ColeccionableMapper {
    public static final String SQL_LISTAR =
            "SELECT c.id_cart_colec, c.nom_cart_colec, c.prec_cart_colec, " +
                    "       c.anio_lanz_cart_colec, c.ESTADO_STOCK_id_est_sto, " +
                    "       c.TIPO_COLECCIONABLE_id_tip_col, " +
                    "       cl.run_clie, cl.nom_clie, cl.tel_clie, " +
                    "       cs.elem_cart_suel, cs.es_holo_cart_suel, " +
                    "       cg.nota_carta_grad, cg.emp_carta_grad, " +
                    "       ps.cant_sobr_prod_sell, ps.est_prod_sell " +
                    "FROM COLECCIONABLE c " +
                    "LEFT JOIN CLIENTE cl ON c.CLIENTE_run_clie = cl.run_clie " +
                    "LEFT JOIN CARTA_SUELTA cs ON c.id_cart_colec = cs.id_cart_colec " +
                    "LEFT JOIN CARTA_GRADEADA cg ON c.id_cart_colec = cg.id_cart_colec " +
                    "LEFT JOIN PRODUCTO_SELLADO ps ON c.id_cart_colec = ps.id_cart_colec " +
                    "ORDER BY c.id_cart_colec";

    private ColeccionableMapper() { }

    public static Coleccionable mapear(ResultSet rs) throws SQLException {
        String id = rs.getString("id_cart_colec");
        String nombre = rs.getString("nom_cart_colec");
        int precio = rs.getInt("prec_cart_colec");
        int anio = rs.getInt("anio_lanz_cart_colec");
        String idEstado = rs.getString("ESTADO_STOCK_id_est_sto");
        int idTipo = rs.getInt("TIPO_COLECCIONABLE_id_tip_col");


        Comprador comprador = null;
        String run = rs.getString("run_clie");
        if (run != null) {
            comprador = new Comprador(run, rs.getString("nom_clie"), rs.getString("tel_clie"));
        }

        switch (idTipo) {
            case 1:
                return new CartaSuelta(id, nombre, precio, anio, idEstado, comprador,
                        rs.getString("elem_cart_suel"),
                        rs.getBoolean("es_holo_cart_suel"));
            case 2:
                return new CartaGradeada(id, nombre, precio, anio, idEstado, comprador,
                        rs.getString("emp_carta_grad"),
                        rs.getDouble("nota_carta_grad"));

            case 3:
                return new ProductoSellado(id, nombre, precio, anio, idEstado, comprador,
                        rs.getString("est_prod_sell"),
                        rs.getInt("cant_sobr_prod_sell"));

            default:
                throw new SQLException("Tipo de coleccionable desconocido: " + idTipo);
        }
    }
}
