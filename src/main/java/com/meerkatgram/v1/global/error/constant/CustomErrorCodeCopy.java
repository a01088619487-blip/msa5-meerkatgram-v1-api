package com.meerkatgram.v1.global.error.constant;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum CustomErrorCodeCopy {
    // 인증/인가 관련 (E01~E09)
    LOGIN_FAILED_ERROR(HttpStatus.UNAUTHORIZED, "E01")
    , UNAUTHENTICATED_ERROR(HttpStatus.UNAUTHORIZED, "E02")
    ;

    private final HttpStatus httpStatus;
    private final String code;

    CustomErrorCodeCopy(HttpStatus httpStatus, String code) {
        this.httpStatus = httpStatus;
        this.code = code;
    }
}

// @Getter //클래스로  만들면 이렇게 나옴
// public class CustomErrorCodeCopy {
//     public static final CustomErrorCodeCopy LOGIN_FAILED_ERROR =
//         new CustomErrorCodeCopy(HttpStatus.UNAUTHORIZED, "E01");
//
//     public static final CustomErrorCodeCopy UNAUTHENTICATED_ERROR =
//         new CustomErrorCodeCopy(HttpStatus.UNAUTHORIZED, "E02");
//
//     private final HttpStatus httpStatus;
//     private final String code;
//
//     CustomErrorCodeCopy(HttpStatus httpStatus, String code) {
//         this.httpStatus = httpStatus;
//         this.code = code;
//     }
// }