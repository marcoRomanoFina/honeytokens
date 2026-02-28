package com.honeyTokens.honeyTokens_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;


// punto inicial del programa
@SpringBootApplication
@EnableJpaAuditing
@EnableAsync 
public class HoneyTokensServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(HoneyTokensServerApplication.class, args);
	}

}
