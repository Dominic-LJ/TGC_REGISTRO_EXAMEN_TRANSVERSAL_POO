module dev.rampmaster.poo_examen {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;

    opens dev.rampmaster.poo_examen.controller to javafx.fxml;
    exports dev.rampmaster.poo_examen;
}