package com.meerkatgram.v1.domain.auth.controller;


import com.meerkatgram.v1.domain.auth.request.LoginRequestDTO;
import com.meerkatgram.v1.domain.auth.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public String login(
        @Valid @RequestBody LoginRequestDTO loginRequestDTO
        ){
        authService.login(loginRequestDTO);
        //`authService` 치면 자동으로 `private final AuthService authService;`이 생성됨
        return String.format("%s: %s",loginRequestDTO.email(),loginRequestDTO.password());
    }
}
