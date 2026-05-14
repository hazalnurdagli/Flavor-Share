package com.flavorshare.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.RegexRequestMatcher;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        RegexRequestMatcher publicRecipeDetail = new RegexRequestMatcher("^/recipes/[0-9]+$", "GET");
        RegexRequestMatcher publicUserProfile = new RegexRequestMatcher("^/users/[0-9]+$", "GET");

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/css/**", "/images/**", "/h2-console/**").permitAll()                        .requestMatchers(HttpMethod.GET, "/", "/recipes", "/recipes/search", "/recipes/image/**",
                                "/users/*/profile-photo", "/login", "/register").permitAll()
                        .requestMatchers(HttpMethod.POST, "/register").permitAll()
                        .requestMatchers(publicRecipeDetail, publicUserProfile).permitAll()
                        .requestMatchers(HttpMethod.POST, "/recipes/*/comments", "/comments/*/replies",
                                "/recipes/*/like").authenticated()
                        .anyRequest().authenticated()
                )
                .formLogin(login -> login
                        .loginPage("/login")
                        .defaultSuccessUrl("/recipes", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/recipes")
                        .permitAll()
                )
                .csrf(csrf -> csrf.ignoringRequestMatchers("/h2-console/**"))
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()));

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
