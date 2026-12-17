package com.meerkatgram.v1.domain.user.mapper;


import com.meerkatgram.v1.domain.user.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.Optional;

@Mapper
public interface UserMapper {
    Optional<User> findByEmail(@Param("email")String email);

    int updateRefreshToken(@Param("id") long id, @Param("refreshToken") String refreshToken);


}
