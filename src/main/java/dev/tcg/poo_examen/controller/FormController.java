package dev.tcg.poo_examen.controller;

import dev.tcg.poo_examen.model.Coleccionable;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class FormController {
    @FXML
    private Label lblTituloForm;

    @FXML
    private VBox contenedorFormulario;

    @FXML
    private GridPane gridDatosGenerales;

    @FXML
    private ComboBox<String> cmbTipo;

    @FXML
    private TextField txtNombre;

    @FXML
    private TextField txtPrecio;

    @FXML
    private TextField txtAnioLanzamiento;

    @FXML
    private VBox boxCartaSuelta;

    @FXML
    private Label lblSubtituloTipo;

    @FXML
    private ComboBox<String> cmbElemento;

    @FXML
    private CheckBox checkboxEsHolografica;

    @FXML
    private VBox boxProductoSellado;

    @FXML
    private ComboBox<String> cmbEstadoProducto;

    @FXML
    private VBox boxCartaGradeada;

    @FXML
    private TextField txtNota;

    @FXML
    private TextField txtEmpresa;

    @FXML
    private Button btnRegistrar;

    private Coleccionable coleccionableCreado;

    @FXML
    public void initialize() {
        cmbTipo.getItems().setAll("Carta Suelta", "Producto Sellado", "Carta Gradeada");
        cmbTipo.getSelectionModel().selectFirst();

        cmbElemento.getItems().setAll("Fuego", "Agua", "Eléctrico", "Planta", "Psíquico", "Lucha", "Incoloro");
        cmbEstadoProducto.getItems().setAll("Sellado", "Abierto", "Nuevo");

        actualizarSeccionesPorTipo();
        cmbTipo.valueProperty().addListener((obs, oldVal, newVal) -> actualizarSeccionesPorTipo());
    }
    private void actualizarSeccionesPorTipo() {
        String tipo = cmbTipo.getValue();
        boolean esSuelta = "Carta Suelta".equals(tipo);
        boolean esSellado = "Producto Sellado".equals(tipo);
        boolean esGradeada = "Carta Gradeada".equals(tipo);

        boxCartaSuelta.setDisable(!esSuelta);
        boxProductoSellado.setDisable(!esSellado);
        boxCartaGradeada.setDisable(!esGradeada);

        if (tipo != null && !tipo.isBlank()) {
            lblSubtituloTipo.setText("Datos de " + tipo);
        }
    }
    @FXML
    private void onRegistrar(ActionEvent event) {
        String nombre = txtNombre.getText() == null ? "" : txtNombre.getText().trim();
        if (nombre.isEmpty()) {
            return;
        }

        double precio;
        int anioLanzamiento;
        try {
            precio = Double.parseDouble(txtPrecio.getText().trim());
            anioLanzamiento = Integer.parseInt(txtAnioLanzamiento.getText().trim());
        } catch (NumberFormatException e) {
            return;
        }

        String tipo = cmbTipo.getValue();

        if ("Carta Suelta".equals(tipo)) {
            String elemento = cmbElemento.getValue();
            boolean holografica = checkboxEsHolografica.isSelected();
            //falta lo de la carta suelta
        } else if ("Producto Sellado".equals(tipo)) {
            String estadoProducto = cmbEstadoProducto.getValue();
            //falta instanciar producto sellado
        } else if ("Carta Gradeada".equals(tipo)) {
            String nota = txtNota.getText() == null ? "" : txtNota.getText().trim();
            String empresa = txtEmpresa.getText() == null ? "" : txtEmpresa.getText().trim();
            //falta instanciar carta gradeada
        }

        cerrarVentana();
    }

    public Coleccionable getColeccionableCreado() {
        return coleccionableCreado;
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnRegistrar.getScene().getWindow();
        stage.close();
    }

}
