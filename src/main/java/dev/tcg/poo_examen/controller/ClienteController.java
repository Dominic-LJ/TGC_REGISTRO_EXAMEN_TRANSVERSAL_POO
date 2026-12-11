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

    private ObservableList<Comprador> clientes = FXCollections.observableArrayList();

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

    public void setClientes(ObservableList<Comprador> clientes) {
        if (clientes != null) {
            this.clientes = clientes;
            tablaClientes.setItems(this.clientes);
        }
    }

    public ObservableList<Comprador> getClientes() {
        return clientes;
    }

    @FXML
    private void onGuardarCliente(ActionEvent event) {
        String run = texto(txtRunCliente);
        String nombre = texto(txtNombreCliente);
        String telefono = texto(txtTelefonoCliente);

        if (run.isEmpty() || nombre.isEmpty()) {
            return;
        }

        Comprador seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado != null && run.equalsIgnoreCase(nullSeguro(seleccionado.getRun()))) {
            seleccionado.setNombre(nombre);
            seleccionado.setTelefono(telefono);
            tablaClientes.refresh();
        } else {
            clientes.add(new Comprador(run, nombre, telefono));
        }

        limpiarCampos();
    }

    @FXML
    private void onLimpiarCliente(ActionEvent event) {
        limpiarCampos();
        tablaClientes.getSelectionModel().clearSelection();
    }

    @FXML
    private void onEliminarCliente(ActionEvent event) {
        Comprador seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            return;
        }
        clientes.remove(seleccionado);
        limpiarCampos();
    }

    private void limpiarCampos() {
        txtRunCliente.clear();
        txtNombreCliente.clear();
        txtTelefonoCliente.clear();
    }

    private String texto(TextField field) {
        return field.getText() == null ? "" : field.getText().trim();
    }

    private String nullSeguro(String valor) {
        return valor == null ? "" : valor;
    }
}