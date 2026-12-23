package com.meerkatgram.v1.domain.user.controller;


import com.meerkatgram.v1.domain.user.request.SignUpRequestDTO;
import com.meerkatgram.v1.domain.user.service.UserService;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users/")
public class UserController {
    private final UserService userService;

    @PreAuthorize("isAnonymous()")
    @PostMapping("/sign-up")
    public ResponseEntity<GlobalResponseDTO<Void>> signUp(@Valid @RequestBody SignUpRequestDTO signUpRequestDTO){
        userService.signUp(signUpRequestDTO);
        return ResponseEntity.ok(GlobalResponseDTO.success());
    }
}
