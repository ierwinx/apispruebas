package com.ierwinx.apispruebas.services;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.ierwinx.apispruebas.models.TokenPeticion;
import com.ierwinx.apispruebas.models.TokenResponse;

@Service
public class TokenService {

    public final Duration VIGENCIA = Duration.ofHours(1);

    private final AuthenticationManager autenticacion;
    private final JwtEncoder codificador;
    private final Clock reloj;

    public TokenService(AuthenticationManager autenticacion, JwtEncoder codificador, Clock reloj) {
        this.autenticacion = autenticacion;
        this.codificador = codificador;
        this.reloj = reloj;
    }

    public TokenResponse emitir(TokenPeticion peticion) {
        Authentication usuario = autenticacion.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(peticion.correo(), peticion.contrasena()));
        String rol = usuario.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(a -> a.startsWith("ROLE_"))
            .map(a -> a.substring("ROLE_".length()))
            .findFirst().orElseThrow();

        Instant ahora = Instant.now(reloj);
        JwtClaimsSet datos = JwtClaimsSet.builder()
            .issuer("escuela-api")
            .subject(usuario.getName())
            .expiresAt(ahora.plus(VIGENCIA))
            .claim("rol", rol)
            .build();
        JwsHeader encabezado = JwsHeader.with(MacAlgorithm.HS256).build();

        String strToken = codificador.encode(JwtEncoderParameters.from(encabezado, datos)).getTokenValue();

        return new TokenResponse(strToken, "Bearer", VIGENCIA.toSeconds());
    }
    
}
