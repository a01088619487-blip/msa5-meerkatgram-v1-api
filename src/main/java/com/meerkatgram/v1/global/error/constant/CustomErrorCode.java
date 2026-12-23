package com.meerkatgram.v1.global.error.constant;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum CustomErrorCode {
    // 인증/인가 관련 (E01~E09)
    LOGIN_FAILED_ERROR(HttpStatus.UNAUTHORIZED, "E01")
    , UNAUTHENTICATED_ERROR(HttpStatus.UNAUTHORIZED, "E02")
    , FORBIDDEN_ERROR(HttpStatus.FORBIDDEN, "E03")
    , INVALID_TOKEN_ERROR(HttpStatus.UNAUTHORIZED, "E04")
    , ALREADY_LOGGED_IN_ERROR(HttpStatus.CONFLICT, "E05")
    // 자원 관련 (E10~E19)
    , NOT_FOUND_RESOURCE_ERROR(HttpStatus.NOT_FOUND, "E10")
    , DUPLICATED_EMAIL_ERROR(HttpStatus.CONFLICT, "E11")
    , DUPLICATED_NICKNAME_ERROR(HttpStatus.CONFLICT, "E12")
    // 입력 관련 (E20~E29)
    , INVALID_PARAMETER_ERROR(HttpStatus.BAD_REQUEST, "E21")
    , UNSUPPORTED_MEDIA_TYPE_ERROR(HttpStatus.UNSUPPORTED_MEDIA_TYPE, "E22")
    , PAYLOAD_TOO_LARGE_ERROR(HttpStatus.CONTENT_TOO_LARGE, "E23")
    // 파일 관련 (E30~E39)
    , FILE_MANAGED_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "E31")
    // 경로, 메서드 관련 (E50~E59)
    , NOT_FOUND_ERROR(HttpStatus.NOT_FOUND, "E50")
    , METHOD_NOT_ALLOWED_ERROR(HttpStatus.METHOD_NOT_ALLOWED, "E51")
    // DB 관련
    , DB_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "E80")
    // 시스템
    , SYSTEM_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "E99")
    ;

    private final HttpStatus httpStatus;
    private final String code;

    CustomErrorCode(HttpStatus httpStatus, String code) {
        this.httpStatus = httpStatus;
        this.code = code;
        }
    }
