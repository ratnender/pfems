package com.afuturix.pfems.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.servers.Server;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Personal Finance & Expense Management API",
                version = "1.0.0",
                description = """
                        Comprehensive Personal Finance Management System with:
                        - Multi-tenant architecture (Self/Spouse profiles)
                        - Transaction-date based calculations
                        - Retroactive change handling with auto-recalculation
                        - Automated financial reporting via email
                        - Investment tracking (RD, FD, Stocks)
                        - Tax management and ITR tracking
                        - Expense categorization and recurring expense automation
                        """,
                contact = @Contact(
                        name = "Finance API Support",
                        email = "support@aakashnews.com"
                ),
                license = @License(
                        name = "Apache 2.0",
                        url = "https://www.apache.org/licenses/LICENSE-2.0.html"
                )
        ),
        servers = {
                @Server(url = "http://localhost:9653", description = "Development Server"),
                @Server(url = "https://api.finance.aakashnews.com", description = "Production Server")
        }
)
@SecurityScheme(
        name = "Bearer Authentication",
        description = "JWT Bearer token authentication",
        scheme = "bearer",
        type = SecuritySchemeType.HTTP,
        bearerFormat = "JWT",
        in = SecuritySchemeIn.HEADER
)
public class OpenApiConfig {
}

