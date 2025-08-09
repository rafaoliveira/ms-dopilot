package com.impacta.dopilot;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class DopilotApplication {

    public static void main(String[] args) {
        SpringApplication.run(DopilotApplication.class, args);
    }
}
