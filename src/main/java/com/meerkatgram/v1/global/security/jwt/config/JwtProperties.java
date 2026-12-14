package com.meerkatgram.v1.global.security.jwt.config;


import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "jwt") // yml에서 값을 찾을 시작 경로
public record JwtProperties(
    String issuer,
    String type,
    int accessTokenExpiry,
    int refreshTokenExpiry,
    String headerKey,
    String scheme,
    String secret
){
}
