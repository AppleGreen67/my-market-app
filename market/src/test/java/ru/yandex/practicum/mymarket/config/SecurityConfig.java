package ru.yandex.practicum.mymarket.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.ReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.server.SecurityWebFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@TestConfiguration
@EnableWebFluxSecurity
public class SecurityConfig {

    public static final Logger log = LoggerFactory.getLogger(SecurityConfig.class);

    @Bean
    ReactiveUserDetailsService userDetailsService() {
        UserDetails user = User.withDefaultPasswordEncoder()
                .username("User1")
                .password("User1")
                .roles("USER")
                .build();
        return new MapReactiveUserDetailsService(
                user
        );
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        .pathMatchers("/*.jpg").permitAll()
                        .pathMatchers(HttpMethod.GET, "/items/**").permitAll()
                        .anyExchange().authenticated())
                .formLogin(withDefaults())
                .httpBasic(withDefaults())
                .build();
    }

}
