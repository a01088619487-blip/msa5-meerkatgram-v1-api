package com.meerkatgram.v1.global.security.jwt;

import com.meerkatgram.v1.global.security.constant.RolePolicy;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.TokenType;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;

@Component
public class JwtProvider {
    private final JwtProperties jwtProperties;
    private final SecretKey secretKey; //사진5번상 오류가 난것을 확인할수잇음

    public JwtProvider(JwtProperties jwtProperties){
        this.jwtProperties = jwtProperties;
        this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret()));
        // 이두가지를 설정하면 빨간 오류줄은 사라라지지만 노란 줄은 아직잇음 사진6번
        //this.secretKey = Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.secret())); 대한 설명원함
        //암호화를 저장해서 필드에 저장한거다
        //별도 지정 ?
        //이번에는 @RequiredArgsConstructor 사용이 불가능하다고함
        // 넣을수있는 상황이 아니라고하심 왜?? 생성자 쪽에서 외부에서 받아와야함 (JwtProperties jwtProperties,SecretKey secretKey)
        //그리고 자바가 SecretKey Bean 객체가 아니라고하심 음? BI로 값을 받아올수잇는 값이 뭐..?==;;
        //아무튼 쓸수없는 패턴이므로 직접 지정해서 써야한다고함.
    }

    //총 3개의 메소드를 만들예정
    // Token은! 문자열이므로 String으로 만듬
    /**
     *  API 요청에서 사용하는 Access Token 작성
     * @param userId 유저 PK
     * @param  role 유저권한
     * @return 생성된 Access Token
     * */
    public String generateAccessToKen(long userId, RolePolicy role){
        return "";//에러 방지용
    }
    /**
     * Access Token을 재발급 받을 때 사용하는 Refresh Token 생성
     * @param userId 유저PK
     * @param role 유저권한
     * @return 생성 된 Refresh Token
     */  // 위의 /***/ 내용의  왜 두개로 작성한것인지의 차이를 모르겟숨 ㅠ..
    public String generateRefreshToKen(long userId, RolePolicy role){
        return this.generateToken(userId,role,TokenType.REFRESH, jwtProperties.refreshTokenExpiry());
    }

    private String generateToken(long userId, RolePolicy role, TokenType tokenType, int expiry){
        return ""; //에러 방지용
    }
}
