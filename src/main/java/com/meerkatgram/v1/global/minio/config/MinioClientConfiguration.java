package com.meerkatgram.v1.global.minio.config;

import io.minio.MinioClient;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MinIO(오브젝트 스토리지) 클라이언트 빈(Bean)을 등록하는 Spring 설정 클래스입니다.
 */
@Configuration
public class MinioClientConfiguration {

    /**
     * 외부 설정 프로퍼티를 기반으로 MinioClient 인스턴스를 생성해 Spring 컨테이너에 등록합니다.
     *
     * @param minioProperties MinIO 접속 정보(엔드포인트, 인증 키)를 담은 설정 객체
     * @return 초기화된 {@link MinioClient} 빈
     */
    @Bean
    public MinioClient minioClient(MinioProperties minioProperties) {
        return MinioClient.builder()
            // MinIO 서버 접속 주소 설정 (예: http://localhost:9000 또는 S3 호환 엔드포인트)
            .endpoint(minioProperties.minioEndpoint())
            // 접근 키(Access Key)와 비밀 키(Secret Key)로 인증 정보 설정
            .credentials(minioProperties.minioAccessKey(), minioProperties.minioSecretKey())
            // 설정을 바탕으로 MinioClient 객체 생성
            .build();
    }
}