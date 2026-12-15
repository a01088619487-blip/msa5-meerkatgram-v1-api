package com.meerkatgram.v1.global.security.config;


import com.meerkatgram.v1.global.security.filter.JwtAuthenticationFilter;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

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
}
