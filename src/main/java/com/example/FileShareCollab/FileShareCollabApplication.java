package com.example.FileShareCollab;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class FileShareCollabApplication {

	public static void main(String[] args) {
		SpringApplication.run(FileShareCollabApplication.class, args);
	}

}
