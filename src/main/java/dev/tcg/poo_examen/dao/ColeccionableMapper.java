package dev.tcg.poo_examen.dao;

import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.CartaSuelta;
import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.Comprador;
import dev.tcg.poo_examen.model.ProductoSellado;

import java.sql.ResultSet;
import java.sql.SQLException;

public class ColeccionableMapper {

    public static Coleccionable mapear(ResultSet rs) throws SQLException {
        String id = rs.getString("id_cart_colec");
        String nombre = rs.getString("nom_cart_colec");
        double precio = rs.getInt("prec_cart_colec");
        int anio = rs.getInt("anio_lanz_cart_colec");
        String estado = rs.getString("nom_est_sto");
        int tipoId = rs.getInt("TIPO_COLECCIONABLE_id_tip_col");

        Comprador comprador = null;
        String runCliente = rs.getString("CLIENTE_run_clie");
        if (runCliente != null) {
            comprador = new Comprador(
                    runCliente,
                    rs.getString("nom_clie"),
                    rs.getString("tel_clie")
            );
        }

        switch (tipoId) {
            case 1:
                return new CartaSuelta(
                        id, nombre, precio, anio, estado, comprador,
                        rs.getString("elem_cart_suel"),
                        rs.getBoolean("es_holo_cart_suel")
                );
            case 2:
                return new CartaGradeada(
                        id, nombre, precio, anio, estado, comprador,
                        rs.getString("emp_carta_grad"),
                        rs.getDouble("nota_carta_grad")
                );
            case 3:
                return new ProductoSellado(
                        id, nombre, precio, anio, estado, comprador,
                        rs.getString("est_prod_sell"),
                        rs.getInt("cant_sobr_prod_sell")
                );
            default:
                throw new SQLException("Tipo de coleccionable desconocido: " + tipoId);
        }
    }
}