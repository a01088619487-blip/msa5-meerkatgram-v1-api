package com.meerkatgram.v1.domain.auth.controller;


import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final CookieManager cookieManager;

    @PostMapping("/login")
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> login(
        @Valid @RequestBody LoginRequestDTO loginRequestDTO
        , HttpServletResponse response
        ){
        //authService.login(loginRequestDTO);  AuthResponseDTO변경해야해서
        AuthResponseDTO result =authService.login(loginRequestDTO);
        //`authService` 치면 자동으로 `private final AuthService authService;`이 생성됨

        cookieManager.setRefreshTokenCookie(response,result.refreshToken());

        //return String.format("%s: %s",loginRequestDTO.email(),loginRequestDTO.password());
        return ResponseEntity.ok(GlobalResponseDTO.success(result));

    }
    @PostMapping("/reissue-token")
    public ResponseEntity<GlobalResponseDTO<AuthResponseDTO>> reissue(
        HttpServletRequest request, //클라이언트가 백엔드 서버에 왓을때 모든 정보를 가진 객체
        HttpServletResponse response //쿠키를 정보를 담은 객체?
        ){
        //쿠키에서 리프래시 토큰 획득
        String refreshToken = cookieManager.getRefreshToken(request)
            .orElseThrow(()->new BusinessException(CustomErrorCode.INVALID_TOKEN_ERROR,"리프레쉬토큰 없음"));

        //서비스 호출
        AuthResponseDTO result = authService.reissue(refreshToken);

        // 리프래시 토큰 쿠키에 저장
        cookieManager.setRefreshTokenCookie(response,result.refreshToken());
        return ResponseEntity.ok(GlobalResponseDTO.success(result));

    }
}
