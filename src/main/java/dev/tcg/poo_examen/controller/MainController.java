package dev.tcg.poo_examen.controller;

import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.Comprador;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

public class
MainController {
    @FXML
    private Label lblTitulo;

    @FXML
    private VBox contenedorPrincipal;

    @FXML
    private HBox boxBusqueda;

    @FXML
    private TextField txtBusqueda;

    @FXML
    private TableView<Coleccionable> tablaProductos;

    @FXML
    private TableColumn<Coleccionable, Integer> Id;

    @FXML
    private TableColumn<Coleccionable, String> colTipo;

    @FXML
    private TableColumn<Coleccionable, String> colNombre;

    @FXML
    private TableColumn<Coleccionable, String> colDetalle;

    @FXML
    private TableColumn<Coleccionable, String> colCliente;

    @FXML
    private TableColumn<Coleccionable, String> colEstado;

    @FXML
    private TableColumn<Coleccionable, Integer> colPrecio;

    @FXML
    private TableColumn<Coleccionable, Integer> colPrecioFinal;

    @FXML
    private VBox boxCliente;

    @FXML
    private HBox boxBuscarCliente;

    @FXML
    private TextField txtRutCliente;

    @FXML
    private HBox boxDatosCliente;

    @FXML
    private Label lblClienteEtiqueta;

    @FXML
    private Label lblClienteNombre;

    @FXML
    private Label lblClienteTelefono;

    @FXML
    private HBox boxAcciones;

    @FXML
    private Button btnRegistrar;

    @FXML
    private Button btnEditar;

    @FXML
    private Button btnEliminar;

    @FXML
    private Button btnVender;

    @FXML
    private Button btnGestionarClientes;

    @FXML
    private Button btnAvanzarEstado;

    //alerta
    @FXML
    private Label lblAlertas;

    private final ObservableList<Coleccionable> datosProductos = FXCollections.observableArrayList();
    private FilteredList<Coleccionable> productosFiltrados;

    @FXML
    public void initialize() {
        productosFiltrados = new FilteredList<>(datosProductos, item -> true);
        tablaProductos.setItems(productosFiltrados);

        configurarColumnas();
        configurarFiltro();
    }

    private void configurarColumnas() {
        //enlazar cada columna con los getters de Coleccionable
    }

    private void configurarFiltro() {
        txtBusqueda.textProperty().addListener((obs, oldVal, newVal) -> {
            String texto = (newVal == null) ? "" : newVal.trim().toLowerCase();
            productosFiltrados.setPredicate(item -> {
                if (texto.isEmpty()) {
                    return true;
                }
                return String.valueOf(item).toLowerCase().contains(texto);
            });
        });
    }





    @FXML
    private void onRegistrar(ActionEvent actionEvent) {
        lblAlertas.setText("ALERTAS: Registrar coleccionable");
    }

    @FXML
    private void onEditar(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento en la tabla para editar.");
            return;
        }
        lblAlertas.setText("ALERTAS: Editando elemento seleccionado.");
    }

    @FXML
    private void onEliminar(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento en la tabla para eliminar.");
            return;
        }
        lblAlertas.setText("ALERTAS: Eliminando elemento seleccionado.");
    }

    @FXML
    private void onVender(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento para vender.");
            return;
        }
        lblAlertas.setText("ALERTAS: Procesando venta.");
    }

    @FXML
    private void onGestionarClientes(ActionEvent actionEvent) {
        lblAlertas.setText("ALERTAS: Gestionar clientes.");
    }

    @FXML
    private void onAvanzarEstado(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento para avanzar su estado.");
            return;
        }
        lblAlertas.setText("ALERTAS: Avanzando estado del elemento.");
    }

    protected void mostrarComprador(Comprador comprador) {
        if (comprador == null) {
            lblClienteNombre.setText("");
            lblClienteTelefono.setText("Tel:");
            return;
        }
        lblClienteNombre.setText(comprador.toString());
    }

}
