package com.example.market.common;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 파일 저장 헬퍼 — 업로드된 물품 사진을 ./uploads 폴더에 저장
 *
 * 원본 파일명을 그대로 쓰지 않고 UUID로 새 이름을 만든다.
 *   - 같은 이름의 파일이 덮어써지는 것 방지
 *   - 한글/특수문자 파일명으로 인한 문제 방지
 *
 * 확장자는 허용 목록으로 검사한다. .html/.svg 를 받아 주면 /uploads/... 주소를 여는 순간
 * 그 안의 스크립트가 우리 사이트 권한으로 실행되기 때문이다(저장형 XSS).
 * Content-Type은 클라이언트가 마음대로 정할 수 있으므로 검사 기준으로 쓰지 않는다.
 */
@Component
public class FileStore {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Value("${file.upload-dir}")
    private String uploadDir;

    /**
     * 파일 저장 후 저장된 파일명 반환 (예: "3f2a...b7.jpg")
     * 화면에서는 /uploads/{저장파일명} URL로 접근한다 (WebConfig 매핑).
     */
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return null;  // 사진 없이 등록한 경우
        }
        // 확장자 추출 (photo.JPG → .jpg)
        String original = file.getOriginalFilename();
        String ext = "";
        if (original != null && original.contains(".")) {
            ext = original.substring(original.lastIndexOf(".")).toLowerCase(Locale.ROOT);
        }
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw new IllegalArgumentException("이미지 파일(jpg, png, gif, webp)만 올릴 수 있습니다.");
        }

        try {
            Files.createDirectories(Path.of(uploadDir));  // uploads 폴더가 없으면 생성

            String storedName = UUID.randomUUID() + ext;
            file.transferTo(Path.of(uploadDir, storedName).toAbsolutePath());
            return storedName;
        } catch (IOException e) {
            throw new UncheckedIOException("파일 저장에 실패했습니다.", e);
        }
    }
}
