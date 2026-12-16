package com.meerkatgram.v1.global.security.filter;


import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.security.jwt.JwtPayloadDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.NonNull;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/**
 * Access Token을 검증하고 인증정보를 SecurityContext에 저장하는 필터
 *  - 토큰이 없으면 비인증 상태로 통과( 접근 제어 컨트롤러의 `@PreAuthorize`에서 처리 )
 *  - 토큰이 유효하지 않으면 401 응답을 보냄. (어노싸이즈 에러 인증되지않앗다 라는 에러 권한에러)
 * */
@Slf4j // 로그를 찍는 도구(log)를 만들어 주는 어노테이션
@RequiredArgsConstructor // 프라이빗파이널 자동으로 셋팅해주는 생성자?
public class JwtAuthenticationFilter  extends OncePerRequestFilter { //extends OncePerRequestFilter 상속!
    //OncePerRequestFilter :한번 리퀘스트요청올때 딱한번 리퀘스트 실행해 줄 필터
   private final JwtProvider jwtProvider;
   private final JwtProperties jwtProperties;
   //이제 처음보는 객체...써볼거임!
    // 컨트롤로가 레스폰스 객체를 반환하는데 응답받는 형태보면 리슨?형태? 반환되는 처리가 객체 일경우 json으로 형변환 해주기때문에
    //시리얼나이즌? 처리는 스프링 MVC에서 리턴된 객체 한에서만 해주는거임
    private final ObjectMapper objectMapper;


    /**
     * 요청마다 딱 한번 실행되는 메소드
     * 실제 필터에서 실행해야할 로직을 작성
     * */
    @Override //인텔리제인으로 통해서 구현함
    protected void doFilterInternal(@NonNull HttpServletRequest request,
                                    @NonNull HttpServletResponse response,
                                    @NonNull FilterChain filterChain)
                                    throws ServletException, IOException {
        //필터로직 만들거임  비즈니스 로직 을 해야함
        //1번째로 만들어야할거 헤더에서 Access Token 추출
        Optional<String> accessToken = this.extractAccessTokenFromHeader(request);

        if (accessToken.isPresent()){ //null이 아니다라는 값을 내기위해사진2번 차이 설명원함
            try {
                // Access Token 검증 및 payload 추출
                //  JwtProvider->    * Access Token을 검증하고 Claims 추출
                //                   public JwtPayloadDTO 있는 이자리에 있는 거 사용!
                JwtPayloadDTO jwtPayloadDTO = jwtProvider.extractAccessTokenClaims(accessToken.get());
                // 왜 get으로 씀?~

                //인증 정보 생성(회원PK,비밀번호X,권한)
                // - Controller에선 'authentication.getName()'을 통해서 회원 PK획득 가능 -String.valueOf(jwtPayloadDTO.userId())
                // - `hasRole('SUPER')`를 통해 권한 획득 가능 현재는 안함!
                Authentication authentication =new UsernamePasswordAuthenticationToken(
                  String.valueOf(jwtPayloadDTO.userId()),
                  null, //credentials 이게 뭐징!?  값?
                    List.of(new SimpleGrantedAuthority("ROLE_"+jwtPayloadDTO.role()))
                );
                //Spring Security Context 에 생성산 인증정보 저장
                SecurityContextHolder.getContext().setAuthentication(authentication);
                //get이라는걸 참 많이 사용하넹 ㅇ..ㅇ
                //Spring Security 에 이렇게 쓰라고 규칙임 현재로썬 그래서 외워야한다고 함.
                //로직 흐름자체 이해도 가없는상태임 이잌
                //우리는 현재 값만 설정한거라고 함 시큐리시트에서 알아서 해주기때문에 실내 개반?만 깔고 가는거다??
            } catch (BusinessException e ){
                //BusinessException이 왜 나왓는가?! -jwtProvider.extractAccessTokenClaims(accessToken.get());때문이라는뎅?
                log.debug(e.getMessage(),e); // 로그처리를 하는데 왜 디버그 사용하는건지 궁금행!
                //그후 맨아래에 가서   private void writeErrorResponse(HttpServletRequest request, CustomErrorCode customErrorCode){
                //작성함. ? 왜??? 비즈니스 한다음에 디버그를 해서 왜 갑자기 write에러 레스폰스를 ??? 음???
                //작성후...
                this.writeErrorResponse(response,e.getCustomErrorCode()); //해당필드를 가져옴!
                return; //아무런값도 반환하지않고 return으로 끝낸다 왜? ->다음 필터 처리로 속행  을 위해  이거에대한 설명도 필요할듯.

            }
        }
        //다음 필터 처리로 속행 (이어서 처리하도록)
        filterChain.doFilter(request,response);
        //request - HttpServletRequest ,response -  HttpServletResponse




    }//doFilterInternal구현해야할 필터처리가 나옴.

    /**
     *  Request Header에서 `Authorization[name]: Bearer {토큰}[value]` 형식에서 토큰 값만 추출 하는 처리
     *  */ // 결론 토큰만 추출한다.Bearer 를(공백포함) 제거시키고!

    private Optional<String> extractAccessTokenFromHeader(HttpServletRequest request){
        //Optional<String> 쪽도 java.util이다.
        //Header 에서 `Authorization`의 값 획득
        String bearerToken = request.getHeader(jwtProperties.headerKey());
        //Authorization Yaml에헤더키에 있음 JwtProperties 에 headerKey
        //해당하는값이 null일경우

        // Header 에서 `Authorization`이 셋팅 되어 있지 않거나, 토큰의 값이 `Bearer `를 시작하지 않을경우 빈 Optional반환
        if (bearerToken == null || !bearerToken.startsWith(jwtProperties.scheme())){ //사진4 차이 궁금
            //사진4->파라미터 에따라서 달라지기때문에 아래꺼든 위에꺼든 상관없다고 함.
            return Optional.empty(); // 개발자 실수를 줄이기위한 객체 코드상객체
        }
        // "Bearer 1234413..." 이렇게 있으면 어찌 사용할것인가 [순수 엑센슨(1234413...) 내용만! 반환애햐 하는데 ]
        //1 . Bearer문자를 짤라서  사용하는 처리가 가장 좋을꺼같음!  ※다른처리도 있으면 보여줫으면 좋겠음!! 그리고 어느게 가장 좋은지 실용적인지에 대한 설명도 있으면 좋겟다!
        return Optional.of(bearerToken.substring(jwtProperties.scheme().length()).trim()); //of(value:)라는 메소드 설명 및 다른 주로 쓰는것도 추가설명원함
        //따라 적는거라서 내가 저기 jwtProperties에 scheme()를 만들엇는지 모르면 우째 =ㅅ=;;;
        //사진 1설명원함! 아무튼 이렇게 작성을 하면 Bearer 을 짤라서 엑센슨 토큰만 가져온다

    }

    /**
     * 오류 응답을 직접 장성
     *  - 필터에서는 컨트롤러보다 앞서 처리되는 영역이라서 `GlobalExceptionHandler`가 처리를 할 수 없다.
     */
    private void writeErrorResponse(HttpServletResponse response, CustomErrorCode customErrorCode) throws IOException{
            //사진1,3 에 IOException,HttpServlet 추가 설명ㅁ 원함,CustomErrorCode는 우리가 만든enum 파일!
            response.setStatus(customErrorCode.getHttpStatus().value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE); //사진2번 설명 원함
            response.setCharacterEncoding(StandardCharsets.UTF_8);
            response.getWriter().write(objectMapper.writeValueAsString(GlobalResponseDTO.error(customErrorCode)));//양식에 맞춘 DTO
    }
}
