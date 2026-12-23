package com.meerkatgram.v1.global.security.config;


import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Configuration  // 너가 자동으로 관리해줘? 클래스 레벨에 Bean등록해서?? 하는 어노테이션
//-> Spring boot가 `@Bean`메소드를 자동으로 관리하고 의존성 주입할 수 있도록 지정하는 클레스 레벨의 어노테이션
@EnableWebSecurity // 해당 클레스를 Spring Security로 등록해서 사용하겟다.

@EnableMethodSecurity // 메소드 레벨 권한 제어 활성화 하기 위한 어노테이션(@PreAuthorize)

public class SecurityConfiguration { //우리는 세션만 할거임 쿠키no
    @Bean //메소드의 반환하는 객체를 Spring Boot가 Bean으로 등록해서 자동으로 관리
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper){ //HttpSecurity 클래스
        return httpSecurity
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            // 세션 비활성 설정
            // (sessionManagementConfigurer<HttpSecurity> session->)세션 비활성 설정
            //람다식만 나오면 너무 어려웡..;;

            .httpBasic(AbstractHttpConfigurer::disable) //SSR이 아니므로 화면생성 비활성 설정
            //page 기능?
            //람다식으로 적는다고 하면 사진 1번
            .formLogin(AbstractHttpConfigurer::disable)// SSR이 아니므로 폼로그인 기능 비활성화 설정
            // login기능?
            .logout(AbstractHttpConfigurer::disable)// 기본 로그아웃 기능 비활성화 설정
            .csrf(AbstractHttpConfigurer::disable)// CSRF 토큰 인증 비활성 설정
            // 컨트롤러에 도착하기 전에 Access Token 확인 필터를 실행 ->'JwtAuthenticationFilter'필터를 실행

            .cors(Customizer.withDefaults()) // `corsConfiurationSource()` Bean을 적용하는 메서드 추가함

            .addFilterBefore(
                new JwtAuthenticationFilter(jwtProvider,jwtProperties,objectMapper),// 실행할 필터 인스턴스
                UsernamePasswordAuthenticationFilter.class)//해당 필터에서 생성한 인증 정보 객체의 리터럴
                // 사진4번으로 통해서 파라미터 4개 받는걸 확인할 수있음
                //그리고 파라미터를 넣으면 바뀌는것을 확인 할수있음 사진 5
            //filterChain(HttpSecurity httpSecurity){->filterChain(HttpSecurity httpSecurity, JwtProvider jwtProvider, JwtProperties jwtProperties, ObjectMapper objectMapper) 변경된것을 확인
            //addFilterBefore()를 사용할려면 authorizeHttpRequests 직전에 적용을 해야지 된다고함 왜?
            .authorizeHttpRequests(request -> request.anyRequest().permitAll())
            // 인증 여부와 무관하게 모든 요청 통과 - 인가는 각 Controller의 @PreAuthorize가 담당
            //AuthorizationManagerRequestMat...?
            //인증정보를 시큐리티는 통과! 권한이 맞든아니든 우리킄 컨트롤러에서!
            .build();
        //반환된 객체를 스프링에서 알아서...

    }


    /**
     * Cors 설정
     *  - Cross Origin에서 브라우저와 서버가 통신을 할때, 브라우저에서 발생시키는 에러
     *  - 허용할 회면의 주소는 `application.yaml` 에 `cors.allowed-origins` 에 설정 하고 있음*/
    @Bean
    public CorsConfigurationSource corsConfigurationSource(CorsProperties corsProperties) { // 사진 1,2번을 보고 cors 차이점
        CorsConfiguration configuration = new CorsConfiguration(); //사진 3번은 어떤건지 모르겟음  순수 궁금증

        // Cross Origin 요청을 허용할 도메인 (Origin) 목록을 설정하는 처리
        configuration.setAllowedOrigins(corsProperties.allowedOrigins());

        // 허용할 Http Method 목록 설정(`OPTIONS`는 PreFlight 요청을 위해 추가 필수 )
        configuration.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));//리스트를 만든적이없어서 바로 여기서 만듬
        // OPTIONS HTTP의심화 버전...OPTIONS.... 해당서버에 접속하고싶을때 프리플라이 ?서버가 살아잇는지 확인하고 실제로 가고싶은 본 요청? 믱==;;
        // OPTIONS를 빼먹으면 요청이 안된다?? 프리플라이트 요청을 허용하기위해서 추가해줘야하는것

        // 허용할 Http Header 목록 설정
        configuration.setAllowedHeaders(List.of("*")); //e1 : "*" <-e1이 뭐고(파라미터 명의? 엘리멘트1 ...엘리멘트2... 뜨는정도임..) * <-이건 모두 ALL  인건가? ?

        // Credential 정보(Cookie,Authorization, Header 등등..) 허용 설정
        configuration.setAllowCredentials(true);
        // 기본적인 CORS 설정 끝!

        //URL 패턴별로 CORS 설정을 맵핑할 Source 객체 생성
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        // 어플리케이션의 모든 경로에 대해 CORS 정책을 적용 시키는 설정

        source.registerCorsConfiguration("/**",configuration);

        return  source;

    }
}
