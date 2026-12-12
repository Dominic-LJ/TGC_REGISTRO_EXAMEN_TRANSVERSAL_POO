package dev.tcg.poo_examen.controller;

import dev.tcg.poo_examen.exception.DatoInvalidoException;
import dev.tcg.poo_examen.model.CartaGradeada;
import dev.tcg.poo_examen.model.CartaSuelta;
import dev.tcg.poo_examen.model.Coleccionable;
import dev.tcg.poo_examen.model.ProductoSellado;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {

    @FXML private Label lblTituloForm;
    @FXML private VBox contenedorFormulario;
    @FXML private GridPane gridDatosGenerales;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtNombre;
    @FXML private TextField txtPrecio;
    @FXML private TextField txtAnioLanzamiento;
    @FXML private VBox boxCartaSuelta;
    @FXML private Label lblSubtituloTipo;
    @FXML private ComboBox<String> cmbElemento;
    @FXML private CheckBox checkboxEsHolografica;
    @FXML private VBox boxProductoSellado;
    @FXML private ComboBox<String> cmbEstadoProducto;
    @FXML private TextField txtCantSobres;
    @FXML private VBox boxCartaGradeada;
    @FXML private TextField txtNota;
    @FXML private TextField txtEmpresa;
    @FXML private Button btnRegistrar;

    private Coleccionable coleccionableEnEdicion;
    private Coleccionable coleccionableResultado;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll("Carta Suelta", "Producto Sellado", "Carta Gradeada");
        cmbTipo.getSelectionModel().selectFirst();

        cmbElemento.getItems().setAll(
                "Fuego", "Agua", "Rayo", "Psíquico", "Lucha",
                "Oscuro", "Metal", "Dragón", "Incoloro", "Planta"
        );
        cmbEstadoProducto.getItems().setAll("Mal estado", "Buen estado", "Prístino");

        actualizarSeccionesPorTipo();
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarSeccionesPorTipo());
    }

    public void cargarParaEditar(Coleccionable c) {
        this.coleccionableEnEdicion = c;
        if (lblTituloForm != null) {
            lblTituloForm.setText("Editar coleccionable (" + c.getId() + ")");
        }
        btnRegistrar.setText("GUARDAR CAMBIOS");

        txtNombre.setText(c.getNombre());
        txtPrecio.setText(String.valueOf((int) Math.round(c.getPrecio())));
        txtAnioLanzamiento.setText(String.valueOf(c.getAnioLanzamiento()));

        cmbTipo.setDisable(true);
        if (c instanceof CartaSuelta) {
            CartaSuelta cs = (CartaSuelta) c;
            cmbTipo.setValue("Carta Suelta");
            cmbElemento.setValue(cs.getElemento());
            checkboxEsHolografica.setSelected(cs.isEsHolo());
        } else if (c instanceof ProductoSellado) {
            ProductoSellado ps = (ProductoSellado) c;
            cmbTipo.setValue("Producto Sellado");
            cmbEstadoProducto.setValue(ps.getConservacionProd());
            txtCantSobres.setText(String.valueOf(ps.getCantSobres()));
        } else if (c instanceof CartaGradeada) {
            CartaGradeada cg = (CartaGradeada) c;
            cmbTipo.setValue("Carta Gradeada");
            txtNota.setText(String.valueOf(cg.getNota()));
            txtEmpresa.setText(cg.getEmpresaCert());
        }
        actualizarSeccionesPorTipo();
    }

    private void actualizarSeccionesPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esSuelta = "Carta Suelta".equals(tipo);
        boolean esSellado = "Producto Sellado".equals(tipo);
        boolean esGradeada = "Carta Gradeada".equals(tipo);

        boxCartaSuelta.setDisable(!esSuelta);
        boxProductoSellado.setDisable(!esSellado);
        boxCartaGradeada.setDisable(!esGradeada);

        if (esSellado && (txtPrecio.getText() == null || txtPrecio.getText().isBlank())) {
            txtPrecio.setText("150000");
        }
        if (tipo != null && !tipo.isBlank()) {
            lblSubtituloTipo.setText("Datos de " + tipo);
        }
    }

    @FXML
    private void onRegistrar(ActionEvent event) {
        try {
            String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
            if (nombre.isEmpty()) {
                throw new DatoInvalidoException("El nombre del producto es obligatorio.");
            }

            if (txtPrecio.getText() == null || txtPrecio.getText().isBlank()) {
                throw new DatoInvalidoException("Debe ingresar el precio base.");
            }
            if (txtAnioLanzamiento.getText() == null || txtAnioLanzamiento.getText().isBlank()) {
                throw new DatoInvalidoException("Debe ingresar el año de lanzamiento (1996 a 2026).");
            }

            double precio = Double.parseDouble(txtPrecio.getText().trim());
            int anioLanzamiento = Integer.parseInt(txtAnioLanzamiento.getText().trim());

            if (anioLanzamiento < 1996 || anioLanzamiento > 2026) {
                throw new DatoInvalidoException("El año de lanzamiento debe estar entre 1996 y 2026.");
            }

            String tipo = cmbTipo.getValue();
            String idActual = (coleccionableEnEdicion != null) ? coleccionableEnEdicion.getId() : null;
            String estadoActual = (coleccionableEnEdicion != null) ? coleccionableEnEdicion.getEstado() : "En bodega";
            var compradorActual = (coleccionableEnEdicion != null) ? coleccionableEnEdicion.getComprador() : null;

            if ("Carta Suelta".equals(tipo)) {
                String elemento = cmbElemento.getValue();
                boolean esHolo = checkboxEsHolografica.isSelected();
                this.coleccionableResultado = new CartaSuelta(
                        idActual, nombre, precio, anioLanzamiento, estadoActual, compradorActual, elemento, esHolo
                );
            } else if ("Producto Sellado".equals(tipo)) {
                String conservacionProd = cmbEstadoProducto.getValue();
                if (txtCantSobres.getText() == null || txtCantSobres.getText().isBlank()) {
                    throw new DatoInvalidoException("Debe ingresar la cantidad de sobres (1 a 36).");
                }
                int cantSobres = Integer.parseInt(txtCantSobres.getText().trim());
                this.coleccionableResultado = new ProductoSellado(
                        idActual, nombre, precio, anioLanzamiento, estadoActual, compradorActual, conservacionProd, cantSobres
                );
            } else if ("Carta Gradeada".equals(tipo)) {
                String empresaCert = txtEmpresa.getText() == null ? "" : txtEmpresa.getText().trim();
                if (empresaCert.isEmpty()) {
                    throw new DatoInvalidoException("Debe ingresar la empresa certificadora (ej. PSA, BGS, CGC).");
                }
                if (txtNota.getText() == null || txtNota.getText().isBlank()) {
                    throw new DatoInvalidoException("Debe ingresar la nota (1.0 a 10.0).");
                }
                double nota = Double.parseDouble(txtNota.getText().trim().replace(',', '.'));
                if (nota < 1.0 || nota > 10.0) {
                    throw new DatoInvalidoException("La nota debe estar entre 1,0 y 10,0.");
                }
                this.coleccionableResultado = new CartaGradeada(
                        idActual, nombre, precio, anioLanzamiento, estadoActual, compradorActual, empresaCert, nota
                );
            }

            if (this.coleccionableResultado != null) {
                cerrarVentana();
            }
        } catch (DatoInvalidoException e) {
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Revisa que precio, año, nota y cantidad de sobres sean valores numéricos válidos.");
        }
    }

    public Coleccionable getColeccionableResultado() {
        return coleccionableResultado;
    }

    private void mostrarError(String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Datos inválidos");
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnRegistrar.getScene().getWindow();
        stage.close();
    }
}