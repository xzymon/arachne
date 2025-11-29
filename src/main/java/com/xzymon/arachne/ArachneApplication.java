package com.xzymon.arachne;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class ArachneApplication {

	public static void main(String[] args) {
		SpringApplication.run(ArachneApplication.class, args);
	}

}
