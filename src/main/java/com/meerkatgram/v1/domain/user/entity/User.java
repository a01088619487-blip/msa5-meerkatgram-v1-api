package com.meerkatgram.v1.domain.user.entity;

import com.meerkatgram.v1.global.security.constant.ProviderPolicy;
import com.meerkatgram.v1.global.security.constant.RolePolicy;
import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public class User {
    private Long id;
    private String email;
    private String password;
    private String nickname;
    private ProviderPolicy provider;
    private RolePolicy role;
    private String profile;
    private String refreshToken;
    private Boolean isWithdraw = false;
    private LocalDateTime withdrawnAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    //신규 회원 생성
    public static User create(String email, String encodePassword, String nickname,
                              String profile , ProviderPolicy provider, RolePolicy role){
        User user = new User();
        user.email = email;
        user.password = encodePassword;
        user.nickname = nickname;
        user.profile = profile;
        user.provider = provider;
        user.role = role;
        return user;
    }

}
