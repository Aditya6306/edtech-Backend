package com.learnify_backend.config;

import java.util.List;

import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.Customizer;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import org.springframework.http.HttpMethod;

import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;

import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import jakarta.servlet.DispatcherType;

import lombok.AllArgsConstructor;

import com.learnify_backend.security.Jwt;
import com.learnify_backend.security.JwtAuthenticationFilter;


@Configuration
@EnableMethodSecurity
@AllArgsConstructor
public class SpringSecurityConfig {

    private UserDetailsService userDetailsService;

    private Jwt jwtAuthenticationEntryPoint;

    private JwtAuthenticationFilter jwtAuthenticationFilter;


    // =====================================================
    // CORS CONFIGURATION
    // =====================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration =
                new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:3000")
        );

        configuration.setAllowedMethods(
                List.of(
                        "GET",
                        "POST",
                        "PUT",
                        "DELETE",
                        "PATCH",
                        "OPTIONS"
                )
        );

        configuration.setAllowedHeaders(
                List.of("*")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration(
                "/**",
                configuration
        );

        return source;
    }


    // =====================================================
    // PASSWORD ENCODER
    // =====================================================

    @Bean
    public static PasswordEncoder passwordEncoder() {

        return new BCryptPasswordEncoder();
    }


    // =====================================================
    // SECURITY FILTER CHAIN
    // =====================================================

    @Bean
    SecurityFilterChain filterChain(
            HttpSecurity http) throws Exception {

        http
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(authz -> authz


                        // ==================================
                        // INTERNAL ERROR DISPATCH
                        // ==================================

                        .dispatcherTypeMatchers(
                                DispatcherType.ERROR
                        )
                        .permitAll()


                        // ==================================
                        // CORS PREFLIGHT REQUESTS
                        // ==================================

                        .requestMatchers(
                                HttpMethod.OPTIONS,
                                "/**"
                        )
                        .permitAll()


                        // ==================================
                        // PUBLIC AUTHENTICATION ENDPOINTS
                        // ==================================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/auth/register",
                                "/api/auth/login",
                                "/api/auth/send-otp"
                        )
                        .permitAll()


                        // ==================================
                        // PUBLIC COURSE CATALOG
                        // ==================================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/course/showAllCategories",
                                "/api/course/catalog/**",
                                "/api/course",
                                "/api/course/{id:[0-9]+}",
                                "/api/course/category/{categoryId:[0-9]+}",
                                "/api/course/getCourseDetails/{courseId:[0-9]+}"
                        )
                        .permitAll()


                        // ==================================
                        // LECTURE PLAYBACK
                        // Authorization is checked in service
                        // ==================================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/course/subsection/{id:[0-9]+}/playback"
                        )
                        .permitAll()


                        // ==================================
                        // ADMIN ENDPOINTS
                        // ==================================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/course"
                        )
                        .hasAuthority("ADMIN")


                        // ==================================
                        // INSTRUCTOR COURSE MANAGEMENT
                        // ==================================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/course/createCourse"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/course/editCourse"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/course/deleteCourse"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/course/getInstructorCourses"
                        )
                        .hasAuthority("INSTRUCTOR")


                        // ==================================
                        // INSTRUCTOR SECTION MANAGEMENT
                        // ==================================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/course/section/**"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/course/section/**"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/course/section/**"
                        )
                        .hasAuthority("INSTRUCTOR")


                        // ==================================
                        // INSTRUCTOR LECTURE MANAGEMENT
                        // ==================================

                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/course/subsection/**"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/course/subsection/**"
                        )
                        .hasAuthority("INSTRUCTOR")

                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/course/subsection/**"
                        )
                        .hasAuthority("INSTRUCTOR")


                        // ==================================
                        // PROFILE MANAGEMENT
                        // ==================================

                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/profile/getUserDetails"
                        )
                        .hasAnyAuthority(
                                "STUDENT",
                                "INSTRUCTOR",
                                "ADMIN"
                        )

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/profile/updateProfile",
                                "/api/profile/updateDisplayPicture"
                        )
                        .hasAnyAuthority(
                                "STUDENT",
                                "INSTRUCTOR",
                                "ADMIN"
                        )

                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/auth/changePassword"
                        )
                        .hasAnyAuthority(
                                "STUDENT",
                                "INSTRUCTOR",
                                "ADMIN"
                        )


                        // ==================================
                        // REMAINING ENDPOINTS
                        // ==================================

                        .anyRequest()
                        .authenticated()
                )

                .httpBasic(Customizer.withDefaults());


        // Handle authentication errors

        http.exceptionHandling(exception ->
                exception.authenticationEntryPoint(
                        jwtAuthenticationEntryPoint
                )
        );


        // Register JWT authentication filter

        http.addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
        );

        return http.build();
    }


    // =====================================================
    // AUTHENTICATION MANAGER
    // =====================================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration)
            throws Exception {

        return configuration.getAuthenticationManager();
    }
}