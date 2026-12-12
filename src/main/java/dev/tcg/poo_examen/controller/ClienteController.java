package dev.tcg.poo_examen.controller;

import dev.tcg.poo_examen.model.Comprador;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import dev.tcg.poo_examen.exception.DatoInvalidoException;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.repository.ColeccionableRepository;
import javafx.scene.control.Alert;

public class ClienteController {

    @FXML
    private TextField txtNombreCliente;

    @FXML
    private TextField txtRunCliente;

    @FXML
    private TextField txtTelefonoCliente;

    @FXML
    private TableView<Comprador> tablaClientes;

    @FXML
    private TableColumn<Comprador, String> colRun;

    @FXML
    private TableColumn<Comprador, String> colNombreCliente;

    @FXML
    private TableColumn<Comprador, String> colTelefono;

    @FXML
    private Button btnGuardarCliente;

    @FXML
    private Button btnLimpiarCliente;

    @FXML
    private Button btnEliminarCliente;

    private final ObservableList<Comprador> clientes = FXCollections.observableArrayList();
    private ColeccionableRepository repositorio;

    @FXML
    public void initialize() {
        colRun.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getRun())));
        colNombreCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getNombre())));
        colTelefono.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getTelefono())));

        tablaClientes.setItems(clientes);

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, seleccionado) -> {
            if (seleccionado != null) {
                txtRunCliente.setText(nullSeguro(seleccionado.getRun()));
                txtNombreCliente.setText(nullSeguro(seleccionado.getNombre()));
                txtTelefonoCliente.setText(nullSeguro(seleccionado.getTelefono()));
            }
        });
    }

    public void setRepositorio(ColeccionableRepository repositorio) {
        this.repositorio = repositorio;
        cargarClientesDesdeBD();
    }

    private void cargarClientesDesdeBD() {
        if (repositorio == null) {
            return;
        }
        try {
            clientes.setAll(repositorio.listarCompradores());
            tablaClientes.refresh();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de base de datos", e.getMessage());
        }
    }


    @FXML
    private void onGuardarCliente(ActionEvent event) {
        String run = texto(txtRunCliente).toUpperCase();
        String nombre = texto(txtNombreCliente);
        String telefono = texto(txtTelefonoCliente);

        try {
            Comprador comprador = new Comprador(run, nombre, telefono);
            Comprador seleccionado = tablaClientes.getSelectionModel().getSelectedItem();

            if (seleccionado != null && txtRunCliente.isDisable()) {
                repositorio.editarComprador(comprador);
            } else {
                repositorio.registrarComprador(comprador);
            }

            cargarClientesDesdeBD();
            limpiarCampos();
        } catch (DatoInvalidoException e) {
            mostrarAlerta(Alert.AlertType.WARNING, "Datos inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onLimpiarCliente(ActionEvent event) {
        limpiarCampos();
    }

    @FXML
    private void onEliminarCliente(ActionEvent event) {
        Comprador seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Sin selección", "Selecciona un cliente de la tabla para eliminar.");
            return;
        }
        try {
            repositorio.eliminarComprador(seleccionado.getRun());
            cargarClientesDesdeBD();
            limpiarCampos();
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "No se puede eliminar", e.getMessage());
        }
    }



    private void limpiarCampos() {
        txtRunCliente.clear();
        txtRunCliente.setDisable(false);
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
        tablaClientes.getSelectionModel().clearSelection();
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private String texto(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String nullSeguro(String valor) {
        return valor == null ? "" : valor;
    }
}