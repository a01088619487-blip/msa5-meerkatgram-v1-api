package com.meerkatgram.v1.global.security.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 회원의 가입 경로
 *  ※ 이런 주석은 공유하기 위해서 냅두는 주석임 */
@Getter
@RequiredArgsConstructor
public enum RolePolicy {
    NORMAL("NORMAL"),
    SUPER("SUPER");

    private final String role;
    // role이라는 컬럼이 있다고하는데 .!?
    //아주 자주사용한다고함..

}
