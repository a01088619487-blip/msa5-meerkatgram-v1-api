package com.meerkatgram.v1.domain.user.response;

import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.global.security.constant.RolePolicy;

import java.time.LocalDateTime;

public record UserResponseDTO(
    Long id,
    String email,
    String nickname,
    RolePolicy role,
    String profile,
    LocalDateTime createdAt
) {
    public static  UserResponseDTO from(User user){
        return  new UserResponseDTO(
            user.getId(),
            user.getEmail(),
            user.getNickname(),
            user.getRole(),
            user.getProfile(),
            user.getCreatedAt()
        );
    }
}
