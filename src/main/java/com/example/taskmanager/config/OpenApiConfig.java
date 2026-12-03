package com.example.taskmanager.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI taskManagerOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Task Manager REST API")
                        .description("A beginner-friendly Spring Boot REST API for managing tasks with priorities, statuses, and statistics.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Task Manager API")
                                .url("https://github.com/itsankitraj/task-manager-api")));
    }
}
