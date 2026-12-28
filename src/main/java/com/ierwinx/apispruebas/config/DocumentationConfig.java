package com.ierwinx.apispruebas.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DocumentationConfig {
    
    // si llegara a hacer un swager solo con esta clase es mas que suficiente para un swagger ultra rapido
    @Bean
    public OpenAPI documentacion(ObjectProvider<BuildProperties> proyecto) {
        String version = proyecto.getIfAvailable() == null ? "dev" : proyecto.getIfAvailable().getVersion();

        return new OpenAPI().info(new Info()
            .title("APIS de control escolar")
            .version(version)
            .description("""
                Apis para el control de alumnos de la esculita ficticia del pueblito, 
                
                Pruebitas de mensajes lol
                """)
                .license(new License().name("Licencia propietaria de la escuelita 2026"))
            )
            // El botón "Authorize" de Swagger UI: se pega el token y va en cada petición
            .components(new Components().addSecuritySchemes("token", new SecurityScheme()
                    .type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT")))
            .addSecurityItem(new SecurityRequirement().addList("token"));
        
    }

}
