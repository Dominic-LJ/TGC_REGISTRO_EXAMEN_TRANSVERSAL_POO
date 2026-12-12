package dev.tcg.poo_examen.model;

public abstract class Coleccionable  implements Actualizable{
    private String id;
    private String nombre;
    private double precio;
    private int anioLanzamiento;
    private String estado;
    private Comprador comprador;

    public Coleccionable(){
    }
    public Coleccionable(String id, String nombre, double precio, int anioLanzamiento, String estado, Comprador comprador){
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.anioLanzamiento = anioLanzamiento;
        this.estado = estado;
        this.comprador = comprador;

    }
    //metodos abstractos
    public abstract String getTipo();
    public abstract String getDetalle();
    public abstract double calcularPrecioFinal();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    public int getAnioLanzamiento() {
        return anioLanzamiento;
    }

    public void setAnioLanzamiento(int anioLanzamiento) {
        this.anioLanzamiento = anioLanzamiento;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Comprador getComprador() {
        return comprador;
    }

    public void setComprador(Comprador comprador) {
        this.comprador = comprador;
    }

    @Override
    public void actualizarDatos(String nombre, double precio, int anioLanzamiento, String estado) {
        setNombre(nombre);
        setPrecio(precio);
        setAnioLanzamiento(anioLanzamiento);
        setEstado(estado);
    }

    //mostrar nombreen tabla javafx
    public String getNombreCliente(){
        return (comprador!= null) ? comprador.getNombre(): "sin cliente";
    }
}
