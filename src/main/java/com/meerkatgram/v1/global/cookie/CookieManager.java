package com.meerkatgram.v1.global.cookie;

import com.meerkatgram.v1.global.cookie.config.CookieProperties;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Optional;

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
     * Request Header 에서 리프레시 토큰 쿠키의 값을 추출
     * @param  request
     * @return  쿠키값 (없으면 empty)
     * */

    //쿠키를 어찌 가져올것인가?
    public Optional<String> getRefreshToken(HttpServletRequest request){
        //쿠키 존재 여부 체크 if문 사용
        if (request.getCookies() == null){
            return Optional.empty();
        }

        //리프레시 토큰 추출
        //추출과 동시에 바로 return
        return Arrays.stream(request.getCookies())// `Cookie[]`을 Stream으로 변경->[ cookie,cookie..]
            // Cookie[] 스트림에서 쿠키명이`리프래시토큰 쿠키명`과 일치한 Cookie 개겣를 찾기
            .filter(cookie -> cookie.getName().equals(cookieProperties.refreshTokenName()))//equals()equals같다! 무엇이?cookieProperties에!refreshTokenName이!
            //필터라는 메소드는 람다식의 결과가 트루가 반환되는 쿠키객체를 모은다? cookie.getName-> Stream
            //이름이 맞는 쿠키만 남김 (아직 Stream<Cookie>)


            //어찌가져올랭?!
            .findFirst() // 그중 첫 번째 하나 → Optional<Cookie> (쿠키가 들어 있을 수도, 비어 있을 수도 있는 상자)
            .map(Cookie::getValue);// 쿠키 값만 추출 상자 안 쿠키를 값으로 바꿈 → Optional<String>
            // 상자가 비어 있으면 그냥 빈 상자로 넘어감


    }

    /**
     * 리프래시 토큰 쿠키 제거 (주의: 쿠키를 생성할 때와 같은 쿠키명과 경로를 사용해야 제거가 된다.)
     *  - 제거의 원리는 기존의 쿠키를 새로운 쿠키정보로 덮어쓰기하는 것이다.
     * @param  response 레스폰스 객체
     * */
    public void removeRefreshToken(HttpServletResponse response){
        this.addCookie(response,cookieProperties.refreshTokenName(),null,0,"/api/auth/reissue-token"); // value: null , maxAge:0, path:"/api/auth/reissue-token"
    } //받자마자 유효시간이 0s이므로 파기되는 ! 쿠키를 우리 서버에서 저장되어잇는 정보이므로 삭제는 불가능하지마 똑같은 이름에 똑같은 path으로 인해서 파기 하는!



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
