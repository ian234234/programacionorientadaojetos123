package cl.duoc.maximarket;

import cl.duoc.maximarket.controller.TiendaController;
import cl.duoc.maximarket.dao.TiendaDAOJDBC;
import cl.duoc.maximarket.repository.TiendaRepository;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // FLUJO INICIO 1: Launcher llama a App.start. Aquí se arman las capas de adentro hacia afuera:
        // DAO (JDBC) -> se inyecta al Repository -> el Repository se inyecta al controlador
        TiendaRepository repository = new TiendaRepository(new TiendaDAOJDBC());

        // FLUJO INICIO 2: el FXMLLoader lee la vista (main-view.fxml) y crea el controlador ya con su Repository;
        // después de cargar la vista llama al initialize() del controlador
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/main-view.fxml"));
        loader.setControllerFactory(tipo -> new TiendaController(repository));

        Scene scene = new Scene(loader.load());
        stage.setTitle("MaxiMarket — Gestión de productos");
        stage.setScene(scene);
        stage.show();
    }
}
