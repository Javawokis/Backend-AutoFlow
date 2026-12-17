package com.autoflow.javawokis.security;

import com.autoflow.javawokis.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.security.web.context.SecurityContextRepository;

/**
 * Seguridad con sesión y cookie JSESSIONID (D3). No se usan JWT ni tokens de acceso.
 * - Login propio en AuthController (sin formLogin ni httpBasic); logout de Spring en /api/auth/logout.
 * - CSRF desactivado por decisión del equipo; la cookie usa SameSite=Lax.
 * - UsuarioActivoFilter cierra la sesión de una cuenta que el admin desactivó.
 * - Front servido desde static: archivos públicos excepto administración y Mis pedidos.
 */
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JsonSecurityErrorHandler errorHandler;
    private final UsuarioRepository usuarioRepository;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .formLogin(form -> form.disable())
                .httpBasic(basic -> basic.disable())
                // Cierre de sesión: invalida la sesión, borra la cookie y responde 204 sin cuerpo.
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .logoutSuccessHandler((request, response, authentication) ->
                                response.setStatus(204)))
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED)
                        .sessionFixation(fixation -> fixation.changeSessionId()))
                .securityContext(context -> context.securityContextRepository(securityContextRepository()))
                .addFilterAfter(new UsuarioActivoFilter(usuarioRepository, errorHandler), SecurityContextHolderFilter.class)
                .authorizeHttpRequests(auth -> auth
                        // --- API pública: autenticación, catálogo, cupones, carrito de visitante y contacto ---
                        .requestMatchers(HttpMethod.POST, "/api/auth/registro", "/api/auth/login").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/api/cupones/**").permitAll()
                        .requestMatchers("/api/carrito", "/api/carrito/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/contacto").permitAll()
                        // --- Solo administradores ---
                        .requestMatchers("/api/admin/**", "/html/administracion-productos.html").hasRole("ADMIN")
                        // --- Requieren sesión: historial, pedidos y datos del usuario ---
                        .requestMatchers("/html/mis-pedidos.html", "/api/pedidos/**", "/api/auth/me").authenticated()
                        .requestMatchers("/api/**").authenticated()
                        // --- Archivos estáticos del front y página de error ---
                        .anyRequest().permitAll())
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errorHandler)
                        .accessDeniedHandler(errorHandler));
        return http.build();
    }

    /** Guarda el SecurityContext en la HttpSession; AuthController lo usa al iniciar sesión. */
    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(UsuarioDetailsService userDetailsService,
                                                       PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);
        return new ProviderManager(provider);
    }
}
