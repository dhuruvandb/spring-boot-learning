package com.example.taskmanager;

import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class TaskManagerApplication {

	public static void main(String[] args) {
		System.out.println("Spring boot project");
		SpringApplication.run(TaskManagerApplication.class, args);
	}

	@Bean
	public ApplicationRunner runner() {
		return args -> {
			System.out.println("Application started successfully! Ready to handle requests.");
		};
	}
}
