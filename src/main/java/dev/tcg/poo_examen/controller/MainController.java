package dev.tcg.poo_examen.controller;

import dev.tcg.poo_examen.exception.DatoInvalidoException;
import dev.tcg.poo_examen.exception.PersistenciaException;
import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.Comprador;
import dev.tcg.poo_examen.repository.ColeccionableRepository;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.List;

public class MainController {

    private static final List<String> ESTADOS_ORDEN = List.of(
            "En bodega", "En venta", "Listo para retiro", "Entregado"
    );

    @FXML private Label lblTitulo;
    @FXML private VBox contenedorPrincipal;
    @FXML private HBox boxBusqueda;
    @FXML private TextField txtBusqueda;
    @FXML private TableView<Coleccionable> tablaProductos;
    @FXML private TableColumn<Coleccionable, String> Id;
    @FXML private TableColumn<Coleccionable, String> colTipo;
    @FXML private TableColumn<Coleccionable, String> colNombre;
    @FXML private TableColumn<Coleccionable, String> colDetalle;
    @FXML private TableColumn<Coleccionable, String> colCliente;
    @FXML private TableColumn<Coleccionable, String> colEstado;
    @FXML private TableColumn<Coleccionable, Double> colPrecio;
    @FXML private TableColumn<Coleccionable, Double> colPrecioFinal;
    @FXML private VBox boxCliente;
    @FXML private HBox boxBuscarCliente;
    @FXML private TextField txtRutCliente;
    @FXML private HBox boxDatosCliente;
    @FXML private Label lblClienteEtiqueta;
    @FXML private Label lblClienteNombre;
    @FXML private Label lblClienteTelefono;
    @FXML private HBox boxAcciones;
    @FXML private Button btnRegistrar;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnVender;
    @FXML private Button btnGestionarClientes;
    @FXML private Button btnAvanzarEstado;
    @FXML private Label lblAlertas;

    private final ObservableList<Coleccionable> datosProductos = FXCollections.observableArrayList();
    private final ObservableList<Comprador> clientes = FXCollections.observableArrayList();
    private FilteredList<Coleccionable> productosFiltrados;

    private ColeccionableRepository repositorio;
    private Comprador compradorSeleccionado;

    @FXML
    public void initialize() {
        productosFiltrados = new FilteredList<>(datosProductos, item -> true);
        tablaProductos.setItems(productosFiltrados);

        configurarColumnas();
        configurarFiltro();
        configurarBusquedaCliente();
    }

    public void setRepositorio(ColeccionableRepository repositorio) {
        if (repositorio != null) {
            this.repositorio = repositorio;
            cargarDatosDesdeBD();
        }
    }

    private void cargarDatosDesdeBD() {
        if (repositorio == null) {
            return;
        }
        try {
            datosProductos.setAll(repositorio.listarColeccionables());
            clientes.setAll(repositorio.listarCompradores());
            tablaProductos.refresh();
        } catch (PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    private void configurarColumnas() {
        Id.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getId())));

        colTipo.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getTipo())));

        colNombre.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getNombre())));

        colDetalle.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getDetalle())));

        colCliente.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getNombreCliente())));

        colEstado.setCellValueFactory(cell ->
                new SimpleStringProperty(nullSeguro(cell.getValue().getEstado())));

        colPrecio.setCellValueFactory(cell ->
                new SimpleDoubleProperty(cell.getValue().getPrecio()).asObject());

        colPrecioFinal.setCellValueFactory(cell -> {
            double valor = (repositorio != null)
                    ? repositorio.calcularPrecioConDescuento(cell.getValue())
                    : cell.getValue().calcularPrecioFinal();
            return new SimpleDoubleProperty(valor).asObject();
        });
    }

    private void configurarFiltro() {
        txtBusqueda.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            productosFiltrados.setPredicate(item -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                return nullSeguro(item.getId()).toLowerCase().contains(filtro)
                        || nullSeguro(item.getNombre()).toLowerCase().contains(filtro)
                        || nullSeguro(item.getTipo()).toLowerCase().contains(filtro)
                        || nullSeguro(item.getDetalle()).toLowerCase().contains(filtro)
                        || nullSeguro(item.getNombreCliente()).toLowerCase().contains(filtro)
                        || nullSeguro(item.getEstado()).toLowerCase().contains(filtro);
            });
        });
    }

    private void configurarBusquedaCliente() {
        if (txtRutCliente != null) {
            txtRutCliente.textProperty().addListener((obs, oldVal, newVal) -> buscarClientePorRun(newVal));
        }
    }

    @FXML
    private void onRegistrar(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dev/tcg/poo_examen/view/form-view.fxml")
            );
            Parent root = loader.load();
            FormController formController = loader.getController();

            Stage modalStage = new Stage();
            modalStage.setTitle("Registrar coleccionable");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(btnRegistrar.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            Coleccionable nuevo = formController.getColeccionableResultado();
            if (nuevo != null) {
                repositorio.registrarColeccionable(nuevo);
                cargarDatosDesdeBD();
                lblAlertas.setText("ALERTAS: Coleccionable \"" + nuevo.getNombre() + "\" registrado con ID " + nuevo.getId() + ".");
            }
        } catch (IOException e) {
            lblAlertas.setText("ALERTAS: No se pudo abrir el formulario de registro.");
        } catch (DatoInvalidoException | PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    @FXML
    private void onEditar(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento en la tabla para editar.");
            return;
        }

        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dev/tcg/poo_examen/view/form-view.fxml")
            );
            Parent root = loader.load();
            FormController formController = loader.getController();
            formController.cargarParaEditar(seleccionado);

            Stage modalStage = new Stage();
            modalStage.setTitle("Editar coleccionable");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(btnEditar.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            Coleccionable editado = formController.getColeccionableResultado();
            if (editado != null) {
                repositorio.editarColeccionable(editado);
                cargarDatosDesdeBD();
                lblAlertas.setText("ALERTAS: Coleccionable \"" + editado.getNombre() + "\" actualizado.");
            }
        } catch (IOException e) {
            lblAlertas.setText("ALERTAS: No se pudo abrir el formulario de edición.");
        } catch (DatoInvalidoException | PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    @FXML
    private void onEliminar(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento en la tabla para eliminar.");
            return;
        }

        try {
            repositorio.eliminarColeccionable(seleccionado.getId());
            cargarDatosDesdeBD();
            lblAlertas.setText("ALERTAS: Elemento \"" + seleccionado.getNombre() + "\" eliminado.");
        } catch (PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    @FXML
    private void onVender(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un artículo de la tabla para vender.");
            return;
        }
        if (compradorSeleccionado == null) {
            lblAlertas.setText("ALERTAS: Cliente no registrado o RUN vacío. Regístralo en Gestionar Clientes.");
            return;
        }
        if (seleccionado.getComprador() != null) {
            lblAlertas.setText("ALERTAS: Este artículo ya está asociado a " + seleccionado.getNombreCliente() + ".");
            return;
        }

        try {
            repositorio.venderColeccionable(seleccionado, compradorSeleccionado);
            cargarDatosDesdeBD();

            double precioCobrado = repositorio.calcularPrecioConDescuento(seleccionado);
            lblAlertas.setText("ALERTAS: Vendido \"" + seleccionado.getNombre()
                    + "\" a " + compradorSeleccionado.getNombre()
                    + " por $" + Math.round(precioCobrado) + ".");
        } catch (DatoInvalidoException | PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    @FXML
    private void onGestionarClientes(ActionEvent actionEvent) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/dev/tcg/poo_examen/view/cliente-view.fxml")
            );
            Parent root = loader.load();

            ClienteController clienteController = loader.getController();
            if (clienteController != null) {
                clienteController.setRepositorio(this.repositorio);
            }

            Stage modalStage = new Stage();
            modalStage.setTitle("Gestionar clientes");
            modalStage.initModality(Modality.APPLICATION_MODAL);
            modalStage.initOwner(btnGestionarClientes.getScene().getWindow());
            modalStage.setScene(new Scene(root));
            modalStage.showAndWait();

            cargarDatosDesdeBD();
            buscarClientePorRun(txtRutCliente.getText());
            lblAlertas.setText("ALERTAS: Gestión de clientes actualizada.");
        } catch (IOException e) {
            lblAlertas.setText("ALERTAS: No se pudo abrir cliente-view.fxml.");
        }
    }

    @FXML
    private void onAvanzarEstado(ActionEvent actionEvent) {
        Coleccionable seleccionado = tablaProductos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblAlertas.setText("ALERTAS: Selecciona un elemento para avanzar su estado.");
            return;
        }

        int indiceActual = -1;
        for (int i = 0; i < ESTADOS_ORDEN.size(); i++) {
            if (ESTADOS_ORDEN.get(i).equalsIgnoreCase(nullSeguro(seleccionado.getEstado()))) {
                indiceActual = i;
                break;
            }
        }

        if (indiceActual == -1) {
            seleccionado.setEstado(ESTADOS_ORDEN.get(0));
        } else if (indiceActual >= ESTADOS_ORDEN.size() - 1) {
            lblAlertas.setText("ALERTAS: \"" + seleccionado.getNombre() + "\" ya se encuentra en estado Entregado.");
            return;
        } else {
            seleccionado.setEstado(ESTADOS_ORDEN.get(indiceActual + 1));
        }

        try {
            repositorio.editarColeccionable(seleccionado);
            tablaProductos.refresh();
            lblAlertas.setText("ALERTAS: Estado de \"" + seleccionado.getNombre()
                    + "\" actualizado a " + seleccionado.getEstado() + ".");
        } catch (PersistenciaException e) {
            lblAlertas.setText("ALERTAS: " + e.getMessage());
        }
    }

    private void buscarClientePorRun(String runBuscado) {
        String runLimpio = (runBuscado == null) ? "" : runBuscado.trim();
        if (runLimpio.isEmpty()) {
            mostrarComprador(null);
            return;
        }

        Comprador encontrado = clientes.stream()
                .filter(c -> c.getRun() != null && c.getRun().trim().equalsIgnoreCase(runLimpio))
                .findFirst()
                .orElse(null);

        if (encontrado == null && repositorio != null) {
            try {
                encontrado = repositorio.buscarComprador(runLimpio);
            } catch (PersistenciaException ignored) {
            }
        }

        mostrarComprador(encontrado);
    }

    protected void mostrarComprador(Comprador comprador) {
        this.compradorSeleccionado = comprador;
        if (comprador == null) {
            lblClienteNombre.setText("");
            lblClienteTelefono.setText("Tel:");
            return;
        }
        lblClienteNombre.setText(nullSeguro(comprador.getNombre()));
        lblClienteTelefono.setText("Tel: " + nullSeguro(comprador.getTelefono()));
    }

    private String nullSeguro(String valor) {
        return valor == null ? "" : valor;
    }
}