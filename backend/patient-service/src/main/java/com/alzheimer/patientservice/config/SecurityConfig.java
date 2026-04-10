package com.alzheimer.patientservice.config;

import java.util.Collections;
import java.util.Arrays;

import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.context.annotation.Bean;
import org.springframework.core.convert.converter.Converter;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors()
                .and()
                .csrf().disable()
                .authorizeRequests()
                .antMatchers("/public/**").permitAll()
                .antMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .antMatchers("/patient-service/api/**").permitAll()
                .antMatchers("/api/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/patient-service/api/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/patients/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/delivery-tasks/**").permitAll()
                .antMatchers("/api/delivery-tasks/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/routes/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/route-stops/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/staff-profiles/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/meal-slots/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/shifts/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/assignments/**").permitAll()
                .antMatchers(org.springframework.http.HttpMethod.GET, "/api/locations/**").permitAll()
                .anyRequest().authenticated()
                .and()
                .oauth2ResourceServer()
                .jwt()
                .jwtAuthenticationConverter(jwtAuthenticationConverter());
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Map Keycloak roles to Spring Security authorities.
     * - realm_access.roles -> ROLE_*
     * - resource_access.<client>.roles -> ROLE_*
     */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
        converter.setJwtGrantedAuthoritiesConverter(new KeycloakRolesConverter());
        return converter;
    }

    static class KeycloakRolesConverter implements Converter<Jwt, Collection<GrantedAuthority>> {
        private final JwtGrantedAuthoritiesConverter scopesConverter = new JwtGrantedAuthoritiesConverter();

        @Override
        public Collection<GrantedAuthority> convert(Jwt jwt) {
            Set<GrantedAuthority> authorities = new HashSet<>();

            // Keep default scope authorities (SCOPE_*)
            authorities.addAll(scopesConverter.convert(jwt));

            Map<String, Object> realmAccess = jwt.getClaim("realm_access");
            authorities.addAll(extractRolesFromAccessMap(realmAccess));

            Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
            if (resourceAccess != null) {
                for (Object clientAccessObj : resourceAccess.values()) {
                    if (clientAccessObj instanceof Map) {
                        @SuppressWarnings("unchecked")
                        Map<String, Object> clientAccess = (Map<String, Object>) clientAccessObj;
                        authorities.addAll(extractRolesFromAccessMap(clientAccess));
                    }
                }
            }

            return authorities;
        }

        private Collection<GrantedAuthority> extractRolesFromAccessMap(Map<String, Object> access) {
            if (access == null) {
                return Collections.emptySet();
            }
            Object rolesObj = access.get("roles");
            if (!(rolesObj instanceof Collection)) {
                return Collections.emptySet();
            }

            @SuppressWarnings("unchecked")
            Collection<Object> roles = (Collection<Object>) rolesObj;

            return roles.stream()
                    .filter(Objects::nonNull)
                    .map(String::valueOf)
                    .map(String::trim)
                    .filter(s -> s != null && !s.trim().isEmpty())
                    .map(String::toUpperCase)
                    .map(r -> new SimpleGrantedAuthority("ROLE_" + r))
                    .collect(Collectors.toSet());
        }
    }

}
