package dev.tcg.poo_examen.model;

public class Comprador {
    private String run;  // RUN de rut, no de correr XD
    private String nombre;
    private String telefono;

    public Comprador(){
    }

    public Comprador(String run, String nombre, String telefono){
        this.run = run;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public String getRun() {
        return run;
    }

    public void setRun(String run) {
        this.run = run;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    @Override
    public String toString(){
        return nombre + "(" + run + ")";
    }
}
