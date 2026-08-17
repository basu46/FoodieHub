package com.fooddelivery.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ApplicationPropertiesTest {

    @Test
    void ddlAutoShouldBeValidateToAvoidSchemaMutations() throws IOException {
        String properties = Files.readString(Path.of("src/main/resources/application.properties"));

        assertTrue(
                properties.contains("spring.jpa.hibernate.ddl-auto=validate"),
                "Expected Hibernate DDL mode to be validate to avoid schema mutations on startup"
        );
        assertTrue(
                properties.contains("server.port=${PORT:8080}"),
                "Expected the application to listen on port 8080 by default"
        );
    }
}
