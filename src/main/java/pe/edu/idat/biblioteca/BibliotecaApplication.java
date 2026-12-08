package pe.edu.idat.biblioteca;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/** Punto de entrada. @ConfigurationPropertiesScan registra AppProperties (propiedades "app.*"). */
@SpringBootApplication
@ConfigurationPropertiesScan
public class BibliotecaApplication
{
    public static void main(String[] args) {
        SpringApplication.run(BibliotecaApplication.class, args);
    }
}
