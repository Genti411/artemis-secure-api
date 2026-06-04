package com.artemis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/** Entry point for the Artemis Financial secure REST API. */
@SpringBootApplication
public class ArtemisApplication {
    public static void main(String[] args) {
        SpringApplication.run(ArtemisApplication.class, args);
    }
}
