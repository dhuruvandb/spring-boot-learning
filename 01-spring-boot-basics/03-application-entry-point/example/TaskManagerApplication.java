package com.example.taskmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class TaskManagerApplication {

    public static void main(String[] args) {
        System.err.println("Spring boot project");
        SpringApplication.run(TaskManagerApplication.class, args);
        System.err.println("Spring application has started!");
    }

}
