package com.meerkatgram.v1.domain.auth.controller;


import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.response.AuthResponseDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import com.meerkatgram.v1.global.cookie.CookieManager;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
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
}
