package com.meerkatgram.v1.global.minio.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

/**
 * 업로드를 허용하는 이미지 종류
 *   - 파일 이름의 확장자로 종류를 정하고, Content-Type은 서버가 여기에 정한 값을 사용
 */
@Getter
@RequiredArgsConstructor
public enum ImageType {
    JPG("jpg", "image/jpeg")
    , JPEG("jpeg", "image/jpeg")
    , PNG("png", "image/png")
    , GIF("gif", "image/gif")
    , WEBP("webp", "image/webp");

    private final String extension;
    private final String contentType;

    public static Optional<ImageType> fromExtension(String extension) {
        return Arrays.stream(values())
            .filter(imageType -> imageType.extension.equalsIgnoreCase(extension))
            .findFirst();
    }
}
