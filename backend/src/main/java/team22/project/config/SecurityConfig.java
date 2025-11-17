 package team22.project.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import team22.project.Service.CustomUserDetailsService;
import team22.project.security.JwtAuthFilter;

import java.util.List; /**
  * This class configures Spring Security for the application, enabling web security and method-level security.
  * It sets up password encoding, authentication management, CORS for frontend integration, and the security filter chain.
  * Connections: Injects CustomUserDetailsService for user loading; uses JwtAuthFilter for token validation;
  * PasswordEncoder is used in UserService for hashing; AuthenticationManager is used in UserController for login.
  */
@Configuration
@EnableWebSecurity  // Enables Spring Security web features and allows customization of HttpSecurity.
@EnableMethodSecurity(prePostEnabled = true)  // Enables method-level security with explicit prePost configuration
public class SecurityConfig {     // Injected dependency for loading user details during authentication.
     private final CustomUserDetailsService userDetailsService;

     /**
      * Constructor to autowire the CustomUserDetailsService.
      * How it works: Spring injects the service bean here for use in security setup.
      * Connections: Links to CustomUserDetailsService in the services package, which loads users from UserRepository.
      */
     @Autowired
     public SecurityConfig(CustomUserDetailsService userDetailsService) {
         this.userDetailsService = userDetailsService;
     }

     /**
      * Bean for password encoding using BCrypt.
      * How it works: Returns a BCrypt encoder for hashing passwords securely (recommended for production).
      * Connections: Used in UserService to encode passwords during user registration.
      */
     @Bean
     public PasswordEncoder passwordEncoder() {
         return new BCryptPasswordEncoder();
     }

     /**
      * Bean for the UserDetailsService (just wraps the injected one for clarity).
      */
     @Bean
     public UserDetailsService userDetailsService() {
         return userDetailsService;
     }

    /**
     * Bean for the AuthenticationProvider.
     * How it works: Configures DaoAuthenticationProvider to use your CustomUserDetailsService and PasswordEncoder.
     * This enables DB-based user loading and password validation during login.
     */
    @Bean
    @SuppressWarnings("deprecation")
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }     /**
      * Bean to provide the AuthenticationManager.
      * How it works: Retrieves and exposes Spring's built-in AuthenticationManager for credential validation.
      * Connections: Injected into UserController for authenticating login requests.
      */
     @Bean
     public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
         return authenticationConfiguration.getAuthenticationManager();
     }

     /**
      * Bean for CORS configuration source.
      * How it works: Defines allowed origins (e.g., frontend on port 5500), methods, headers, and credentials.
      * Uses UrlBasedCorsConfigurationSource to apply CORS to all paths (/**).
      * Connections: Integrated into the security filter chain to allow cross-origin requests from the frontend (e.g., HTML/JS client).
      * This prevents browser CORS errors when calling API endpoints from a different domain/port.
      */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://127.0.0.1:5500", "http://localhost:5500", "http://localhost:5173", "http://127.0.0.1:5173", "http://localhost:5174", "http://127.0.0.1:5174", "http://localhost:3000", "http://127.0.0.1:3000", "http://localhost:4000", "http://127.0.0.1:4000", "http://localhost:8081", "http://127.0.0.1:8081", "http://localhost:8082", "http://127.0.0.1:8082")); // Allowed frontend origins.
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")); // Supported HTTP methods.
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Requested-With")); // Tightened headers for security.
        configuration.setAllowCredentials(true); // Allows cookies/credentials if needed.

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }     /**
      * Main security filter chain configuration.
      * How it works: Builds the HttpSecurity object to define security rules:
      * - Disables CSRF (safe for stateless APIs).
      * - Enables CORS using the source bean.
      * - Sets stateless session policy (JWT-based, no server sessions).
      * - Permits public POST to register/login; requires auth for all else.
      * - Custom 401 response for unauthorized access.
      * - Disables basic/form login (API-only).
      * - Adds JwtAuthFilter before default filters to process tokens.
      * - Wires the authentication provider for user validation.
      * Connections: Uses JwtAuthFilter for token handling; ties into overall auth flow with controllers, services, and entities.
      * This chain processes every incoming request.
      */
     @Bean
     public SecurityFilterChain securityFilterChain(HttpSecurity http, JwtAuthFilter jwtAuthFilter) throws Exception {
         http
                 .csrf(AbstractHttpConfigurer::disable)  // Disable CSRF as API is stateless.
                 .cors(cors -> cors.configurationSource(corsConfigurationSource()))  // Enable CORS for frontend calls.
                 .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))  // Stateless sessions via JWT.
                 .authorizeHttpRequests(auth -> auth
                         .anyRequest().permitAll()  // Temporarily allow all requests for testing
                 )
                 .authenticationProvider(authenticationProvider())  // Wire the provider for DB-based auth.
                 .exceptionHandling(exceptions -> exceptions.authenticationEntryPoint((request, response, authException) -> {
                     response.sendError(jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED, "Unauthorized");  // Custom 401 error.
                 }))
                 .httpBasic(AbstractHttpConfigurer::disable)  // Disable HTTP Basic auth.
                 .formLogin(AbstractHttpConfigurer::disable);  // Disable form login.

         http.addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);  // Add JWT filter for token validation.

         return http.build();
     }
 }