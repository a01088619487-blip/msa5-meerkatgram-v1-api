package com.meerkatgram.v1.domain.user.service;


import com.meerkatgram.v1.domain.user.entity.User;
import com.meerkatgram.v1.domain.user.mapper.UserMapper;
import com.meerkatgram.v1.domain.user.request.SignUpRequestDTO;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.minio.MinioManager;
import com.meerkatgram.v1.global.minio.config.MinioProperties;
import com.meerkatgram.v1.global.security.constant.ProviderPolicy;
import com.meerkatgram.v1.global.security.constant.RolePolicy;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserMapper userMapper;
    private final MinioManager minioManager;
    private final MinioProperties minioProperties;
    private final PasswordEncoder passwordEncoder;

    @Transactional(rollbackFor = Exception.class)
    public void signUp(SignUpRequestDTO signUpRequestDTO){
        //이메일 중복 체크 (탈퇴한 회원, 삭제된 회원 포함) 사진1번 참고
        if (userMapper.findByEmailWithDeleted(signUpRequestDTO.email()).isPresent()){
            throw new BusinessException(CustomErrorCode.DUPLICATED_EMAIL_ERROR,"이미 가입된 이메일입니다.");
        }

        // 닉네임 중복 체크 (탈퇴한 회원, 삭제된 회원 포함)\
        if (userMapper.findByNicknameWithDeleted(signUpRequestDTO.nickname()).isPresent()){
            throw new BusinessException(CustomErrorCode.DUPLICATED_NICKNAME_ERROR,"이미 사용중인 닉네임입니다.");
        }

        //프로필 이미지 체크
        minioManager.validateImageExistsInMinio(signUpRequestDTO.profile(), minioProperties.minioProfilePath());

        // 유저 생성 처리
        User user = User.create(
            signUpRequestDTO.email(),
            passwordEncoder.encode(signUpRequestDTO.password()),
            signUpRequestDTO.nickname(),
            signUpRequestDTO.profile(),
            ProviderPolicy.NONE,
            RolePolicy.NORMAL
        );
        userMapper.insert(user);
    }
}
