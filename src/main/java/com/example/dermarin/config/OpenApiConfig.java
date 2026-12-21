package com.example.dermarin.config;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
 @Bean OpenAPI dermarinApi(){return new OpenAPI().info(new Info().title("DermaRin API").version("v1").description("API سامانه رزرو و مدیریت کلینیک درمارین"));}
}

