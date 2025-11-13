package com.dealersautocenter.inventoryservice.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * @author chesterjavier
 * @Date 11/12/25
 */
@Configuration
@EnableMethodSecurity
public class SecurityConfig {

  /**
   * Returns a security filter chain that disables CSRF protection, authorizes requests to the /admin path for users with the GLOBAL_ADMIN role, and authorizes all other requests.
   * @param http the HTTP security object
   * @return a security filter chain
   * @throws Exception if an error occurs during the creation of the security filter chain
   */
  @Bean
  public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    http
        .csrf(AbstractHttpConfigurer::disable)
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/api/admin/**").hasRole("GLOBAL_ADMIN")
            .anyRequest().authenticated()
        )
        .headers(headers -> headers
            .frameOptions(FrameOptionsConfig::sameOrigin)
        )
        .httpBasic(withDefaults());

    return http.build();
  }

  /**
   * Creates an in-memory user details manager containing two users: globaladmin (role GLOBAL_ADMIN) and regularuser (role USER).
   * @return an in-memory user details manager
   */
  @Bean
  public UserDetailsService userDetailsService() {
    UserDetails admin = User.builder()
        .username("globaladmin")
        .password("{noop}password")
        .roles("GLOBAL_ADMIN")
        .build();

    UserDetails user = User.builder()
        .username("regularuser")
        .password("{noop}password")
        .roles("USER")
        .build();

    return new InMemoryUserDetailsManager(admin, user);
  }
}

