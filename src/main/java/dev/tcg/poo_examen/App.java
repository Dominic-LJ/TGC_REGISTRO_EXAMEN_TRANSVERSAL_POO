package dev.tcg.poo_examen;

import dev.tcg.poo_examen.controller.MainController;
import dev.tcg.poo_examen.dao.MySQLColeccionableDAO;
import dev.tcg.poo_examen.dao.MySQLCompradorDAO;
import dev.tcg.poo_examen.repository.ColeccionableRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class App extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Unico lugar que conoce las clases MySQL: aqui se arma el repositorio
        ColeccionableRepository repositorio = new ColeccionableRepository(
                new MySQLColeccionableDAO(),
                new MySQLCompradorDAO());

        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 660, 585);

        // El controlador de la vista principal recibe el repositorio
        MainController controlador = fxmlLoader.getController();
        controlador.setRepositorio(repositorio);

        stage.setTitle("TCG Monstruos de Bolsillo");
        stage.setScene(scene);
        stage.show();
    }
}