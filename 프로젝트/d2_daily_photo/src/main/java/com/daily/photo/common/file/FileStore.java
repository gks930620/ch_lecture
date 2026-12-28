package com.daily.photo.common.file;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import com.daily.photo.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

/**
 * 업로드 파일을 로컬 uploads/ 폴더에 저장한다. (spring_csr_final 강의의 LocalFileStorage 를 단순화)
 * - 저장 파일명은 UUID 로 새로 만든다: 원본 파일명을 그대로 쓰면
 *   ① 같은 이름의 파일이 서로 덮어쓰고 ② 한글/특수문자 파일명이 URL에서 문제를 일으키기 때문.
 * - 확장자는 허용 목록으로 검사한다. .html/.svg 를 받아 주면 /uploads/... 주소를 여는 순간
 *   그 안의 스크립트가 우리 사이트 권한으로 실행되기 때문이다(저장형 XSS).
 *   Content-Type은 클라이언트가 마음대로 정할 수 있으므로 검사 기준으로 쓰지 않는다.
 * - 반환값은 웹 경로(/uploads/xxx.jpg) — DB에는 이 경로를 저장하고, 프론트 <img src>에 그대로 쓴다.
 */
@Component
@Slf4j
public class FileStore {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public String saveImage(MultipartFile file) {
        String originalFilename = file.getOriginalFilename();
        String extension = extractExtension(originalFilename);
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "INVALID_FILE_TYPE",
                "이미지 파일(jpg, png, gif, webp)만 올릴 수 있어요.");
        }
        String storedFilename = UUID.randomUUID() + extension;

        try {
            Path uploadPath = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(uploadPath);  // uploads 폴더가 없으면 생성
            Files.write(uploadPath.resolve(storedFilename), file.getBytes());
        } catch (IOException e) {
            throw new RuntimeException("파일 저장 실패: " + originalFilename, e);
        }

        log.info("파일 저장 완료 - 원본: {}, 저장: {}", originalFilename, storedFilename);
        return "/uploads/" + storedFilename;
    }

    private String extractExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        }
        return "";
    }
}
