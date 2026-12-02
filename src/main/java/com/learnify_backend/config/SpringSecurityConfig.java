package com.learnify_backend.config;

import java.security.Security;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import lombok.AllArgsConstructor;
import com.learnify_backend.security.Jwt;
import com.learnify_backend.security.CustomUserDetailsService;
import com.learnify_backend.security.JwtAuthenticationFilter;

@Configuration
@EnableMethodSecurity
@AllArgsConstructor
public class SpringSecurityConfig {

        private UserDetailsService userDetailsService;

        private Jwt jwtAuthenticationEntryPoint;

        private JwtAuthenticationFilter jwtAuthenticationFilter;

        @Bean
        public CorsConfigurationSource corsConfigurationSource() {

                CorsConfiguration configuration = new CorsConfiguration();

                configuration.setAllowedOrigins(
                                List.of("http://localhost:3000"));

                configuration.setAllowedMethods(
                                List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));

                configuration.setAllowedHeaders(
                                List.of("*"));

                configuration.setAllowCredentials(true);

                UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

                source.registerCorsConfiguration("/**", configuration);

                return source;
        }

        @Bean
        public static PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        SecurityFilterChain filterChain(HttpSecurity http) throws Exception {

                http
                                .cors(Customizer.withDefaults())
                                .csrf((csrf) -> csrf.disable())

                                .authorizeHttpRequests(authz -> authz

                                                // Allow internal error dispatch

                                                .dispatcherTypeMatchers(
                                                                DispatcherType.ERROR)
                                                .permitAll()

                                                // Allow CORS preflight requests

                                                .requestMatchers(
                                                                HttpMethod.OPTIONS,
                                                                "/**")
                                                .permitAll()

                                                // ==========================================
                                                // PUBLIC AUTHENTICATION ENDPOINTS
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/auth/register",
                                                                "/api/auth/login",
                                                                "/api/auth/send-otp")
                                                .permitAll()

                                                // ==========================================
                                                // PUBLIC CATALOG ENDPOINTS
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/course/showAllCategories",
                                                                "/api/course/catalog/**")
                                                .permitAll()

                                                // ==========================================
                                                // ADMIN ENDPOINTS
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/course")
                                                .hasAuthority("ADMIN")

                                                // ==========================================
                                                // INSTRUCTOR - COURSE MANAGEMENT
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/course/createCourse")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/course/editCourse")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.DELETE,
                                                                "/api/course/deleteCourse")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/course/getInstructorCourses")
                                                .hasAuthority("INSTRUCTOR")

                                                // ==========================================
                                                // INSTRUCTOR - SECTION MANAGEMENT
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/course/section/**")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/course/section/**")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.DELETE,
                                                                "/api/course/section/**")
                                                .hasAuthority("INSTRUCTOR")

                                                // ==========================================
                                                // INSTRUCTOR - LECTURE MANAGEMENT
                                                // ==========================================

                                                .requestMatchers(
                                                                HttpMethod.POST,
                                                                "/api/course/subsection/**")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/course/subsection/**")
                                                .hasAuthority("INSTRUCTOR")

                                                .requestMatchers(
                                                                HttpMethod.DELETE,
                                                                "/api/course/subsection/**")

                                                .hasAuthority("INSTRUCTOR")

                                                // ==========================================
                                                // REMAINING ENDPOINTS
                                                // ==========================================
                                                // Profile management

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/profile/getUserDetails")
                                                .hasAnyAuthority(
                                                                "STUDENT",
                                                                "INSTRUCTOR",
                                                                "ADMIN")

                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/profile/updateProfile",
                                                                "/api/profile/updateDisplayPicture")
                                                .hasAnyAuthority(
                                                                "STUDENT",
                                                                "INSTRUCTOR",
                                                                "ADMIN")
                                                .requestMatchers(
                                                                HttpMethod.PUT,
                                                                "/api/auth/changePassword")
                                                .hasAnyAuthority(
                                                                "STUDENT",
                                                                "INSTRUCTOR",
                                                                "ADMIN")
                                                .anyRequest().authenticated())
                                .httpBasic(Customizer.withDefaults());

                http.exceptionHandling((exception) -> exception.authenticationEntryPoint(jwtAuthenticationEntryPoint));

                http.addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
                return configuration.getAuthenticationManager();
        }

        // @Bean
        // public UserDetailsService userDetailsService() {
        // UserDetails user = User.builder()
        // .username("user")
        // .password(passwordEncoder().encode("1234"))
        // .roles("USER")
        // .build();

        // UserDetails admin = User.builder()
        // .username("admin")
        // .password(passwordEncoder().encode("admin"))
        // .roles("ADMIN")
        // .build();

        // return new InMemoryUserDetailsManager(user, admin);
        // }
}
