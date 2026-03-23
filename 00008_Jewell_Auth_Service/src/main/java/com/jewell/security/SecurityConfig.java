package com.jewell.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.jewell.exception.JwtAccessDeniedHandler;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Autowired
    private JwtFilter jwtFilter;

    @Autowired
    private JwtAuthEntryPoint authEntryPoint;

    @Autowired
    private JwtAccessDeniedHandler accessDeniedHandler;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .exceptionHandling(ex -> ex
                .authenticationEntryPoint(authEntryPoint)
                .accessDeniedHandler(accessDeniedHandler)
            )
            .authorizeHttpRequests(auth -> auth
                // 🔓 PUBLIC
                .requestMatchers("/api/auth/**").permitAll()

                // 👑 APP OWNER
                .requestMatchers("/api/customers/**").hasAuthority("ROLE_APP_OWNER")

                // 🏪 SHOP OWNER
                .requestMatchers("/api/orders/**").hasAnyAuthority("ROLE_APP_OWNER", "ROLE_SHOP_OWNER")
                .requestMatchers("/api/inventory/**").hasAnyAuthority("ROLE_APP_OWNER", "ROLE_SHOP_OWNER")
                .requestMatchers("/api/products/**").hasAnyAuthority("ROLE_APP_OWNER", "ROLE_SHOP_OWNER")

                // 🛠 KARIGAR
                .requestMatchers("/api/work/**").hasAnyAuthority("ROLE_APP_OWNER", "ROLE_KARIGAR")
                .requestMatchers("/api/karigar-services/**").hasAnyAuthority("ROLE_APP_OWNER", "ROLE_KARIGAR")

                .anyRequest().authenticated()
            )
            .sessionManagement(sess -> sess
                .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            );

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    AuthenticationManager authManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}