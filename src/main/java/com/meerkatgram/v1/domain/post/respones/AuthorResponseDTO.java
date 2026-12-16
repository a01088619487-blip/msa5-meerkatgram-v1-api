package com.meerkatgram.v1.domain.post.respones;

import com.meerkatgram.v1.domain.post.entity.Author;

public record AuthorResponseDTO(
    Long id,
    String nickname,
    String profile
) {
    public static AuthorResponseDTO from(Author author){
        // 'author'가 NULL일 경우 , 참조 에러가 발생할 수 있으므로, 사전 NULL 체크를 한다.
        if (author == null){
            return  null;
        }
        return new AuthorResponseDTO(author.getId(),author.getNickname(),author.getProfile());

    }
}
