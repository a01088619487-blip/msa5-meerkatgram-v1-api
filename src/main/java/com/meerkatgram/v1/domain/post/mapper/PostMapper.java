package com.meerkatgram.v1.domain.post.mapper;

import com.meerkatgram.v1.domain.post.entity.Post;
import com.meerkatgram.v1.domain.post.entity.PostWithAuthor;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Optional;

@Mapper // 추상메소드만 만들어주면됨 내부?외부?
public interface PostMapper {
    // 삭제 되지 않은 게시글 목록 조회
    List<Post> pagination(@Param("offset") int offset, @Param("limit") int limit);
    // 파라미터 앞에 offset,limit 인식 시킬것다 이건 나중에 쿼리문으로 만들어서 사용할수있게 할예쩡
    //#{offset} 이라 만들면서 연결 시킬 예정 ->그럼 현재는 값이 지정되어잇는게 아닌건가?


    //디테일을 가져오는 메소드가 없어서 메퍼에 추상메소드 만들어줄거임
    //삭제되지 않은 게시글 (작성자 정보 포함) 조회
    Optional<PostWithAuthor> findWithAuthorById(@Param("id") Long id); // 명령: WithAutho에서 찾는다 id를
    //Optional -게시글조회에 없을때 조회가 안되는게 맞음 (삭제된) 그래서 조회결과가 안나오면 NULL 이 올수도있다 라는걸
    //개발자가 인지하고있으면 다행인데 null인처리를 해주면 다행인데 그게 인지 하기가 어렵다고함! 그래서 그걸 방지하기위해
    //강제성을 부여하는거임 NULL올수도있으니깐 강제성 을 ?? 예?

}
