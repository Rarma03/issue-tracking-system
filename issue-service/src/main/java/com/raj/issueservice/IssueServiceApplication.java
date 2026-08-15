package com.raj.issueservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@SpringBootApplication
@EnableFeignClients
public class IssueServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(IssueServiceApplication.class, args);
	}

	@Bean
	// OpenApi is a class from springdoc library which used for config
	public OpenAPI issueServiceOpenAPI() {
		return new OpenAPI()
				.info(
						new Info()
								.title("Issue Service API")
								.description("API for managing issues in the Issue Tracker System")
								.version("1.0.0")
								.contact(new Contact()
										.name("raj")
										.email("support@raj.com")));
	}

}
