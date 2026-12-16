package com.meerkatgram.v1.global.security.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;


/**
 * 비밀번호를 BCrypt 해시로 바꾸는 객체를 등록
 * */
@Configuration
public class PasswordEncoderConfiguration {
    @Bean
    public PasswordEncoder passwordEncoder(){
        return new BCryptPasswordEncoder(); // 암호화 할때 쓰인다.
        //암호화(상위개념) 안에 해쉬화(하위개념)가 있음 이거에대해 설명원함.

    }
}
