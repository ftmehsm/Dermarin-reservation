package com.example.dermarin.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.config.Customizer;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;

import java.util.UUID;

@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean AuthenticationManager authenticationManager(AuthenticationConfiguration c)throws Exception{return c.getAuthenticationManager();}
 @Bean UserDetailsService users(JdbcTemplate db){return username->{var list=db.query("select username,password_hash,role,active from admin_users where username=?",(r,n)->User.withUsername(r.getString(1)).password(r.getString(2)).roles(r.getString(3)).disabled(!r.getBoolean(4)).build(),username);if(list.isEmpty())throw new UsernameNotFoundException("User not found");return list.getFirst();};}
 @Bean
 SecurityFilterChain filter(HttpSecurity http) throws Exception {

  CookieCsrfTokenRepository csrfRepository =
          CookieCsrfTokenRepository.withHttpOnlyFalse();

  csrfRepository.setCookieCustomizer(cookie -> cookie
          .sameSite("None")
          .secure(true)
          .path("/")
  );

  CsrfTokenRequestHandler csrfHandler =
          new CsrfTokenRequestAttributeHandler();

  http
          .authorizeHttpRequests(a -> a
                  .requestMatchers(
                          "/api/v1/public/**",
                          "/api/v1/admin/auth/login",
                          "/api/v1/admin/auth/csrf",
                          "/v3/api-docs/**",
                          "/swagger-ui/**",
                          "/swagger-ui.html",
                          "/actuator/health"
                  ).permitAll()
                  .requestMatchers("/api/v1/admin/**")
                  .hasAnyRole("ADMIN", "RECEPTIONIST")
                  .anyRequest().permitAll()
          )
          .cors(Customizer.withDefaults())
          .httpBasic(Customizer.withDefaults())
          .csrf(c -> c
                  .csrfTokenRepository(csrfRepository)
                  .csrfTokenRequestHandler(csrfHandler)
                  .ignoringRequestMatchers(
                          "/api/v1/public/**",
                          "/api/v1/admin/auth/login"
                  )
          );

  return http.build();
 }
 @Bean CommandLineRunner bootstrap(JdbcTemplate db,PasswordEncoder encoder,
   @Value("${dermarin.security.admin-username:}") String username,@Value("${dermarin.security.admin-password:}") String password){
   return args->{if(username!=null&&!username.isBlank()&&password!=null&&!password.isBlank()&&db.queryForObject("select count(*) from admin_users where username=?",Integer.class,username)==0)db.update("insert into admin_users(id,username,password_hash,role) values(?,?,?,'ADMIN')",UUID.randomUUID(),username,encoder.encode(password));};
 }
}





