package com.ecommerce.platform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point for the E-commerce Platform Service.
 *
 * <p>This service is structured following the Hexagonal Architecture (Ports and Adapters) pattern:
 * <ul>
 *   <li><b>Domain</b>: Core business models and logic (User, Cart, CartItem)</li>
 *   <li><b>Ports (in)</b>: Use-case interfaces driven by external actors (controllers)</li>
 *   <li><b>Ports (out)</b>: Repository interfaces driven by the domain toward infrastructure</li>
 *   <li><b>Adapters (in)</b>: REST controllers that translate HTTP requests into use-case calls</li>
 *   <li><b>Adapters (out)</b>: JPA / MongoDB adapters that implement the outbound ports</li>
 * </ul>
 */
@SpringBootApplication
public class EcommercePlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcommercePlatformApplication.class, args);
    }
}
