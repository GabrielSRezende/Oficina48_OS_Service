package br.com.oficina48;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class Oficina48Application {

	public static void main(String[] args) {
		SpringApplication.run(Oficina48Application.class, args);
	}

}
