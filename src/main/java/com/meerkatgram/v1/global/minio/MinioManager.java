package com.meerkatgram.v1.global.minio;

import com.meerkatgram.v1.global.minio.config.MinioProperties;
import com.meerkatgram.v1.global.error.constant.CustomErrorCode;
import com.meerkatgram.v1.global.error.custom.BusinessException;
import com.meerkatgram.v1.global.minio.constant.ImageType;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.StatObjectArgs;
import io.minio.errors.ErrorResponseException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.InputStream;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import java.util.regex.Pattern;

@Component
@RequiredArgsConstructor
public class MinioManager {
    // 저장 경로 아래의 파일 이름 형식 (이름.확장자)
    private static final Pattern FILE_NAME_PATTERN = Pattern.compile("^[0-9a-zA-Z_-]+\\.[0-9a-zA-Z]+$");

    private final MinioProperties minioProperties;
    private final MinioClient minioClient;

    /**
     * 업로드 파일 검증 (파일 이름의 확장자를 확인)
     * @param file 파일
     * @return 확장자에 해당하는 이미지 종류
     */
    public ImageType validateImage(MultipartFile file) {
        // 파일 존재 체크
        if(file == null || file.isEmpty()) {
            throw this.invalidFile("파일 업로드 실패: 파일 없음");
        }

        // 파일 확장자 검증
        String extension = StringUtils.getFilenameExtension(file.getOriginalFilename());

        return ImageType.fromExtension(extension)
            .orElseThrow(() -> this.invalidFile("파일 업로드 실패: 허용하지 않는 확장자"));
    }

    private BusinessException invalidFile(String message) {
        return new BusinessException(CustomErrorCode.INVALID_PARAMETER_ERROR, message);
    }

    /**
     * 랜덤 파일명 생성 (확장자 없음)
     * @return `yyyyMMdd_파일명` 형식
     */
    public String generateFileName() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        LocalDate now = LocalDate.now();

        return now.format(dateFormatter) + "_" + UUID.randomUUID();
    }

    /**
     * 업로드할 객체 키 생성
     * @param directory 버킷 내부 저장 경로 (프로필, 게시글 이미지 등)
     * @param imageType 이미지 종류 (확장자 결정)
     * @return 객체 키
     */
    public String generateObjectKey(String directory, ImageType imageType) {
        Path path = Path.of(directory, this.generateFileName() + "." + imageType.getExtension()).normalize();
        return path.toString().replace(File.separator, "/");
    }

    public void uploadFile(String objectKey, MultipartFile file, ImageType imageType) {
        try(InputStream inputStream = file.getInputStream()) {
            minioClient
                .putObject(
                    PutObjectArgs.builder()
                        .bucket(minioProperties.minioBucket())  // 파일이 저장될 MinIO의 버킷명
                        .object(objectKey)                  // 버킷 내부에서 관리될 전체 저장 경로
                        .stream(
                            inputStream,                    // 업로드할 파일의 InputStream
                            file.getSize(),                 // 업로드할 파일의 크기
                            -1                              // 업로드시 패킷 크기(-1은 Minio SDK가 적절하게 조절해서 전송)
                        )
                        .contentType(imageType.getContentType()) // 파일의 MIME 타입 (서버가 정한 값)
                        .build()
                );
        } catch (Exception e) {
            throw new BusinessException(CustomErrorCode.FILE_MANAGED_ERROR, "파일 업로드 실패: MinIO 업로드 실패, " + objectKey + " " + e.getMessage());
        }
    }

    public String createMinioObjectUri(String objectKey) {
        Path path = Path.of(minioProperties.minioBucket(), objectKey);

        return String.format(
            "%s/%s",
            minioProperties.minioEndpoint(),
            path.toString().replace(File.separator, "/")
        );
    }

    /**
     * 전달받은 이미지 주소가 지정한 저장 경로에 실제로 있는 파일인지 확인
     * @param uri 이미지 주소
     * @param directory 버킷 내부 저장 경로 (프로필, 게시글 이미지 등)
     */
    public void validateImageExistsInMinio(String uri, String directory) {
        // 저장 경로 바로 아래의 파일 이름만 허용 (`..`, 하위 경로, 쿼리 문자열 차단)
        String directoryUri = this.createMinioObjectUri(directory) + "/";
        if(!uri.startsWith(directoryUri) || !FILE_NAME_PATTERN.matcher(uri.substring(directoryUri.length())).matches()) {
            throw new BusinessException(CustomErrorCode.INVALID_PARAMETER_ERROR, "파일 확인 처리: 파일 경로 이상");
        }

        // URL에서 pure object name (파일 경로)만 추출
        String prefix = minioProperties.minioEndpoint() + "/" + minioProperties.minioBucket() + "/";
        String objectName = uri.substring(prefix.length());

        try {
            minioClient.statObject(
                StatObjectArgs.builder()
                    .bucket(minioProperties.minioBucket())
                    .object(objectName)
                    .build()
            );
        } catch (ErrorResponseException e) {
            // 파일이 없으면 입력 오류, 그 외 응답은 파일 서버 오류
            if("NoSuchKey".equals(e.errorResponse().code())) {
                throw new BusinessException(CustomErrorCode.INVALID_PARAMETER_ERROR, "파일 확인 처리: MinIO에 실제 존재하지 않는 파일입니다.");
            }
            throw new BusinessException(CustomErrorCode.FILE_MANAGED_ERROR, "파일 확인 처리: MinIO 확인 실패 " + e.getMessage());
        } catch (Exception e) {
            throw new BusinessException(CustomErrorCode.FILE_MANAGED_ERROR, "파일 확인 처리: MinIO 확인 실패 " + e.getMessage());
        }
    }
}
