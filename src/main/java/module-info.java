module dev.rampmaster.poo_examen {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.controlsfx.controls;
    requires com.dlsc.formsfx;
    requires net.synedra.validatorfx;
    requires java.sql;

    opens dev.tcg.poo_examen.controller to javafx.fxml;
    exports dev.tcg.poo_examen;
}