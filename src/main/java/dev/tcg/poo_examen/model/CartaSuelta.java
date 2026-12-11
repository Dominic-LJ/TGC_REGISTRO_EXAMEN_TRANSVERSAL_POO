package dev.tcg.poo_examen.model;

import dev.tcg.poo_examen.exception.DatoInvalidoException;

public class CartaSuelta extends Coleccionable{
    private String elemento;
    private boolean esHolo;

    public CartaSuelta(){
    }

    public CartaSuelta(String id, String nombre, double precio, int anioLanzamiento, String estado, Comprador comprador, String elemento, boolean esHolo){
        super(id, nombre, precio, anioLanzamiento, estado, comprador);
        if (precio < 100 || precio > 150000){
            throw new DatoInvalidoException("El precio base de una carta suelta debe estaar entre $100 y $150.000.");
        }
        if (elemento == null || elemento.trim().isEmpty()){
            throw new DatoInvalidoException("Debe seleccionar un elemento");
        }
        this.elemento = elemento;
        this.esHolo = esHolo;
    }

    public String getElemento() {
        return elemento;
    }

    public void setElemento(String elemento) {
        this.elemento = elemento;
    }

    public boolean isEsHolo() {
        return esHolo;
    }

    public void setEsHolo(boolean esHolo) {
        this.esHolo = esHolo;
    }

    @Override
    public void setPrecio(double precio) {
        if (precio < 100 || precio > 150000) {
            throw new DatoInvalidoException("El precio base de una carta suelta debe estaar entre $100 y $150.000.");
        }
        super.setPrecio(precio);
    }

    @Override
    public String getTipo(){
        return "carta suelta";
    }

    @Override
    public String getDetalle(){
        String holoTexto = esHolo ? "Holografica" : "No holografica";
        return elemento + " | " + holoTexto;
    }

    @Override
    public double calcularPrecioFinal(){
        return getPrecio() * 1.20; // porque precio base +20% de margen.....
    }

}
