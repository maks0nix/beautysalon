
package com.beautysalon.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.Map;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    // Main security settings
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        return http
                .csrf(AbstractHttpConfigurer::disable)

                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // Public access
                        .requestMatchers(
                                "/api/health",
                                "/api/auth/register"
                        ).permitAll()

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/services",
                                "/api/masters",
                                "/api/time-slots/available"
                        ).permitAll()

                        // Only administrators can view all slots
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/time-slots"
                        ).hasRole("ADMIN")

                        // Only administrators can manage services
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/services",
                                "/api/services/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/services/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/services/**"
                        ).hasRole("ADMIN")

                        // Only administrators can manage masters
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/masters",
                                "/api/masters/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/masters/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/masters/**"
                        ).hasRole("ADMIN")

                        // Only administrators can manage time slots
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/time-slots",
                                "/api/time-slots/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/time-slots/**"
                        ).hasRole("ADMIN")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/time-slots/**"
                        ).hasRole("ADMIN")

                        // Other API requests require authentication
                        .requestMatchers("/api/**").authenticated()

                        .anyRequest().denyAll()
                )

                .httpBasic(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .build();
    }

    // Password encryption
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Load users from MySQL
    @Bean
    public UserDetailsService userDetailsService(JdbcTemplate jdbcTemplate) {

        return username -> {

            List<Map<String, Object>> users =
                    jdbcTemplate.queryForList(
                            "SELECT login, password_hash, role " +
                                    "FROM Users WHERE login = ?",
                            username
                    );

            if (users.isEmpty()) {
                throw new UsernameNotFoundException("User not found");
            }

            Map<String, Object> user = users.get(0);

            return User.withUsername(
                            user.get("login").toString())
                    .password(user.get("password_hash").toString())
                    .roles(user.get("role").toString())
                    .build();
        };
    }
}
