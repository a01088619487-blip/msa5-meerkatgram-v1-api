package com.meerkatgram.v1.domain.user.mapper;


import com.meerkatgram.v1.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<User> findByEmail(@Param("email")String email);

    Optional<User> findById(@Param("id")long id);

    int updateRefreshToken(@Param("id") long id, @Param("refreshToken") String refreshToken);

    int rotateRefreshToken(
        @Param("id") long id, // 0과 1이 반환될것다 현재로썬..
        @Param("oldRefreshToken") String oldRefreshToken,
        @Param("newRefreshToken") String newRefreshToken
    );


}
