package com.meerkatgram.v1.domain.post.service;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import com.meerkatgram.v1.domain.post.mapper.LikeMapper;
import com.meerkatgram.v1.domain.post.mapper.PostMapper;
import com.meerkatgram.v1.domain.post.request.PostIndexRequestDTO;
import com.meerkatgram.v1.domain.post.respones.PostDetailResponseDTO;
import com.meerkatgram.v1.domain.post.respones.PostPaginationResponseDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PostService {
    private final PostMapper postMapper;
    private final LikeMapper likeMapper;
    // PostMapper.xml 호출?
    //public PostService(PostMapper postMapper){
        //(PostMapper postMapper)를 DI 라고 불림
    //    this.postMapper = postMapper;
    //} //초기화 하는 방식으로 가져온다
    // new post();  자동으로 주입할수잇도록 함! 자바한테 빈등록을 해서 니가 알아서 등록해줘!
    // 그걸 자바가 전달받아서 만들어주고 해당객체를 프라이빗 파이널 필드에 저장해서 사용함.
    //@RequiredArgsConstructor 사용으로 인해서 위에잇는 public PostService부터
    // 주석 처리를 함 private final PostMapper postMapper; 이것만 사용

    //public String getPagination(PostIndexRequestDTO postIndexRequestDTO
    public PostPaginationResponseDTO getPagination(PostIndexRequestDTO postIndexRequestDTO // return postPaginationResponseDTO;을 사용하기위해 바꿈
    ){  //page가 `0`일 경우 1page 반환
        //int offset = postIndexRequestDTO.page() * postIndexRequestDTO.limit();

        //이 위에껄 가독성을 높이기위해
        int page = postIndexRequestDTO.page();
        int limit = postIndexRequestDTO.limit();
        int offset = page * limit;


        // List<Post> pagination = postMapper.pagination(offset,limit);
        //postMapper.pagination(offset,limit)에 결과를 변수에 담아서 사용할꺼임 그걸  앞에서 List<Post> pagination =  적으면 됨
        //pagination 는 결과 엔티티결과를 담기위한 객체?값이름?

        // 다음페이지 여부 확인을 위해 'limit + 1' 해서 조회하는 방법
        // 밑에 방식은 효율성이 떨어짐
        //int nextOffset = (page + 1 ) * limit;
        //List<Post> nextPagination = postMapper.pagination(offset,limit);
        //밑에 가 그걸 효율성이 높여주는 방식
        //조회 결과의 갯수가 'limit' 보다 클경우, 다음 페이지 정보가 있다.
        List<Post> pagination = postMapper.pagination(offset,limit +1 );
        boolean hasNext = pagination.size() > limit;

        // PostPaginationResponseDTO postPaginationResponseDTO =
        //     new PostPaginationResponseDTO(pagination,page,hasNext); 'pagination' 여기가 이제 빨간줄이 생김
        //이제 이걸 다른 재가공을 하기위해 지운거임..

        // return String.format("서비스:%d", page);
        // return postPaginationResponseDTO; // 이렇게 하면 리턴 값이 안맞음 왜냐 우리가 스트링을 햇기 때문임!
          //  return postPaginationResponseDTO;// public PostPaginationResponseDTO 로변경함 이것도 이제 지우면저 주석처리

        // img와 id객체만 잇는 메서드를 부르기위한 메서드
        // pagination.subList(0,pagination.size()<limit ? pagination.size() : limit); 을 형태를 바꿀꺼임

        //List.subList(fromIndex, toIndex) : 해당 리스트의 fromIndex부터 toIndex 앞까지 잘라서 반환하는 메소드
        // 만약 없는 인덱스를 전달하면 예외가 발생함
        // 마지막 페이지 일 경우에는 subList()를 하지않고,DB 조회 결과를 그대로 사용.
        return PostPaginationResponseDTO.from(
            hasNext ? pagination.subList(0, limit) : pagination
            ,page
            ,hasNext);//pagination현재 7개 가지고잇을때
        //pagination.subList(0,limit) 추가함 현재는 마지막페이지를 확인하면 에러가 나오는걸 확인할수있다
        // 인데스 3장 이없어서 IndexOut에러가가 나옴
        // pagination.subList(0,pagination.size()<limit ? pagination.size() : limit); 을추가함
        //hasNext ? pagination.subList(0, limit) :
        // ->pagination 변경하고 +return PostPaginationResponseDTO.from(pagination.subList(0,limit),page,hasNext)
        //를 합침.. 그래서 현재 return PostPaginationResponseDTO.from(...)로 나옴
        // 잉 이거 버그로 인해서 저렇게 바꾼거에 반드시 수정해야하는거 알겟는데 잘 모르겟음

    }

    public PostDetailResponseDTO getDetail(Long id){
        // Optional<T> : 값이 있을 수도 있고 없을 수도 있는 상태를 명시적으로 표현하기 위한 클래스
        // Provided: Optional 일경우 ->orElseThrow() 넣으면됨!
        // orElseThrow() :결과가 NuLL일 경우 실행할 처리를 작성하는 메소드
        //                결과가 NULL이 아닐 경우는 Optional을 벗기고 <T>의 결과를 반환
        //게시글 조회
        PostWithAuthor post = postMapper.findWithAuthorById(id)
            .orElseThrow(()-> new BusinessException(CustomErrorCode.NOT_FOUND_RESOURCE_ERROR,"이미 삭제된 게시글") );
        // Provided: Optional 인걸 확인할수잇음 이게 NULL 일 올수있는 패턴이잇기때문에 코드상에서 강제로 알려주는객체 사진1번
        // if (post ! = null){} 으로 확이니 가능하지만 사용 ㄴㄴ 왜???
        //.orElseThrow(); 을 추가하니깐 오류가 사라진것을 확인할수있다


        //게시글 좋아요 갯수 조회
        long likeCount = likeMapper.countByPostID(id);

        //TODO: 로그인한 유저가 해당 게시글의 좋아요 여부 획득 처리 구현 필요
        boolean liked = false;
        //추 후에 false를 TODO로 바꿀꺼임

        //TODO: 코멘트 기능 추후에 시간 여유 있으면 추가 할것.

        return PostDetailResponseDTO.from(post,likeCount,liked);


        //TODO가무엇인가?인텔리제이에서 특별한 코드로 인식을 해서 색깔이 달라짐  개발자의 사이에서 관습적인 약속임.. 지금 같은 상황에 구현이  안되어잇어서 추후에 해야할 코멘트를 적어둔거 안잊게 하기위해



    }


}

