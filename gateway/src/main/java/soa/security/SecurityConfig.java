package soa.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .formLogin(form -> form.disable())
            .httpBasic(basic -> basic.disable())
            .logout(logout -> logout.disable())

            .exceptionHandling(exception -> exception
                .authenticationEntryPoint(
                    new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                .accessDeniedHandler(accessDeniedHandler())
            )

            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/auth/**").permitAll()

                // Student permissions
                .requestMatchers(HttpMethod.GET, "/students/**")
                    .hasAnyRole("ADMIN", "FACULTY")
                .requestMatchers(HttpMethod.POST, "/students/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/students/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/students/**")
                    .hasRole("ADMIN")

                // Attendance permissions
                .requestMatchers(HttpMethod.GET, "/attendance/**")
                    .hasAnyRole("ADMIN", "FACULTY")
                .requestMatchers(HttpMethod.POST, "/attendance/**")
                    .hasAnyRole("ADMIN", "FACULTY")
                .requestMatchers(HttpMethod.PUT, "/attendance/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/attendance/**")
                    .hasRole("ADMIN")

                // Result permissions
                .requestMatchers(HttpMethod.GET, "/results/**")
                    .hasAnyRole("ADMIN", "FACULTY")
                .requestMatchers(HttpMethod.POST, "/results/**")
                    .hasAnyRole("ADMIN", "FACULTY")
                .requestMatchers(HttpMethod.PUT, "/results/**")
                    .hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/results/**")
                    .hasRole("ADMIN")

                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, exception) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"error\":\"You do not have permission to access this resource\"}"
            );
        };
    }
}