package com.meerkatgram.v1.global.response;


import com.meerkatgram.v1.global.error.constant.CustomErrorCode;

//공통 규격 만드는 곳
public record GlobalResponseDTO<T>(
    String code,
    String message,
    T payload //제너릭스 T를 준다  어떤 객체를 받을지 알수없기 때문에 그것을 회피하기위해서 외부에서 지정해서 제너릭스를 사용.

) {
    private static final String SUCCESS_CODE = "00";
    private static final String SUCCESS_MESSAGE = "SUCCESS";

    //정적 팩토리 static 메소드를 이용함.
    public static <T> GlobalResponseDTO<T> success(T payload){
        return new GlobalResponseDTO<>(SUCCESS_CODE,SUCCESS_MESSAGE,payload);

    }
    public static GlobalResponseDTO<Void> success(){
        return success(null); // payload: null
    }

    //GlobalExceptionHandler 에사용할것을 만들거임
    public static GlobalResponseDTO<Void> error(CustomErrorCode customErrorCode){ //파라미터 CustomErrorCode
        return new GlobalResponseDTO<>(customErrorCode.getCode(), customErrorCode.name(), null); //payload null

    }
}
