package com.deloitte.projectservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@SpringBootApplication
@EnableFeignClients
public class ProjectServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProjectServiceApplication.class, args);
	}

	@Bean
	public OpenAPI projectServiceOpenAPI() {
		return new OpenAPI()
			.info(new Info()
				.title("Project Service API")
				.description("API for managing projects in the Issue Tracker System")
				.version("1.0.0")
				.contact(new Contact()
					.name("Deloitte")
					.email("support@deloitte.com")));
	}
}
