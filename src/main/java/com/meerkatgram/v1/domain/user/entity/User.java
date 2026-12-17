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
}
