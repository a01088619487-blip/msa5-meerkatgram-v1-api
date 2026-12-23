package com.meerkatgram.v1.domain.auth.response;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.response.UserResponseDTO;

public record AuthResponseDTO(
    UserResponseDTO user,
    String accessToken,
    @JsonIgnore // JSON으로 직렬화(Serialization) 때 제외할 필드에 설정
    String refreshToken

) {
    public static AuthResponseDTO from(User user,String accessToken, String refreshToken){
        return  new AuthResponseDTO(
            UserResponseDTO.from(user),
            accessToken,
            refreshToken
        );
    }
}
