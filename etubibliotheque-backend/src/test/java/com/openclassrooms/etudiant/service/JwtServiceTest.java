package com.openclassrooms.etudiant.service;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.oauth2.jwt.JwtException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import static org.assertj.core.api.Assertions.*;

class JwtServiceTest {
    private final byte[] key = "0123456789abcdef0123456789abcdef".getBytes(java.nio.charset.StandardCharsets.UTF_8);
    private final JwtService service = new JwtService(Base64.getEncoder().encodeToString(key), 3600);

    @Test
    void generatedTokenHasVerifiedIdentityAndLifetime() {
        var user = User.withUsername("agent").password("unused").authorities("ROLE_USER").build();
        var jwt = service.validateToken(service.generateToken(user));
        assertThat(jwt.getSubject()).isEqualTo("agent");
        assertThat(jwt.getExpiresAt()).isEqualTo(jwt.getIssuedAt().plusSeconds(3600));
        assertThat(jwt.getClaims()).doesNotContainKey("password");
    }

    @Test
    void rejectsTokenSignedWithAnotherKey() {
        var other = new JwtService(Base64.getEncoder().encodeToString(new byte[32]), 3600);
        var user = User.withUsername("agent").password("unused").authorities("ROLE_USER").build();
        assertThatThrownBy(() -> service.validateToken(other.generateToken(user))).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsExpiredSignedToken() throws Exception {
        var token = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), new JWTClaimsSet.Builder()
                .issuer("etudiant-backend").subject("agent")
                .issueTime(Date.from(Instant.now().minusSeconds(7200)))
                .expirationTime(Date.from(Instant.now().minusSeconds(3600))).build());
        token.sign(new MACSigner(key));
        assertThatThrownBy(() -> service.validateToken(token.serialize())).isInstanceOf(JwtException.class);
    }

    @Test
    void rejectsWeakKeyOrInvalidLifetime() {
        assertThatThrownBy(() -> new JwtService(Base64.getEncoder().encodeToString(new byte[16]), 3600))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new JwtService(Base64.getEncoder().encodeToString(key), 0))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
