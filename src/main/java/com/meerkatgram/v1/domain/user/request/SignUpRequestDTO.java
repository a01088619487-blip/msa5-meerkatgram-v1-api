package com.meerkatgram.v1.domain.user.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record SignUpRequestDTO(
    @NotBlank
    @Pattern(regexp = "^(?=.{1,100}$)[0-9a-zA-Z](?!.*?[\\-_.]{2})[a-zA-Z0-9\\-_.]{2,63}@[0-9a-zA-Z](?!.*?[\\-_.]{2})[a-zA-Z0-9\\-_.]{2,63}\\.[a-zA-Z]{2,10}$")
    String email,

    @NotBlank
    @Pattern(regexp = "^[0-9a-zA-Z!@#$%^&*()_]{8,20}$")
    String password,

    String confirmPassword,// 컴프라임패스워드

    @NotBlank
    @Pattern(regexp = "^[0-9a-zA-Z가-힣_]{1,20}$")
    String  nickname,

    @NotBlank
    @Size(max = 255)
    String profile

){
    @AssertTrue // 이결과가 true 일 경우만 통과하는 메서드
    public boolean isConfirmPassword() //isConfirmPassword- is 가 맞다! 라는말임! 관습을 넘어서 규칙이다.
    {
        if (this.password == null || this.confirmPassword == null){
            return false;
        }
        return this.confirmPassword.equals(this.password);
    }
}
