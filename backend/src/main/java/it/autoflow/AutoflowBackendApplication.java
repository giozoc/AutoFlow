package it.autoflow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class AutoflowBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoflowBackendApplication.class, args);
    }
}