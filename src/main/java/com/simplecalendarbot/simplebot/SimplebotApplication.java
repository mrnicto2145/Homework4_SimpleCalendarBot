package com.simplecalendarbot.simplebot;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@EnableScheduling
public class SimplebotApplication {

	public static void main(String[] args) {
		SpringApplication.run(SimplebotApplication.class, args);
	}

}
