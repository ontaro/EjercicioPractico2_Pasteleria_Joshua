package com.pasteleria;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(auth -> auth
                .requestMatchers(
                        "/",
                        "/index",
                        "/webjars/**",
                        "/css/**",
                        "/img/**",
                        "/js/**",
                        "/postres/catalogo",
                        "/consultas/postres",
                        "/consultas/derivada",
                        "/consultas/jpql",
                        "/registro/**",
                        "/login",
                        "/acceso_denegado"
                ).permitAll()
                .requestMatchers(
                        "/categorias/**",
                        "/postres/**",
                        "/usuarios/**",
                        "/consultas/reporte",
                        "/consultas/reporte/**"
                ).hasRole("ADMIN")
                .requestMatchers(
                        "/carrito/**",
                        "/pedidos/**"
                ).hasRole("CLIENTE")
                .anyRequest().authenticated()
        )
                .formLogin(login -> login
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true)
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )
                .exceptionHandling(ex -> ex
                        .accessDeniedPage("/acceso_denegado")
                )
                .headers(headers -> headers
                        .frameOptions(frame -> frame.sameOrigin())
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}