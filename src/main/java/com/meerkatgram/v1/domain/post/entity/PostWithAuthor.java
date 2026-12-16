package com.meerkatgram.v1.domain.post.entity;

import lombok.Getter;

@Getter
//게시글과 작성자 정보를 함께 조회한 결과를 담는 entity
public class PostWithAuthor extends Post {
    private Author author;
    // 포스트가 가지고잇는 부모객체 getter 메소드를 가진다?
    // 우리 눈에는 안보이지만 사진8번처럼 가져오는걸 알수잇다.
    //우리 화면엔 안보이지만 사진8번 밑에 ' private Author author;' 을  가지게 된걸 알수잇다
 }
