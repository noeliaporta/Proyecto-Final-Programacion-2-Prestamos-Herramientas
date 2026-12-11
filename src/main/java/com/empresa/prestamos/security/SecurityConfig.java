package com.empresa.prestamos.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(autorizacion -> autorizacion

                        // Recursos accesibles sin iniciar sesión
                        .requestMatchers(
                                "/login",
                                "/error",
                                "/css/**",
                                "/js/**",
                                "/images/**")
                        .permitAll()

                        // Solo el administrador
                        .requestMatchers("/empleados/**", "/roles/**", "/estadisticas/**")
                        .hasRole("ADMIN")

                        // Si querés clientes solo para el admin, descomentá estas dos:
                        // .requestMatchers(HttpMethod.POST, "/clientes/**").hasRole("ADMIN")
                        // .requestMatchers("/clientes/*/editar").hasRole("ADMIN")

                        // Todo lo demás requiere estar logueado
                        .anyRequest().authenticated())

                .formLogin(formulario -> formulario
                        .loginPage("/login")
                        .defaultSuccessUrl("/clientes", true)
                        .failureUrl("/login?error")
                        .permitAll())

                .logout(salida -> salida
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout")
                        .permitAll());

        return http.build();
    }
}