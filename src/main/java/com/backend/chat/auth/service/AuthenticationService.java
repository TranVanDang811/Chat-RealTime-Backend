package com.backend.chat.auth.service;

import com.backend.chat.auth.dto.*;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jwt.SignedJWT;

import java.text.ParseException;

public interface AuthenticationService {
    AuthenticationResponse authenticate(AuthenticationRequest request);
    AuthenticationResponse refreshToken(RefreshRequest request) throws ParseException, JOSEException;
    void logout(LogoutRequest request) throws ParseException, JOSEException;
    AuthenticationResponse register(RegisterRequest request);
    boolean isTokenInvalidated(String jit);
    SignedJWT verifyToken(String token, boolean isRefresh)throws JOSEException, ParseException;
}

