package com.meerkatgram.v1.global.security.jwt;

import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.constant.RolePolicy;
import com.meerkatgram.v1.global.security.jwt.config.JwtProperties;
import com.meerkatgram.v1.global.security.jwt.constant.TokenType;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.UUID;

@Component
public class JwtProvider {
    private final String TOKEN_TYPE_CLAIM = "token-type";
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
     * API 요청에서 사용하는 Access Token 작성
     * @param userId 유저PK
     * @param role 유저권한
     * @return 생성 된 Access Token
     */
    public String generateAccessToKen(long userId, RolePolicy role){
        return this.generateToken(userId,role,TokenType.ACCESS, jwtProperties.accessTokenExpiry());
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
    // 외부에서 접근할수있는 토큰을 외부 호출용 메소드와  프라이빗용 메소드를 만드는중? 맞낭?
    private String generateToken(long userId, RolePolicy role, TokenType tokenType, int expiry){
        Date now = new Date();//java.util로 사용 하면서 import java.util.Date; 설정됨
        //java.sal 과 java.util java.text 차이? 무엇
        return Jwts.builder()
            .header()// 헤더를 셋팅하겟다. 라는 메소드
            .type(jwtProperties.type())// 토큰 유형() 타입 메소드 호출 yaml에 있는 type: JWT,JwtProperties type
            //and로 인해서 끝맺음을 알수잇다? '그리고'가 아닌건가?
            .and() // 여기까지가 헤더 셋팅이엿다
            // 키와 벨류로 메소드 저장해서? 관습적으러 먼저 넣는 값들
            // Claim 설정!

            .id(UUID.randomUUID().toString()) //토큰의 id 임  여러개의 토큰이 발생할수있기 때문에 ※ userid 아님 !
            //이렇게 설정 하면 고유한 id 가 설정이된다 ex) xxxxx - xxxxx -xxxxx-xxxxx (글자수[영대소문자 및 숫자로 표기됨])
            // payload.jti 설정(토큰의 고유한 ID설정) 이다.
            //import java.util.UUID; 만들어짐

            .subject(String.valueOf(userId))//long 타입을 String타입으로 변환 userId
            //payload.sub 설정(유저를 특정 할수 있는 값)

            .issuer(jwtProperties.issuer()) // payload.iss 설정 (토큰 발급자)

            .issuedAt(now)//payload.iat 설정(토근 발급 시간)

            .expiration(new Date(now.getTime()+expiry)) //Date객체를 넣으면됨 int expiry
            //getTime 밀리초단위로 빼올수 있게됨 + int expiry
            //payload.exp (토큰 만료시간)
            //사진 2번 처럼 다섯개만 사용함

            .claim("role",role)//payload.role 설정 (유저권한) name: role

            .claim(TOKEN_TYPE_CLAIM,tokenType)//payload,token-type(토큰유형) 토큰의 유형도 name: token-type
            //절대 민감한 정보는 넣지말기 토큰의 넣으면 넣을수록 크기가 커지니 필요한 것들만 넣는게 가장 좋다
            // private final String TOKEN_TYPE_CLAIM을 만들어서  .claim("token-type",tokenType)에서 변경함


            .signWith(this.secretKey)//시그니쳐 설정 private final SecretKey secretKey

            .compact()
            ;
    }


    // 선생님께서 오타가 날수있기때문에 주셧음! 붙여넣기~
    // JwtPayloadDTO 에러가 나는 이유가 DTO를 안만들엇기때문이다!
    /**
     * Access Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractAccessTokenClaims(String token) {
        return this.extractClaims(token, TokenType.ACCESS);
    }

    /**
     * Refresh Token을 검증하고 Claims 추출
     */
    public JwtPayloadDTO extractRefreshTokenClaims(String token) {
        return this.extractClaims(token, TokenType.REFRESH);
    }

    /**
     * 서명과 만료 시간을 확인한 뒤 용도까지 확인
     *   - 하나라도 맞지 않으면 토큰 오류(`E04`)
     *   - 예외에 적은 문장은 로그용이며 응답에는 담지 않음
     */
    private JwtPayloadDTO extractClaims(String token, TokenType expectedType) {
        //expectedType - TokenType.ACCESS,TokenType.REFRESH
        //TokenType enum임

        try {
            Claims claims = Jwts.parser()// JWT를 파싱하기 위한 준비
                .verifyWith(this.secretKey)// JWT의 시그니쳐를 암호화 할때 사용한 시크릿 키를 설정
                .build()//끝맞침..  여기 밑에서부터 작업 시작
                .parseSignedClaims(token) // 토큰을 위변조 검증 & 클레임들을 추출해서 저장  2개를 동시에 함. JWT가..
                .getPayload()//추출한 claims들을 반환
                ;

            // 토큰 용도 확인
            if(!expectedType.name().equals(claims.get(TOKEN_TYPE_CLAIM, String.class))) { // class 객체다
                throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 종류가 맞지 않습니다.");
            }
            //TOKEN_TYPE_CLAIM 오류가  수정! 이미  .claim("token-type",tokenType) 여기서 위에서 사용하기때문에
            //TOKEN_TYPE_CLAIM 상수로 만들어야해서 최상단에 필드에 가서 private final String TOKEN_TYPE_CLAIM = "token-type";
            //만들어진것을 확인할수잇고

            return JwtPayloadDTO.builder()
                .userId(Long.parseLong(claims.getSubject()))
                .role(claims.get("role", String.class))
                .build(); //해당객체 반환
            //부족한것보다 과한게 낫다고하심


        //익셉션이  다른것을 확인할수잇다  ExpiredJwtException과 JwtException, IllegalArgumentException
        } catch (ExpiredJwtException e) {
            // GlobalExceptionHandler-@ExceptionHandler(BusinessException.class)
            // public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e ){
            //실행이 된다?
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰이 만료됐습니다.");
        } catch (JwtException | IllegalArgumentException e) {
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR, "토큰 검증에 실패했습니다.");
        }
    }
}


