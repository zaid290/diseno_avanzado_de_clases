package ec.edu.udla.sigca;

import com.vaadin.flow.component.page.AppShellConfigurator;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada de la aplicacion.
 * Spring Boot levanta el servidor embebido y Vaadin sirve las vistas (@Route).
 * Ejecuta esta clase (boton Run en IntelliJ) y abre http://localhost:8080
 */
@SpringBootApplication
public class Application implements AppShellConfigurator {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
