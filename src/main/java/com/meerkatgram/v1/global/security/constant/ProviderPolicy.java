package com.meerkatgram.v1.global.security.constant;


import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 회원 가입 경로
 * */
@Getter
@RequiredArgsConstructor
public enum ProviderPolicy {
    NONE("NONE"),
    KAKAO("KAKAO"),
    GOOGLE("GOOGLE")
    ;
    private final String provider;
    //@RequiredArgsConstructor 선언하면 밑에 코드는 할필요없다
    // 이유가 자동 으로 생성해주기 때문이라고 하는데 자세한 설명 필요.
    // ProviderPolicy(String provider){
    //     this.provider= provider;
    // } 이론상 가능하다는데 흠>???==;;

}
