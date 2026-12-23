package com.meerkatgram.v1.global.error;

import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.tomcat.util.http.InvalidParameterException;
import org.springframework.dao.DataAccessException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j // log 도구를 롬복이 만들어 줌 → log 옆 빨간 고추 아이콘 = 롬복이 만든 것 표시 (추정)
@RestControllerAdvice
public class GlobalExceptionHandler {
    // 오류 응답 만들기를 한 곳에 (예전엔 처리기마다 return ResponseEntity 3줄을 반복했음)
    private ResponseEntity<GlobalResponseDTO<Void>> generateErrorResponse(CustomErrorCode customErrorCode) {
        return ResponseEntity
            .status(customErrorCode.getHttpStatus())// CustomErrorCode에 마우스를 올리면 '400 Bad Request' 같은 정보가 나옴
            .body(GlobalResponseDTO.error(customErrorCode));
        // response.GlobalResponseDTO를 사용
    }

    /**
     * 미어켓그램의 커스텀 Exceptions 처리
     * @param e BusinessException
     */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(BusinessException e) {
        // 서버의 문제(5xx)는 운영 설정의 로그에도 남김
        if(e.getCustomErrorCode().getHttpStatus().is5xxServerError()) {
            // 5xx면 true → error / 아니면 false → debug
            log.error(e.getMessage(), e);
        } else {
            log.debug(e.getMessage(), e);
        } // debug를 쓴 이유 = 디버그 이상이 있을 경우에 찍겠다라는 말 → application.yaml에 디버그가 있음

        return this.generateErrorResponse(e.getCustomErrorCode());
    }

    // ------------------------------------
    // 이하 Spring에서 발생하는 Exceptions
    // ------------------------------------
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(AccessDeniedException e) {
        log.debug(CustomErrorCode.FORBIDDEN_ERROR.name(), e);
        // 현재 로그인한 사용자의 정보를 컨텍스트에서 확인
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // 로그인하지 않은 익명 사용자가 접근한 경우 (인증 실패 - 401)
        if (authentication instanceof AnonymousAuthenticationToken) {
            return this.generateErrorResponse(CustomErrorCode.UNAUTHENTICATED_ERROR); // E02
        }

        // 로그인은 했으나 권한(Role)이 부족한 경우 (인가 실패 - 403)
        return this.generateErrorResponse(CustomErrorCode.FORBIDDEN_ERROR);
    }

    // 요청의 값이나 형식이 잘못된 경우 (E21)
    // .class = 예외의 틀(클래스) 자체를 넘김. 인스턴스는 넘길 수 없음 → 들어온 예외가 같은 형태인지 보고 핸들러를 실행
    @ExceptionHandler({
        MethodArgumentNotValidException.class          // 요청 본문 DTO의 검증 실패(@RequestBody DTO 안에서 유효성 체크 예외)
        , HandlerMethodValidationException.class       // 경로 번호 같은 값의 제약조건(@Min 등) 위반 (@PathVariable, @RequestParam = 컨트롤러에 파라미터 체크했던 곳)
        , MethodArgumentTypeMismatchException.class    // 값의 타입이 맞지 않음  (예: /api/posts/a -> Long id 에 문자 "a")
        , HttpMessageNotReadableException.class        // 본문이 없거나 JSON 형식이 잘못됨(리퀘스트 바디가 없는 경우)
        , MultipartException.class                     // 형식이 잘못된 multipart 요청 (용량 초과는 별도 처리기)
        , InvalidParameterException.class              // 깨진 인코딩, 매개변수 개수 초과 (Tomcat)
        // 예전엔 패키지 경로까지 적음 = 동명의 InvalidParameterException(java.security)이 있어서 → 지금은 import에서 tomcat 쪽을 지정
    })
    public ResponseEntity<GlobalResponseDTO<Void>> handleInvalidRequest(Exception e) {
        // 여러 종류를 다 받아야 해서 최상위 부모 Exception으로 받음
        // .name() = enum 상수 이름 'INVALID_PARAMETER_ERROR'를 문자열로 반환 (CustomErrorCode E21)

        log.debug(CustomErrorCode.INVALID_PARAMETER_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.INVALID_PARAMETER_ERROR); // E21 = 400 Bad Request
    }

    // 지원하지 않는 HTTP 메서드
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpRequestMethodNotSupportedException e) {
        log.debug(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.METHOD_NOT_ALLOWED_ERROR);
    }

    // 지원하지 않는 Content-Type
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(HttpMediaTypeNotSupportedException e) {
        log.debug(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.UNSUPPORTED_MEDIA_TYPE_ERROR);
    }

    // 업로드 허용 용량 초과
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(MaxUploadSizeExceededException e) {
        log.debug(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.PAYLOAD_TOO_LARGE_ERROR);
    }
    // 업로드 허용 용량 초과
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(NoResourceFoundException e) {
        log.debug(CustomErrorCode.NOT_FOUND_ERROR.name(), e);
        return this.generateErrorResponse(CustomErrorCode.NOT_FOUND_ERROR);
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(DataAccessException e) {
        log.error("DB 에러", e);
        return this.generateErrorResponse(CustomErrorCode.DB_ERROR);
    }
    // 나머지 모든 예외 = 서버 문제라 error로 기록 (예전 otherHandle)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<GlobalResponseDTO<Void>> handle(Exception e) {
        log.error("시스템 에러", e);
        return this.generateErrorResponse(CustomErrorCode.SYSTEM_ERROR);
    }
}