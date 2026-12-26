package com.aadarsh.library.security;
import com.aadarsh.library.model.Member;
import com.aadarsh.library.repo.MemberRepository;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import jakarta.servlet.DispatcherType;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.client.oidc.userinfo.*;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.core.*;
import org.springframework.security.oauth2.core.oidc.user.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.server.resource.authentication.*;
import org.springframework.security.web.SecurityFilterChain;
@Configuration
public class SecurityConfig {
  @Bean PasswordEncoder encoder(){ return new BCryptPasswordEncoder(); }
  @Bean SecretKeySpec key(@Value("${app.jwt-secret}") String s){ return new SecretKeySpec(s.getBytes(), "HmacSHA256"); }
  @Bean JwtEncoder jwtEncoder(SecretKeySpec k){ return new NimbusJwtEncoder(new ImmutableSecret<>(k)); }
  @Bean JwtDecoder jwtDecoder(SecretKeySpec k){ return NimbusJwtDecoder.withSecretKey(k).macAlgorithm(MacAlgorithm.HS256).build(); }
  @Bean AuthenticationManager authManager(AuthenticationConfiguration c) throws Exception { return c.getAuthenticationManager(); }
  @Bean UserDetailsService users(MemberRepository repo){
    return email -> repo.findByEmail(email).filter(m -> m.getPassword()!=null)
      .map(m -> User.withUsername(m.getEmail()).password(m.getPassword()).roles(m.getRole()).build())
      .orElseThrow(() -> new UsernameNotFoundException("Unknown user"));
  }
  @Bean @Order(1) SecurityFilterChain api(HttpSecurity http) throws Exception {
    var roles = new JwtGrantedAuthoritiesConverter();
    roles.setAuthoritiesClaimName("role"); roles.setAuthorityPrefix("ROLE_");
    var conv = new JwtAuthenticationConverter(); conv.setJwtGrantedAuthoritiesConverter(roles);
    return http.securityMatcher("/api/**").csrf(c -> c.disable())
      .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(a -> a.requestMatchers("/api/auth/**", "/api/books").permitAll()
        .requestMatchers("/api/loans/mine").authenticated()
        .requestMatchers("/api/loans/**").hasRole("ADMIN").anyRequest().authenticated())
      .oauth2ResourceServer(o -> o.jwt(j -> j.jwtAuthenticationConverter(conv))).build();
  }
  @Bean @Order(2) SecurityFilterChain web(HttpSecurity http, MemberRepository repo,
      ObjectProvider<ClientRegistrationRepository> google) throws Exception {
    http.authorizeHttpRequests(a -> a.dispatcherTypeMatchers(DispatcherType.FORWARD, DispatcherType.ERROR).permitAll()
        .requestMatchers("/admin/**").hasRole("ADMIN").anyRequest().authenticated());
    http.formLogin(f -> f.defaultSuccessUrl("/books", true));
    if (google.getIfAvailable()!=null)
      http.oauth2Login(o -> o.defaultSuccessUrl("/books", true).userInfoEndpoint(u -> u.oidcUserService(req -> {
        OidcUser g = new OidcUserService().loadUser(req);
        if (!Boolean.TRUE.equals(g.getEmailVerified())) throw new OAuth2AuthenticationException(new OAuth2Error("email_not_verified"));
        Member m = repo.findByEmail(g.getEmail())
          .orElseGet(() -> repo.save(new Member(g.getFullName(), g.getEmail(), null, "MEMBER")));
        if (m.getPassword()!=null) throw new OAuth2AuthenticationException(new OAuth2Error("use_password_login"));
        return new DefaultOidcUser(java.util.List.of(new SimpleGrantedAuthority("ROLE_"+m.getRole())), g.getIdToken(), g.getUserInfo(), "email");
      })));
    return http.build();
  }
}
