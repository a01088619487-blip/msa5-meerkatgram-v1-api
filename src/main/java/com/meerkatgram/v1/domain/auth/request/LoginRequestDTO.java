package com.meerkatgram.v1.domain.auth.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record LoginRequestDTO(
    @NotBlank
    @Pattern(regexp = "^(?=.{1,100}$)[0-9a-zA-Z](?!.*?[\\-_.]{2})[a-zA-Z0-9\\-_.]{2,63}@[0-9a-zA-Z](?!.*?[\\-_.]{2})[a-zA-Z0-9\\-_.]{2,63}\\.[a-zA-Z]{2,10}$")
    String email,

    @NotBlank
    @Pattern(regexp = "^[0-9a-zA-Z!@#$%^&*()_]{8,20}$")
    String password
) {
}
