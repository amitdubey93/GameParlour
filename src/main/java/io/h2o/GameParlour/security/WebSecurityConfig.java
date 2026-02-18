package io.h2o.GameParlour.security;


import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import io.h2o.GameParlour.license.LicenseValidator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {

    @Autowired
    private LicenseValidator licenseValidator;

    @Autowired
    private MyUserDetailsServiceImpl myUserDetailsService;

//    private static final String[] WHITE_LIST_URL = {"/dashboard/**",
//            "/webjars/**",
//            "/swagger-ui.html"};

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        if(licenseValidator.isLicenseValid()){
            return http
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/login/**").permitAll()
//                            .requestMatchers("/renew/**").denyAll()
                            .requestMatchers("/dateWiseReport/**","/monthWiseReport/**","/dashboard","/systems").hasAnyAuthority("ROLE_ADMIN")
                            .anyRequest().authenticated())
                    .formLogin(Customizer.withDefaults())
                    .userDetailsService(myUserDetailsService)
                    .csrf(AbstractHttpConfigurer::disable)
                    .build();
        }else{
            return http.authorizeHttpRequests(auth -> auth.requestMatchers("/","/renew").permitAll())
                    .build();
        }

//        http.addFilterBefore(new LicenseFilter(licenseValidator),
//                UsernamePasswordAuthenticationFilter.class);
    }

//    @Bean
//    public WebSecurityCustomizer webSecurityCustomizer() {
//        return (web) -> web.ignoring().requestMatchers("/ignore1", "/ignore2");
//    }
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
//    @Bean
//    public DaoAuthenticationProvider authenticationProvider() {
//        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
//        authProvider.setUserDetailsService(myUserDetailsService);
//        authProvider.setPasswordEncoder(passwordEncoder());
//        return authProvider;
//    }

//    @Bean
//    public UserDetailsService userDetailsService() {
//        return new MyUserDetailsServiceImpl();
//    }

//    @Bean
//    public ObjectMapper objectMapper() {
//        ObjectMapper mapper = new ObjectMapper();
//        mapper.registerModule(new JavaTimeModule());
//        // Optional: Disable timestamps for readability
//        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
//        return mapper;
//    }
}