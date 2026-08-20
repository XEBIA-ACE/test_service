package com.ecommerce.platform.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Application-level bean configuration.
 *
 * <p>Provides infrastructure beans that are shared across the application but
 * do not belong to any specific layer.
 */
@Configuration
public class ApplicationConfig {

    /**
     * Provides a {@link PasswordEncoder} bean backed by BCrypt.
     *
     * <p>BCrypt is the recommended algorithm for password hashing because it
     * is adaptive (the work factor can be increased over time) and includes a
     * built-in salt.
     *
     * @return a {@link BCryptPasswordEncoder} with the default strength (10)
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
