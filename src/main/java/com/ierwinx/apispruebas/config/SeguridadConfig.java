package com.ierwinx.apispruebas.config;

import com.ierwinx.apispruebas.entities.Rol;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SeguridadConfig {

    @Bean
    public SecurityFilterChain seguridad(HttpSecurity http) {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/token/autenticar", "/actuator/health", "/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()
                // Dar de alta, cambiar o dar de baja alumnos: solo la dirección
                .requestMatchers(HttpMethod.POST, "/alumnos/guardar").hasRole(Rol.ADMIN.name())
                .requestMatchers(HttpMethod.PUT, "/alumnos/actualizar/*").hasRole(Rol.ADMIN.name())
                .requestMatchers(HttpMethod.DELETE, "/alumnos/delete/*").hasRole(Rol.ADMIN.name())
                // Lo demás, con un token válido (y los permisos por grupo de @PreAuthorize)
                .anyRequest().authenticated()
            )
            // Cada petición trae su token: no hay sesión ni cookies, así que tampoco hace falta CSRF
            .sessionManagement(sesion -> sesion.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(csrf -> csrf.disable())
            // Lee "Authorization: Bearer <token>", revisa la firma y el vencimiento, y saca el usuario y su rol
            .oauth2ResourceServer(servidor -> servidor.jwt(jwt -> jwt.jwtAuthenticationConverter(rolDelToken())));

        return http.build();
    }

    private static JwtAuthenticationConverter rolDelToken() {
        JwtGrantedAuthoritiesConverter roles = new JwtGrantedAuthoritiesConverter();
        roles.setAuthoritiesClaimName("rol");
        roles.setAuthorityPrefix("ROLE_");
        JwtAuthenticationConverter convertidor = new JwtAuthenticationConverter();
        convertidor.setJwtGrantedAuthoritiesConverter(roles);
        return convertidor;
    }

    // El rol viaja en el dato "rol" del token (ADMIN, DOCENTE); Spring Security lo quiere como ROLE_ADMIN.
     @Bean
    public SecretKey llaveDeTokens(@Value("${escuela.jwt.secreto}") String secreto) {
        byte[] bytes = secreto.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) {
            throw new IllegalStateException("escuela.jwt.secreto debe tener al menos 32 bytes");
        }
        return new SecretKeySpec(bytes, "HmacSHA256");
    }

    // La llave con la que se firman y se revisan los tokens (HMAC con SHA-256: la misma para las dos cosas).
    @Bean
    public JwtEncoder codificadorDeTokens(SecretKey llave) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(llave));
    }

    @Bean
    public JwtDecoder decodificadorDeTokens(SecretKey llave) {
        return NimbusJwtDecoder.withSecretKey(llave).macAlgorithm(MacAlgorithm.HS256).build();
    }

    @Bean
    public Clock reloj() {
        return Clock.systemUTC();
    }

    // Revisa correo y contraseña contra la tabla usuarios; lo usa TokenServicio.
    @Bean
    public AuthenticationManager autenticacion(UserDetailsService usuarios, PasswordEncoder codificador) {
        DaoAuthenticationProvider proveedor = new DaoAuthenticationProvider(usuarios);
        proveedor.setPasswordEncoder(codificador);
        return new ProviderManager(proveedor);
    }

    @Bean
    public PasswordEncoder codificadorDeContrasenas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}
