package com.agricola.dashboard;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Clase principal del sistema "Dashboard de Aplicaciones Agricolas".
 * Punto de entrada de la aplicacion Spring Boot.
 *
 * Al ejecutarse, levanta un servidor embebido (Tomcat) en el puerto
 * configurado en application.properties (por defecto 8080) y sirve
 * tanto el API REST como los archivos estaticos del frontend
 * (HTML, CSS, JS) ubicados en src/main/resources/static.
 */
@SpringBootApplication
public class DashboardAgricolaApplication {

    public static void main(String[] args) {
        SpringApplication.run(DashboardAgricolaApplication.class, args);
        System.out.println("=================================================");
        System.out.println(" Dashboard de Aplicaciones Agricolas iniciado.");
        System.out.println(" Accede en: http://localhost:8080");
        System.out.println("=================================================");
    }
}
