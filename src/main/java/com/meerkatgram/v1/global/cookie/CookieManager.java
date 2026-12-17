package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class CookieManager {
    private final CookieProperties cookieProperties;
    private final JwtProperties jwtProperties;

    /**
     * 리프레시 토큰 쿠키에 저장
     * @param refreshToken 저장할 리프레시 토큰
     * */
    public void setRefreshTokenCookie(HttpServletResponse response, String refreshToken){
        this.addCookie(
            response,
            cookieProperties.refreshTokenName(),
            refreshToken,
            jwtProperties.refreshTokenExpiry() / 1000, // 밀리초 → 초 단위로 변환
            "/api/auth/reissue-token"

        );
    }

    /**
     * 쿠키를 설정하고 Response에 추가
     * @param response
     * @param name 쿠키명
     * @param value 쿠키값
     * @param maxAge 쿠키 유효 시간(초단위)
     * @param path 쿠키 전송허가 path
     * */

    private void addCookie(HttpServletResponse response, String name , String value, int maxAge, String path){
        Cookie cookie = new Cookie(name,value);// 해당 이름과 값으로 쿠키 인스턴스 생성
        cookie.setPath(path); //쿠키를 설정한 path에서만 보내도록 하는 설정
        cookie.setSecure(cookieProperties.secure());// 시큐어 설정
        cookie.setHttpOnly(true);// HTTP Only설정() 트루로 설정안하면 자바스크립트 코드로 조작이 가능하게된다.
        cookie.setMaxAge(maxAge);// 쿠키 유효 시간 설정(초단위)

        response.addCookie(cookie);
    }
}
