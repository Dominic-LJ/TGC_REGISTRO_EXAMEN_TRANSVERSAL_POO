package dev.tcg.poo_examen.model;

import dev.tcg.poo_examen.exception.DatoInvalidoException;

public class CartaGradeada extends Coleccionable{
    private String empresaCert; // empresa certificadora
    private double nota;

    public CartaGradeada(){
        super(); //es para llamar al constructor de la clase(Coleccionable) desde la clase hija (CartaGradeada). juro q no es ia, desps se me olvida q puse
    }

    public CartaGradeada(String id, String nombre, double precio, int anioLanzamiento, String estado, Comprador comprador, String empresaCert, double nota){
        super(id, nombre, precio, anioLanzamiento, estado, comprador);
        if (precio < 25000 || precio > 500000) {
            throw new DatoInvalidoException("El precio base de la carta gradeada no puede ser mayor que $500.000 o menor que $25.000");
        }
        this.empresaCert = empresaCert;
        this.nota = nota;
    }

    public String getEmpresaCert() {
        return empresaCert;
    }

    public void setEmpresaCert(String empresaCert) {
        this.empresaCert = empresaCert;
    }

    public double getNota() {
        return nota;
    }

    public void setNota(double nota) {
        this.nota = nota;
    }

    @Override
    public void setPrecio(double precio){
        if (precio < 25000 || precio > 500000){
            throw new DatoInvalidoException("El precio de la carta gradeada debe ser entre $25.000 y $500.000");
        }
        super.setPrecio(precio);
    }

    @Override
    public String getTipo(){
        return "carta gradeada";
    }

    @Override
    public String getDetalle(){
        return empresaCert + "| nota" + nota;
    }

    @Override
    public double calcularPrecioFinal(){
        double extra = 0;
        if (nota > 7.0){
            extra = (nota - 7.0) * 5000;
        }
        return getPrecio()+extra;
    }

}
