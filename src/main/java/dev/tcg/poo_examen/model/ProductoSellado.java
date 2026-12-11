package dev.tcg.poo_examen.model;

import dev.tcg.poo_examen.exception.DatoInvalidoException;

public class ProductoSellado extends Coleccionable {
    private String conservacionProd;
    private int cantSobres;

    public ProductoSellado(){
        super();
    }

    public  ProductoSellado(String id, String nombre, double precio, int anioLanzamiento, String estado, Comprador comprador, String conservacionProd, int cantSobres){
        super(id, nombre, precio, anioLanzamiento, estado, comprador);
        if(cantSobres<= 0 || cantSobres >36){
            throw new DatoInvalidoException("La cantidad de sobres debe ser entre 1 y 36");
        }
        if (conservacionProd == null || conservacionProd.trim().isEmpty()) {
            throw new DatoInvalidoException("Debe indicar el estado de conservación del producto");
        }
        this.conservacionProd = conservacionProd;
        this.cantSobres = cantSobres;
    }

    public String getConservacionProd() {
        return conservacionProd;
    }

    public void setConservacionProd(String conservacionProd) {
        this.conservacionProd = conservacionProd;
    }

    public int getCantSobres() {
        return cantSobres;
    }

    public void setCantSobres(int cantSobres) {
        if (cantSobres <= 0 || cantSobres > 36){
            throw new DatoInvalidoException("La cantidad de sobres debe ser entre 1 y 36");
        }
        this.cantSobres = cantSobres;
    }

    @Override
    public String getTipo(){
        return "producto sellado";
    }

    @Override
    public  String getDetalle(){
        return conservacionProd + " | " + cantSobres + " sobres";
    }

    @Override
    public double calcularPrecioFinal() {
        double precioBase = 150000;
        if ("PRISTINO".equalsIgnoreCase(conservacionProd)) {
            return precioBase + 50000;
        }
        return precioBase;
    }


}
