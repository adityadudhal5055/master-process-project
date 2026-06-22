package com.example.Part_Service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PartServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(PartServiceApplication.class, args);
	}

}
//mvn spring-boot:run