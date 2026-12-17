package com.autoflow.javawokis;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Arranque de AutoFlow. @EnableScheduling activa la limpieza diaria de carritos abandonados. */
@SpringBootApplication
@EnableScheduling
public class AutoFlowApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoFlowApplication.class, args);
    }
}
