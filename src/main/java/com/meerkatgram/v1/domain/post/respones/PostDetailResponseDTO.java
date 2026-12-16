package com.meerkatgram.v1.domain.post.respones;

import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;

import java.time.LocalDateTime;

public record PostDetailResponseDTO(
    Long id,
    String content,
    String image,
    AuthorResponseDTO author,
    LocalDateTime createdAt,
    LocalDateTime updatedAt,
    Number likeCount,
    boolean liked
) {
    //TODO : 게시글 상세 기능의 코멘트 기능이 추가되면, 아래의 form()에도 코멘트 추가할것.
    public static PostDetailResponseDTO from(
        PostWithAuthor post, long likeCount, boolean liked){
        // PostService파일에 만든 객체..?
        return new PostDetailResponseDTO(
            post.getId(),
            post.getContent(),
            post.getImage(),
            AuthorResponseDTO.from(post.getAuthor()),
            post.getCreatedAt(),
            post.getUpdatedAt(),
            likeCount,
            liked
        );
    }
}
