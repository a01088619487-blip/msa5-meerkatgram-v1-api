package com.meerkatgram.v1.domain.post.respones;

import com.meerkatgram.v1.domain.post.entity.Post;

import java.util.List;

public record PostPaginationResponseDTO(
     List<PostListItemResponseDTO> posts, //<Post>에서 바꿈
     int page,
     boolean hasNext
) {
    //정적 팩토리 메소드
    public static PostPaginationResponseDTO from(List<Post>posts, int page, boolean hasNext){
    // 근데 왜 여기선 List<Post> 인가?? 우리가 방금 from패턴을 만들엇는데
        return new PostPaginationResponseDTO(
            //(List<Post>post, int page, boolean hasNext)안에 PostListItemResponseDTO(post.getId(), post.getImage())를
            // 공처리해서 PostListItemResponseDTO> 만들어야함..
            //posts.stream().map(post -> PostListItemResponseDTO.from(post)).toList(),
            // PostListItemResponseDTO.from(post) 를 부분을 마우스를 올리면 reference 실행시 바뀌는걸확인할수이삳
            posts.stream().map(PostListItemResponseDTO::from).toList(),
            page,
            hasNext
            // List인 post 를 새로운 형태로 가공해서 stream 혈태로 바꿔야함.모아서 가공처리해야함.그걸 하는 작업이 map이다. 맵에 자세히 다시 알려줘
            // -> 람다식 콜백 함수 (화살표함수)랑 똑같다 . 맵으로 루프 돌때마다 자바의 화살표 함수로 인해서 괄호처리가 다 생략되어있는상태이다.
            // // 가독성을 좀 높이기위해 풀어본다면
            // posts.stream().map(
            //     (post) -> {return PostListItemResponseDTO.from(post)
            //         }).toList()  이렇게 나옴..
        //바로 위에있는  파라미터가 맵소드는 1번게시글 2번 3번 게시글 을 가지고잇음 연산처리하고 그결과를 저장함
        //     하나씩 하나씩 루프 돌리면서 그결과값을 가지고 잇는거다
        //     post에 스트림 갯수를 가지고잇는 만큼 돔. post 단수형으로
        //     매번 새로운 객체를 만들어냄 그래서 중복도니객체가 없다 stream 이란것은 1회성.
            // 그 결과를 List에 다시 담을 거임
        //     그걸 사진2번이 설명해줌.. 근데 뭔말인지~ 그걸 편하게 보라고 사진3번을 준거같은데 모르겟넹
        );
    }

}
