package com.suman.backend.service.swagger;//package com.suman.backend.service.swagger;
//
//import io.swagger.v3.oas.models.media.Schema;
//import org.springdoc.core.customizers.OpenApiCustomizer;
//import org.springframework.context.annotation.Bean;
//import org.springframework.context.annotation.Configuration;
//
//import java.util.Map;
//
//@Configuration
//public class SwaggerConfig {
//
//    @Bean
//    public OpenApiCustomizer openApiCustomizer() {
//        return openApi -> {
//            openApi.getInfo().setTitle("Subject Requests");
//            openApi.getInfo().setVersion("v1");
//            Map<String, Schema> schemas = openApi.getComponents().getSchemas();
//            schemas.remove("Error");
//            Schema errorSchema = schemas.get("ServiceResponseObject");
//            Schema serviceResponseSchema = schemas.get("ServiceResponse");
//            errorSchema.getProperties().remove("errors");
//            serviceResponseSchema.getProperties().remove("errors");
//        };
//    }
//}
