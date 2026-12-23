package com.meerkatgram.v1.domain.auth.service;

import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.mapper.UserMapper;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.security.jwt.JwtPayloadDTO;
import com.meerkatgram.v1.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor

public class AuthService {
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProvider jwtProvider;


    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO login(LoginRequestDTO loginRequestDTO){
        // 이메일로 유저 정보를 획득 & 가입 여부 체크
        User user = userMapper.findByEmail(loginRequestDTO.email())
        //userMapper작성하면     private final UserMapper userMapper; 인텔리제이에서 자동 생성
        //사진1번 오류 findByEmail 오류가나서 람다식으로!
            .orElseThrow(()->new BusinessException(
                CustomErrorCode.LOGIN_FAILED_ERROR,"아이디와 비밀번호를 확인해주세요"));

        // 탈퇴 여부 확인 is_withrawn_at
        if (user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.ALREADY_LOGGED_IN_ERROR,"탈퇴한 회원입니다.");
        }

        // 비밀번호 체크
        if (!passwordEncoder.matches(loginRequestDTO.password(), user.getPassword())){
            throw new BusinessException(CustomErrorCode.LOGIN_FAILED_ERROR,"아이디와 비밀번호를 확인해주세요.");
        }   // fals일때 throw 연산사 사용해야 하므로 ! 붙임. 낫연산자

        // 토큰 생성
        String accessToken = jwtProvider.generateAccessToKen(user.getId(),user.getRole());
        String refreshToken = jwtProvider.generateRefreshToKen(user.getId(),user.getRole());


        // 리프레시 토큰 DB저장
        userMapper.updateRefreshToken(user.getId(),refreshToken);


        // 컨트롤러에 user정보와 토큰 반환
        return AuthResponseDTO.from(user,accessToken,refreshToken);

    }

    @Transactional(rollbackFor = Exception.class)
    public AuthResponseDTO reissue(String refreshToken){
        //리프래시 토큰 검증 및 클레임 추출
        JwtPayloadDTO jwtPayloadDTO =jwtProvider.extractRefreshTokenClaims(refreshToken);

        //유저 획득 및 가입 여부 확인
        User user = userMapper.findById(jwtPayloadDTO.userId())
            .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"유효하지 않은 회원의 토큰입니다."));

        //탈퇴 여부 확인
        if (user.getIsWithdraw()){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"탈퇴한 회원입니다.");
        }

        //비로그인 상태 확인
        if (user.getRefreshToken() == null){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"비로그인 상태입니다.");
        }

        //리프래시 토크 일치 확인
        if(!refreshToken.equals(user.getRefreshToken())){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"토큰 불일치입니다.");
        }

        // 토큰 생성
        String newAccessToken = jwtProvider.generateAccessToKen(user.getId(),user.getRole());
        String newRefreshToken = jwtProvider.generateRefreshToKen(user.getId(),user.getRole());
        //새로운 토큰으로 받아줘야함!~


        // 인증 정보 생성
        AuthResponseDTO authResponseDTO = AuthResponseDTO.from(user,newAccessToken,newRefreshToken);

        // 같은 리프래시 토큰으로 먼저 처리된 요청이 있는지 확인
        if (userMapper.rotateRefreshToken(user.getId(),refreshToken,newRefreshToken) ==0 ){
            throw new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"이미 사용한 토큰입니다.");
        }

        return authResponseDTO;

    }
    @Transactional(rollbackFor = Exception.class)
    public void logout(long userId){
        //유저 정보 획득
        User user = userMapper.findById(userId)
            .orElseThrow(()-> new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"존재하지 않는 회원입니다."));

        // DB에 저장한 리프래시 토큰 파기 (user를..? Null로 갱신)
        // UserMapper->int updateRefreshToken(@Param("id") long id, @Param("refreshToken") String refreshToken);
        userMapper.updateRefreshToken(user.getId(), null); //refreshToken:null
        //Service에 할 처리는 끝이고 나머지는 Cookie는 컨트롤러에 서 해야함!
    }

}
