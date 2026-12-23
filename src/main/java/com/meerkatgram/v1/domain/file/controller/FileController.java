package com.meerkatgram.v1.domain.file.controller;


import com.meerkatgram.v1.domain.file.response.FileResponseDTO;
import com.meerkatgram.v1.domain.file.service.FileService;
import com.meerkatgram.v1.global.response.GlobalResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/files")
public class FileController {
    private final FileService fileService;

    // 비로그인 전용인 상태만 가능 그래서 시큐레이트에 체크 하는 방법이 PreAuthorize-isAnonymous() = 비인증인 요청만 허가하겟다
    @PreAuthorize("isAnonymous()")// 비인증 요청만 통과
    @PostMapping("/users/profiles")
    public ResponseEntity<GlobalResponseDTO<FileResponseDTO>> uploadProfile(@ModelAttribute MultipartFile file){
        // MinioManager에서 확인해서 가져오면 되낟?
        return ResponseEntity.ok(GlobalResponseDTO.success(fileService.uploadProfile(file)));


    }
}
