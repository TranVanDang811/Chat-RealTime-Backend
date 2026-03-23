package com.backend.chat.config;

import com.backend.chat.auth.repository.InvalidatedTokenRepository;
import com.backend.chat.auth.service.AuthenticationService;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSVerifier;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.SignedJWT;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import javax.crypto.spec.SecretKeySpec;
import java.text.ParseException;
import java.util.Date;

@Component
public class CustomJwtDecoder implements JwtDecoder {


    @Value("${jwt.signerKey}")
    private String signerKey;


    @Autowired
    private AuthenticationService authenticationService;


    private NimbusJwtDecoder nimbusJwtDecoder = null;


    private static final Logger logger = LoggerFactory.getLogger(CustomJwtDecoder.class);


    @Override
    public Jwt decode(String token) throws JwtException {
        try {

            SignedJWT signedJWT = SignedJWT.parse(token);

            JWSVerifier verifier = new MACVerifier(signerKey.getBytes());

            if (!signedJWT.verify(verifier)) {
                throw new JwtException("Invalid signature");
            }

            Date expiryTime = signedJWT.getJWTClaimsSet().getExpirationTime();
            if (expiryTime.before(new Date())) {
                throw new JwtException("Token expired");
            }


            String jit = signedJWT.getJWTClaimsSet().getJWTID();
            if (authenticationService.isTokenInvalidated(jit)) {
                throw new JwtException("Token invalidated");
            }

            return nimbusJwtDecoder.decode(token);

        } catch (Exception e) {
            throw new JwtException("Invalid token", e);
        }
    }

    @PostConstruct
    public void init() {
        if (signerKey == null || signerKey.isBlank()) {
            throw new IllegalStateException("JWT signerKey is missing or empty");
        }
        SecretKeySpec secretKeySpec = new SecretKeySpec(signerKey.getBytes(), "HmacSHA512");
        nimbusJwtDecoder = NimbusJwtDecoder.withSecretKey(secretKeySpec)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();
    }



}
