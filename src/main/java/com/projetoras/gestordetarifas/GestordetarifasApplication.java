package com.projetoras.gestordetarifas;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import com.projetoras.gestordetarifas.infrastructure.DatabaseInitializer;

@SpringBootApplication
public class GestordetarifasApplication {

	public static void main(String[] args) {
		SpringApplication app = new SpringApplication(GestordetarifasApplication.class);
		app.addInitializers(new DatabaseInitializer());
		app.run(args);
	}

}
