package com.reservas.eventspace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableScheduling 
@EnableAsync
@SpringBootApplication
public class Reserva1Application {

	public static void main(String[] args) {
		SpringApplication.run(Reserva1Application.class, args);
	}

}
