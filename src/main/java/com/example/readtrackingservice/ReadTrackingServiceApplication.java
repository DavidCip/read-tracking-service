package com.example.readtrackingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class ReadTrackingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReadTrackingServiceApplication.class, args);
	}

}
