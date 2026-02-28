package pl.altkom.asc.lab.micronaut.poc.auth;

import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class InsuranceAgentJWTClaimsSetGenerator {

    @Value("${security.jwt.secret:pleaseChangeThisSecretForANewOne}")
    private String jwtSecret;

    @Value("${security.jwt.issuer:auth-service}")
    private String issuer;

    @Value("${security.jwt.expiration:86400}")
    private long expirationSeconds;

    public String generateToken(InsuranceAgentDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("avatar", userDetails.getAvatarUrl());
        
        List<String> roleNames = new ArrayList<>();
        for (org.springframework.security.core.GrantedAuthority auth : userDetails.getAuthorities()) {
            roleNames.add(auth.getAuthority());
        }
        claims.put("roles", roleNames);

        return createToken(claims, userDetails.getUsername());
    }

    private String createToken(Map<String, Object> claims, String subject) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expirationSeconds * 1000);

        byte[] secretBytes = jwtSecret.getBytes(StandardCharsets.UTF_8);
        SecretKeySpec signingKey = new SecretKeySpec(secretBytes, 0, secretBytes.length, SignatureAlgorithm.HS512.getJcaName());

        JwtBuilder builder = Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuer(issuer)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(signingKey, SignatureAlgorithm.HS512);

        return builder.compact();
    }
}
