package com.rideshare.gateway.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger/OpenAPI aggregation configuration.
 * Aggregates API docs from all downstream microservices into a single Swagger UI.
 */
@Configuration
public class SwaggerAggregatorConfig {

    @Bean
    public OpenAPI gatewayOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("RideShare Platform API")
                        .description("Aggregated API documentation for the RideShare microservices platform. " +
                                "Use the dropdown in Swagger UI to select individual service APIs.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("RideShare Team")
                                .email("support@rideshare.com")));
    }
}
