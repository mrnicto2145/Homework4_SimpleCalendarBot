package com.simplecalendarbot.simplebot;

import org.springframework.boot.SpringApplication;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@EnableScheduling
@ConfigurationPropertiesScan
public class SimplebotApplication {

	public static void main(String[] args) {
		SpringApplication.run(SimplebotApplication.class, args);
	}

}
