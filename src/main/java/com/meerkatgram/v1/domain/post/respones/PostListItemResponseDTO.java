package com.meerkatgram.v1.domain.post.respones;

import com.meerkatgram.v1.domain.post.entity.Post;

public record PostListItemResponseDTO(
    Long id,
    String image
) {
    public static PostListItemResponseDTO from(Post post){ //from 메소드명 내보낼메소드..
        return new PostListItemResponseDTO(post.getId(), post.getImage());
    }
}
