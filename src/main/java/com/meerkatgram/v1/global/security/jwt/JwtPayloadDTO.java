package com.meerkatgram.v1.global.security.jwt;


import lombok.Builder;

@Builder //롬복에 잇는거!
// 다른 패턴으로 만들예정
public record JwtPayloadDTO(
    Long userId,
    String role
    //두개만 만들거임
    // 토큰의 유효시간 이런것들이 필요없음 스ㅌ프링시크릿에서 이미 다함 컨트롤로나 서브스롤러 한테 사용할 필요가 없다
    // 다른곳에서는 필요하겟지만 ? 흠
    //우리가 최종적으론 값만 받아오고 그거에 대해서 셋팅을 할수 있는 DTO를 만들 거다.

) {

}
