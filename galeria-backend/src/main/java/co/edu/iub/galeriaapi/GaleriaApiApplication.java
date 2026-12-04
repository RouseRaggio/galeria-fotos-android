package co.edu.iub.galeriaapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Punto de entrada del backend REST de la galeria de fotos.
 * Ejecutar con: .\gradlew.bat bootRun  (queda en http://localhost:8091)
 */
@SpringBootApplication
public class GaleriaApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(GaleriaApiApplication.class, args);
    }
}
