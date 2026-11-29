package com.sudarshangc.EcommerceApp.Config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.tags.Tag;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    public static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI ecommerceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Ecommerce Cloud API")
                        .version("1.0.0")
                        .description("""
                                Multi-vendor E-Commerce RESTful backend API built with **Java 17**, **Spring Boot 3.4**, **MongoDB**, **Redis**, **Cloudinary**, and **JWT RBAC** (`ADMIN`, `VENDOR`, `CUSTOMER`).

                                ### How to Test This API (Step-by-Step)
                                1. **Register & Login** — Start in **1. Authentication & Onboarding**: call `POST /public/signup` (or `POST /public/vendor`), then `POST /public/login` to receive a JWT token.
                                2. **Authorize** — Click the green **Authorize** button on the right, paste your JWT token, and click **Authorize**. *(In Demo Mock Mode, all endpoints work immediately even without a token!)*
                                3. **Follow Sections 2 → 5 in Order** — Create a category (`2`), upload a product as a vendor (`3`), approve it as an admin (`4`), and browse/search/view popular products as a customer (`5`).
                                """)
                        .contact(new Contact()
                                .name("Sudarshan GC")
                                .email("sudarshangc580@gmail.com")
                                .url("https://github.com/pablo483"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .tags(List.of(
                        new Tag().name("1. Authentication & Onboarding")
                                .description("Start here: register as a Customer or Vendor, log in to obtain a JWT token, update your profile, or manage users as an Admin."),
                        new Tag().name("2. Categories (Admin Setup)")
                                .description("Admin creates and manages product categories before vendors list items."),
                        new Tag().name("3. Vendor Product Management")
                                .description("Vendors create products with Cloudinary images (created in PENDING status), view their own listings, update, or delete them."),
                        new Tag().name("4. Admin Moderation")
                                .description("Admins review PENDING vendor products and approve or reject them before they appear in the storefront."),
                        new Tag().name("5. Customer Storefront & Discovery")
                                .description("Browse APPROVED products with filters, search by keyword, inspect product details (increments viewCount), and fetch Redis-cached top popular products.")
                ))
                .servers(List.of(
                        new Server().url("http://localhost:8080").description("Local Development Server")
                ))
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME, new SecurityScheme()
                                .name(SECURITY_SCHEME_NAME)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Paste the JWT token returned by POST /public/login (without the 'Bearer ' prefix).")));
    }
}
