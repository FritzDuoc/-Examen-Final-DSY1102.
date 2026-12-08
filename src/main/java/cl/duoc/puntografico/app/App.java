package cl.duoc.puntografico.app;

import cl.duoc.puntografico.conexion.Conexion;
import cl.duoc.puntografico.controller.MainController;
import cl.duoc.puntografico.dao.ClienteDaoImpl;
import cl.duoc.puntografico.dao.TrabajoDaoImpl;
import cl.duoc.puntografico.repository.ClienteRepository;
import cl.duoc.puntografico.repository.TrabajoRepository;
import cl.duoc.puntografico.service.PuntoGraficoService;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.SQLException;

public class App extends Application {
    private static final String VISTA_PRINCIPAL = "/cl/duoc/puntografico/view/main-view.fxml";

    @Override
    public void start(Stage stage) throws Exception {
        comprobarConexion();

        FXMLLoader loader = new FXMLLoader(App.class.getResource(VISTA_PRINCIPAL));
        Parent root = loader.load();

        TrabajoRepository trabajoRepo = new TrabajoRepository(new TrabajoDaoImpl());
        ClienteRepository clienteRepo = new ClienteRepository(new ClienteDaoImpl());
        PuntoGraficoService service = new PuntoGraficoService(trabajoRepo, clienteRepo);

        MainController controller = loader.getController();
        controller.setService(service);

        stage.setTitle("PuntoGráfico — Gestión de Impresión");
        stage.setScene(new Scene(root));
        stage.show();
    }

    private void comprobarConexion() {
        try (Connection conn = Conexion.conectar()) {
            System.out.println(conn.isValid(2) ? "Conectado a MySQL" : "Conexión no válida");
        } catch (SQLException e) {
            System.out.println("Error al conectar a MySQL: " + e.getMessage());
        }
    }
}
