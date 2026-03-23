package org.example.assignment_demo1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;

@SpringBootApplication
@EnableMethodSecurity
public class AssignmentDemo1Application {

    public static void main(String[] args) {
        SpringApplication.run(AssignmentDemo1Application.class, args);
    }

}
