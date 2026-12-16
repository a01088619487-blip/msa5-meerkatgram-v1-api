package com.meerkatgram.v1.domain.post.controller;

import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.respones.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.respones.PostPaginationResponseDTO;
import com.meerkatgram.v1.domain.post.service.PostService;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor // PostService 를 사용하기위해 추가
@RequestMapping("/api/posts")
// Get/api/post 목록 조회가 된다
// Get/api/posts/:id PK의 상세조회가 됨
//post/api/ posts
// put/api/posts/:id 수정
// 리소느는 중복되는게 많다 목록조회냐 상세조회냐 작성이냐 수정이냐에 따라 api의 접근방법을 설정하는거다


public class PostController {
// PostService 를 사용하기위해 추가
    private final PostService postService;

    @GetMapping()
    public ResponseEntity<GlobalResponseDTO<PostPaginationResponseDTO>>  index( // public String index를 변경함
          // public String index( // 파라미터를 불러온다
          // 일상적으로 사용하는 index :목차라는 뜻도 잇고 여러개를 나열하다 라는 의미도 있음
           @Valid PostIndexRequestDTO postIndexRequestDTO
    ){
        PostPaginationResponseDTO result =postService.getPagination(postIndexRequestDTO);

        // return  postService.getPagination(postIndexRequestDTO); // 반환하는 테스트
            return ResponseEntity
                .status(HttpStatus.OK)
                .body(GlobalResponseDTO.success(result));
    }

    // 게시글 상세 조회 : GET /api/posts/{id}  ({id} = 세그먼트 파라미터, 게시글 번호)
    @GetMapping("/{id}")
    public ResponseEntity<GlobalResponseDTO<PostDetailResponseDTO>> show(
        @Min(value = 1) @PathVariable Long id // @Min(1) = 1보다 작은 값(0, 음수)이 오면 예외 -> E21 처리 / @PathVariable = 주소의 {id}(세그먼트 파라미터) 값을 받아옴 / 혹시 몰라 int 대신 Long(객체)로 받음
    ) {

        PostDetailResponseDTO result =postService.getDetail(id);
        //postService.getDetail(id); 바뀜
        // return "게시글 상세"; // 먼저 매핑(주소 연결)이 되는지만 확인하는 임시 반환

        //return  String.format("게시글 상세: %d", id); // 적은 id가 실제로 받아와지는지 확인하는 테스트 (%d = 정수 자리)
          return  ResponseEntity
              .ok(GlobalResponseDTO.success(result));
    }
}
