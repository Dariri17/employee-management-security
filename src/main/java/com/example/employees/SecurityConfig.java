package com.example.employees;
import javax.crypto.SecretKey;
import org.springframework.http.HttpMethod;
import javax.crypto.KeyGenerator;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
 @Bean PasswordEncoder passwordEncoder(){return new BCryptPasswordEncoder();}
 @Bean SecretKey jwtKey() throws Exception {var g=KeyGenerator.getInstance("HmacSHA256");g.init(256);return g.generateKey();}
 @Bean JwtEncoder jwtEncoder(SecretKey key){return new NimbusJwtEncoder(new ImmutableSecret<>(key));}
 @Bean JwtDecoder jwtDecoder(SecretKey key){return NimbusJwtDecoder.withSecretKey(key).build();}
 @Bean SecurityFilterChain security(HttpSecurity http, UserRepository users) throws Exception {
  return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
   .authorizeHttpRequests(a->a.requestMatchers("/api/auth/register","/api/auth/login").permitAll().requestMatchers("/api/users/me").authenticated().requestMatchers("/api/users/**","/api/users").hasRole("ADMIN").requestMatchers(HttpMethod.GET,"/api/employees/**","/api/departments/**","/api/projects/**").authenticated().requestMatchers(HttpMethod.POST,"/api/employees","/api/employees/*/projects/*").authenticated().requestMatchers(HttpMethod.PUT,"/api/employees/*").authenticated().requestMatchers("/api/employees/**","/api/departments/**","/api/projects/**").hasRole("ADMIN").anyRequest().denyAll())
   .oauth2ResourceServer(o->o.jwt(j->j.jwtAuthenticationConverter(token->{var u=users.findByUsername(token.getSubject()).orElseThrow(()->new org.springframework.security.oauth2.server.resource.InvalidBearerTokenException("Unknown user"));return new JwtAuthenticationToken(token,java.util.List.of(new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_"+u.role.name)));}))).build();
 }
}
