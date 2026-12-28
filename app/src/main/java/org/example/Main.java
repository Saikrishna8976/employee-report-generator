package org.example;

import org.example.config.ApplicationConfig;
import org.example.ui.EmployeeConsole;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import java.util.Scanner;

/**
 * Entry point for the employee report generator.
 */
public final class Main {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(Main.class);

    private Main() {
    }

    public static void main(String[] args) {

        LOGGER.info("Starting Employee Report Generator");

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(
                             ApplicationConfig.class
                     );
             Scanner scanner = new Scanner(System.in)) {

            EmployeeConsole console =
                    context.getBean(EmployeeConsole.class);

            console.run(scanner);
        }

        LOGGER.info("Application stopped");
    }
}