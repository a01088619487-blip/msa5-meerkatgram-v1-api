package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter //접근 메소드를 만들어줘야함
//@Getter 아래쪽 내가 선언한 필드를 접근할수있게 선언을 도와주는 메소드임
public class Post {
    private Long id;
    private Long userId;
    private String content;
    private  String image;
    private LocalDateTime createdAt;//시분초
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;
}
