package com.dealersautocenter.inventoryservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

/**
 * Configuration for JPA Auditing to automatically populate createdBy and updatedBy fields.
 */
@Configuration
public class AuditConfig {

    /**
     * Provides an AuditorAware implementation that returns the current authenticated user's username.
     * If no user is authenticated, it will return "system" as the default auditor.
     *
     * @return An AuditorAware implementation for String-based auditors
     */
    @Bean
    public AuditorAware<String> auditorProvider() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            
            if (authentication == null || !authentication.isAuthenticated()) {
                return Optional.of("system");
            }
            
            return Optional.of(authentication.getName());
        };
    }
}
