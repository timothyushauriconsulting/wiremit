package com.wiremit.transfers;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the transfers API.
@SpringBootApplication
public class TransfersApplication {

	// Boots Spring and the web server.
	public static void main(String[] args) {
		SpringApplication.run(TransfersApplication.class, args);
	}
}
